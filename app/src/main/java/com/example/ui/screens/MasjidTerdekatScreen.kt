package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IndonesiaCities
import com.example.data.remote.NetworkModule
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.PrayerUiState
import java.net.URLEncoder
import java.util.Locale

private data class NearbyMosque(
    val id: String,
    val name: String,
    val address: String,
    val lat: Double,
    val lon: Double,
    val distanceKm: Double,
    val denomination: String?,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasjidTerdekatScreen(
    prayerState: PrayerUiState,
    onRefreshGps: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val city = prayerState.city
    val localeId = remember { Locale.forLanguageTag("id-ID") }

    var radiusMeters by remember { mutableIntStateOf(5000) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var mosques by remember { mutableStateOf<List<NearbyMosque>>(emptyList()) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(city.latitude, city.longitude, radiusMeters, reloadKey) {
        isLoading = true
        errorMessage = null
        try {
            val query = """
                [out:json][timeout:20];
                (
                  node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,${city.latitude},${city.longitude});
                  way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,${city.latitude},${city.longitude});
                );
                out center tags 60;
            """.trimIndent()
            val response = NetworkModule.overpassApi.queryNearby(query)
            val parsed = response.elements.mapNotNull { el ->
                val elLat = el.lat ?: el.center?.lat ?: return@mapNotNull null
                val elLon = el.lon ?: el.center?.lon ?: return@mapNotNull null
                val tags = el.tags.orEmpty()
                val rawName = tags["name"] ?: tags["name:id"] ?: "Masjid / Mushola"
                val street = listOfNotNull(
                    tags["addr:street"],
                    tags["addr:suburb"] ?: tags["addr:village"],
                    tags["addr:city"] ?: tags["addr:district"],
                ).filter { it.isNotBlank() }.joinToString(", ")
                val dist = IndonesiaCities.haversineKm(city.latitude, city.longitude, elLat, elLon)
                NearbyMosque(
                    id = "${el.type}_${el.id}",
                    name = rawName,
                    address = street.ifBlank { "Koordinat: ${"%.5f".format(localeId, elLat)}, ${"%.5f".format(localeId, elLon)}" },
                    lat = elLat,
                    lon = elLon,
                    distanceKm = dist,
                    denomination = tags["building"]?.takeIf { it == "mosque" }?.let { "Masjid" },
                )
            }.distinctBy { "${it.name}_${"%.4f".format(it.lat)}_${"%.4f".format(it.lon)}" }
                .sortedBy { it.distanceKm }
            mosques = parsed
        } catch (e: Exception) {
            mosques = emptyList()
            errorMessage = "Gagal memuat data masjid dari OpenStreetMap. Periksa koneksi internet lalu coba lagi."
        } finally {
            isLoading = false
        }
    }

    val filteredMosques = remember(mosques, searchQuery) {
        val q = searchQuery.trim().lowercase(localeId)
        if (q.isEmpty()) mosques
        else mosques.filter {
            it.name.lowercase(localeId).contains(q) || it.address.lowercase(localeId).contains(q)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Masjid Terdekat",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${city.name} • OpenStreetMap Real-time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("masjid_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = onRefreshGps,
                    modifier = Modifier.testTag("masjid_refresh_gps_button"),
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Perbarui lokasi GPS", tint = EmeraldPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Current Coordinates Hero
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldMidnight,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(EmeraldMidnight, EmeraldPrimary)))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Mosque, contentDescription = null, tint = GoldLight)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (city.isGps) "Lokasi GPS Aktif" else "Lokasi Kota Terpilih",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldLight,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = city.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "%.4f, %.4f".format(localeId, city.latitude, city.longitude),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                )
                            }
                        }
                    }
                }

                // Radius Chips + Search
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf(2000 to "2 km", 5000 to "5 km", 10000 to "10 km").forEach { (rad, label) ->
                                FilterChip(
                                    selected = radiusMeters == rad,
                                    onClick = { radiusMeters = rad },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White,
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { reloadKey++ }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari nama masjid atau jalan...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("masjid_search_input"),
                        )
                    }
                }

                when {
                    isLoading -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(color = EmeraldPrimary)
                                Text(
                                    text = "Mencari masjid & mushola di radius ${radiusMeters / 1000} km...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    errorMessage != null -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = errorMessage ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center,
                                    )
                                    Button(
                                        onClick = { reloadKey++ },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Coba Lagi")
                                    }
                                }
                            }
                        }
                    }

                    filteredMosques.isEmpty() -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Mosque,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(36.dp),
                                    )
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "Tidak ada masjid cocok dengan pencarian."
                                        else "Belum ditemukan masjid dalam radius ${radiusMeters / 1000} km di data OpenStreetMap.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (radiusMeters < 10000 && searchQuery.isBlank()) {
                                        OutlinedButton(
                                            onClick = { radiusMeters = 10000 },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Text("Perluas ke 10 km")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Text(
                                text = "Ditemukan ${filteredMosques.size} lokasi terdekat",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldPrimary,
                            )
                        }
                        items(filteredMosques, key = { it.id }) { m ->
                            val distText = if (m.distanceKm < 1.0) {
                                "${(m.distanceKm * 1000).toInt()} m"
                            } else {
                                "${"%.2f".format(localeId, m.distanceKm)} km"
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Mosque,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = m.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = m.address,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = distText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldPrimary,
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            val encodedName = runCatching { URLEncoder.encode(m.name, "UTF-8") }.getOrDefault(m.name)
                                            val geoUri = Uri.parse("geo:${m.lat},${m.lon}?q=${m.lat},${m.lon}($encodedName)")
                                            val intent = Intent(Intent.ACTION_VIEW, geoUri)
                                            runCatching { context.startActivity(intent) }
                                                .onFailure {
                                                    onShowMessage("Tidak ada aplikasi peta untuk membuka rute.")
                                                }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldPrimary,
                                            contentColor = Color.White,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Rute", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
