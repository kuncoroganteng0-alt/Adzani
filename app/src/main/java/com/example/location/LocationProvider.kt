package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.location.LocationManagerCompat
import com.example.data.model.CityLocation
import com.example.data.model.IndonesiaCities
import com.example.data.model.IndonesiaTimeZone
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

class LocationProvider(private val context: Context) {

    private data class GeocodedDetail(
        val cityName: String,
        val province: String,
        val district: String,
        val fullAddress: String,
    )

    @SuppressLint("MissingPermission")
    suspend fun getCurrentCity(): Result<CityLocation> = withContext(Dispatchers.IO) {
        try {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            if (manager != null && !LocationManagerCompat.isLocationEnabled(manager)) {
                return@withContext Result.failure(
                    IllegalStateException("Layanan Lokasi / GPS perangkat masih mati. Silakan aktifkan GPS di pengaturan cepat.")
                )
            }

            // Collect high-accuracy candidates and select the freshest & most precise fix
            val candidates = mutableListOf<Location>()

            val fusedCurrent = withTimeoutOrNull(8500L) { fetchHighAccuracyFusedLocation() }
            if (fusedCurrent != null) candidates.add(fusedCurrent)

            // If fused failed or has coarse accuracy (> 80m), try direct LocationManager GPS/Network fix
            if (fusedCurrent == null || (fusedCurrent.hasAccuracy() && fusedCurrent.accuracy > 80f)) {
                val managerCurrent = withTimeoutOrNull(6500L) { fetchManagerCurrentLocation(manager) }
                if (managerCurrent != null) candidates.add(managerCurrent)
            }

            if (candidates.isEmpty()) {
                fetchFusedLastLocation()?.let { candidates.add(it) }
                fetchLastKnownManagerLocation(manager)?.let { candidates.add(it) }
            }

            val bestLocation = pickBestLocation(candidates)
                ?: return@withContext Result.failure(
                    IllegalStateException("Sinyal GPS belum tersedia. Pastikan Lokasi (GPS) aktif dan coba di tempat terbuka.")
                )

            val lat = bestLocation.latitude
            val lon = bestLocation.longitude
            val nearest = IndonesiaCities.findNearest(lat, lon)
            val resolved = reverseGeocode(lat, lon)

            val cityName = resolved?.cityName?.takeIf { it.isNotBlank() } ?: nearest.name
            val province = resolved?.province?.takeIf { it.isNotBlank() } ?: nearest.province
            val district = resolved?.district.orEmpty()
            val fullAddress = resolved?.fullAddress.orEmpty()
            val tz = IndonesiaTimeZone.fromLongitude(lon)

            val accuracyMeters = if (bestLocation.hasAccuracy()) bestLocation.accuracy else null
            val altitudeMeters = if (bestLocation.hasAltitude() && bestLocation.altitude != 0.0) bestLocation.altitude else null
            val providerLabel = when (bestLocation.provider) {
                LocationManager.GPS_PROVIDER -> "GPS Satelit Presisi"
                "fused" -> "GPS + Fused High Accuracy"
                LocationManager.NETWORK_PROVIDER -> "Lokasi Jaringan"
                else -> "Lokasi Perangkat"
            }

            Result.success(
                CityLocation(
                    id = "gps_${"%.5f".format(Locale.US, lat)}_${"%.5f".format(Locale.US, lon)}",
                    name = cityName,
                    province = province,
                    latitude = lat,
                    longitude = lon,
                    timeZone = tz,
                    isGps = true,
                    district = district,
                    fullAddress = fullAddress,
                    accuracyMeters = accuracyMeters,
                    altitudeMeters = altitudeMeters,
                    providerLabel = providerLabel,
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun pickBestLocation(locations: List<Location>): Location? {
        if (locations.isEmpty()) return null
        return locations.maxWithOrNull { a, b ->
            val timeDelta = a.time - b.time
            val isSignificantlyNewer = timeDelta > 120_000L
            val isSignificantlyOlder = timeDelta < -120_000L
            when {
                isSignificantlyNewer -> 1
                isSignificantlyOlder -> -1
                else -> {
                    val accA = if (a.hasAccuracy()) a.accuracy else Float.MAX_VALUE
                    val accB = if (b.hasAccuracy()) b.accuracy else Float.MAX_VALUE
                    // Smaller accuracy value (fewer meters) is better
                    accB.compareTo(accA)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchHighAccuracyFusedLocation(): Location? = suspendCancellableCoroutine { cont ->
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }

        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setGranularity(Granularity.GRANULARITY_FINE)
            .setMaxUpdateAgeMillis(15_000L)
            .setDurationMillis(7_500L)
            .build()

        client.getCurrentLocation(request, cts.token)
            .addOnSuccessListener { loc ->
                if (cont.isActive) cont.resume(loc)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFusedLastLocation(): Location? = suspendCancellableCoroutine { cont ->
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation
            .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchManagerCurrentLocation(manager: LocationManager?): Location? {
        if (manager == null) return null
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return null
        }
        return suspendCancellableCoroutine { cont ->
            val cancelSignal = android.os.CancellationSignal()
            cont.invokeOnCancellation { cancelSignal.cancel() }
            runCatching {
                LocationManagerCompat.getCurrentLocation(
                    manager,
                    provider,
                    cancelSignal,
                    context.mainExecutor,
                ) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchLastKnownManagerLocation(manager: LocationManager?): Location? {
        if (manager == null) return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        return pickBestLocation(
            providers.mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            }
        )
    }

    private suspend fun reverseGeocode(lat: Double, lon: Double): GeocodedDetail? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.forLanguageTag("id-ID"))
        return runCatching {
            val addr: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }
            if (addr == null) return@runCatching null

            val subLocality = addr.subLocality?.trim().orEmpty()   // Kelurahan / Desa
            val locality = addr.locality?.trim().orEmpty()         // Kecamatan / Kota
            val subAdmin = addr.subAdminArea?.trim().orEmpty()     // Kota / Kabupaten
            val admin = addr.adminArea?.trim().orEmpty()           // Provinsi
            val street = addr.thoroughfare?.trim().orEmpty()       // Nama Jalan
            val postal = addr.postalCode?.trim().orEmpty()

            val cityPrimary = when {
                subAdmin.isNotBlank() -> subAdmin
                locality.isNotBlank() -> locality
                else -> addr.featureName?.trim().orEmpty()
            }

            val districtParts = buildList {
                if (subLocality.isNotBlank() && !subLocality.equals(cityPrimary, ignoreCase = true)) {
                    add(subLocality)
                }
                if (locality.isNotBlank() &&
                    !locality.equals(subLocality, ignoreCase = true) &&
                    !locality.equals(cityPrimary, ignoreCase = true)
                ) {
                    add(locality)
                }
            }
            val districtText = districtParts.joinToString(", ")

            val fullParts = buildList {
                if (street.isNotBlank()) add(street)
                if (subLocality.isNotBlank()) add(subLocality)
                if (locality.isNotBlank() && !locality.equals(subLocality, ignoreCase = true)) add(locality)
                if (subAdmin.isNotBlank() && !subAdmin.equals(locality, ignoreCase = true)) add(subAdmin)
                if (admin.isNotBlank()) add(admin)
                if (postal.isNotBlank()) add(postal)
            }
            val fullAddress = fullParts.joinToString(", ")
                .ifBlank { addr.getAddressLine(0).orEmpty() }

            if (cityPrimary.isBlank() && fullAddress.isBlank()) null
            else GeocodedDetail(
                cityName = cityPrimary,
                province = admin.ifBlank { "Indonesia" },
                district = districtText,
                fullAddress = fullAddress,
            )
        }.getOrNull()
    }
}
