package com.example.data.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object IndonesiaCities {
    val defaultCity: CityLocation
        get() = allCities.first { it.id == "jakarta_pusat" }

    // Covers all 38 provinces across WIB, WITA, and WIT
    val allCities: List<CityLocation> = listOf(
        // Sumatera (WIB)
        CityLocation("banda_aceh", "Kota Banda Aceh", "Aceh", 5.5483, 95.3238, IndonesiaTimeZone.WIB),
        CityLocation("medan", "Kota Medan", "Sumatera Utara", 3.5952, 98.6722, IndonesiaTimeZone.WIB),
        CityLocation("padang", "Kota Padang", "Sumatera Barat", -0.9471, 100.4172, IndonesiaTimeZone.WIB),
        CityLocation("pekanbaru", "Kota Pekanbaru", "Riau", 0.5071, 101.4478, IndonesiaTimeZone.WIB),
        CityLocation("batam", "Kota Batam", "Kepulauan Riau", 1.0456, 104.0305, IndonesiaTimeZone.WIB),
        CityLocation("tanjung_pinang", "Kota Tanjung Pinang", "Kepulauan Riau", 0.9186, 104.4665, IndonesiaTimeZone.WIB),
        CityLocation("jambi", "Kota Jambi", "Jambi", -1.6101, 103.6131, IndonesiaTimeZone.WIB),
        CityLocation("palembang", "Kota Palembang", "Sumatera Selatan", -2.9761, 104.7754, IndonesiaTimeZone.WIB),
        CityLocation("pangkal_pinang", "Kota Pangkal Pinang", "Kep. Bangka Belitung", -2.1316, 106.1169, IndonesiaTimeZone.WIB),
        CityLocation("bengkulu", "Kota Bengkulu", "Bengkulu", -3.8004, 102.2655, IndonesiaTimeZone.WIB),
        CityLocation("bandar_lampung", "Kota Bandar Lampung", "Lampung", -5.3971, 105.2668, IndonesiaTimeZone.WIB),
        CityLocation("lhokseumawe", "Kota Lhokseumawe", "Aceh", 5.1801, 97.1507, IndonesiaTimeZone.WIB),
        CityLocation("bukittinggi", "Kota Bukittinggi", "Sumatera Barat", -0.3056, 100.3692, IndonesiaTimeZone.WIB),

        // Jawa (WIB)
        CityLocation("jakarta_pusat", "DKI Jakarta", "DKI Jakarta", -6.2088, 106.8456, IndonesiaTimeZone.WIB),
        CityLocation("serang", "Kota Serang", "Banten", -6.1200, 106.1503, IndonesiaTimeZone.WIB),
        CityLocation("tangerang", "Kota Tangerang", "Banten", -6.1783, 106.6319, IndonesiaTimeZone.WIB),
        CityLocation("bekasi", "Kota Bekasi", "Jawa Barat", -6.2383, 106.9756, IndonesiaTimeZone.WIB),
        CityLocation("depok", "Kota Depok", "Jawa Barat", -6.4025, 106.7942, IndonesiaTimeZone.WIB),
        CityLocation("bogor", "Kota Bogor", "Jawa Barat", -6.5971, 106.8060, IndonesiaTimeZone.WIB),
        CityLocation("bandung", "Kota Bandung", "Jawa Barat", -6.9175, 107.6191, IndonesiaTimeZone.WIB),
        CityLocation("cirebon", "Kota Cirebon", "Jawa Barat", -6.7320, 108.5523, IndonesiaTimeZone.WIB),
        CityLocation("tasikmalaya", "Kota Tasikmalaya", "Jawa Barat", -7.3506, 108.2172, IndonesiaTimeZone.WIB),
        CityLocation("semarang", "Kota Semarang", "Jawa Tengah", -6.9667, 110.4167, IndonesiaTimeZone.WIB),
        CityLocation("surakarta", "Kota Surakarta (Solo)", "Jawa Tengah", -7.5755, 110.8243, IndonesiaTimeZone.WIB),
        CityLocation("purwokerto", "Purwokerto", "Jawa Tengah", -7.4243, 109.2396, IndonesiaTimeZone.WIB),
        CityLocation("yogyakarta", "Kota Yogyakarta", "DI Yogyakarta", -7.7956, 110.3695, IndonesiaTimeZone.WIB),
        CityLocation("surabaya", "Kota Surabaya", "Jawa Timur", -7.2575, 112.7521, IndonesiaTimeZone.WIB),
        CityLocation("malang", "Kota Malang", "Jawa Timur", -7.9666, 112.6326, IndonesiaTimeZone.WIB),
        CityLocation("kediri", "Kota Kediri", "Jawa Timur", -7.8480, 112.0178, IndonesiaTimeZone.WIB),
        CityLocation("jember", "Jember", "Jawa Timur", -8.1845, 113.6681, IndonesiaTimeZone.WIB),
        CityLocation("banyuwangi", "Banyuwangi", "Jawa Timur", -8.2192, 114.3691, IndonesiaTimeZone.WIB),
        CityLocation("pamekasan", "Pamekasan (Madura)", "Jawa Timur", -7.1568, 113.4746, IndonesiaTimeZone.WIB),

        // Bali & Nusa Tenggara (WITA)
        CityLocation("denpasar", "Kota Denpasar", "Bali", -8.6705, 115.2126, IndonesiaTimeZone.WITA),
        CityLocation("mataram", "Kota Mataram", "Nusa Tenggara Barat", -8.5833, 116.1167, IndonesiaTimeZone.WITA),
        CityLocation("bima", "Kota Bima", "Nusa Tenggara Barat", -8.4606, 118.7267, IndonesiaTimeZone.WITA),
        CityLocation("kupang", "Kota Kupang", "Nusa Tenggara Timur", -10.1772, 123.6070, IndonesiaTimeZone.WITA),
        CityLocation("labuan_bajo", "Labuan Bajo", "Nusa Tenggara Timur", -8.4964, 119.8877, IndonesiaTimeZone.WITA),

        // Kalimantan (WIB & WITA)
        CityLocation("pontianak", "Kota Pontianak", "Kalimantan Barat", -0.0263, 109.3425, IndonesiaTimeZone.WIB),
        CityLocation("singkawang", "Kota Singkawang", "Kalimantan Barat", 0.9092, 108.9844, IndonesiaTimeZone.WIB),
        CityLocation("palangka_raya", "Kota Palangka Raya", "Kalimantan Tengah", -2.2161, 113.9140, IndonesiaTimeZone.WIB),
        CityLocation("banjarmasin", "Kota Banjarmasin", "Kalimantan Selatan", -3.3194, 114.5908, IndonesiaTimeZone.WITA),
        CityLocation("balikpapan", "Kota Balikpapan", "Kalimantan Timur", -1.2379, 116.8529, IndonesiaTimeZone.WITA),
        CityLocation("samarinda", "Kota Samarinda", "Kalimantan Timur", -0.4948, 117.1436, IndonesiaTimeZone.WITA),
        CityLocation("ikn_nusantara", "IKN Nusantara", "Kalimantan Timur", -0.9739, 116.7089, IndonesiaTimeZone.WITA),
        CityLocation("tanjung_selor", "Tanjung Selor", "Kalimantan Utara", 2.8375, 117.3653, IndonesiaTimeZone.WITA),
        CityLocation("tarakan", "Kota Tarakan", "Kalimantan Utara", 3.3274, 117.5785, IndonesiaTimeZone.WITA),

        // Sulawesi (WITA)
        CityLocation("manado", "Kota Manado", "Sulawesi Utara", 1.4748, 124.8421, IndonesiaTimeZone.WITA),
        CityLocation("gorontalo", "Kota Gorontalo", "Gorontalo", 0.5435, 123.0568, IndonesiaTimeZone.WITA),
        CityLocation("palu", "Kota Palu", "Sulawesi Tengah", -0.9003, 119.8780, IndonesiaTimeZone.WITA),
        CityLocation("mamuju", "Mamuju", "Sulawesi Barat", -2.6770, 118.8866, IndonesiaTimeZone.WITA),
        CityLocation("makassar", "Kota Makassar", "Sulawesi Selatan", -5.1477, 119.4327, IndonesiaTimeZone.WITA),
        CityLocation("parepare", "Kota Parepare", "Sulawesi Selatan", -4.0135, 119.6255, IndonesiaTimeZone.WITA),
        CityLocation("kendari", "Kota Kendari", "Sulawesi Tenggara", -3.9985, 122.5129, IndonesiaTimeZone.WITA),

        // Maluku & Papua (WIT)
        CityLocation("ternate", "Kota Ternate", "Maluku Utara", 0.7907, 127.3842, IndonesiaTimeZone.WIT),
        CityLocation("sofifi", "Sofifi", "Maluku Utara", 0.7372, 127.5588, IndonesiaTimeZone.WIT),
        CityLocation("ambon", "Kota Ambon", "Maluku", -3.6954, 128.1814, IndonesiaTimeZone.WIT),
        CityLocation("sorong", "Kota Sorong", "Papua Barat Daya", -0.8762, 131.2558, IndonesiaTimeZone.WIT),
        CityLocation("manokwari", "Manokwari", "Papua Barat", -0.8615, 134.0620, IndonesiaTimeZone.WIT),
        CityLocation("nabire", "Nabire", "Papua Tengah", -3.3667, 135.4833, IndonesiaTimeZone.WIT),
        CityLocation("jayapura", "Kota Jayapura", "Papua", -2.5916, 140.6690, IndonesiaTimeZone.WIT),
        CityLocation("wamena", "Wamena", "Papua Pegunungan", -4.0981, 138.9491, IndonesiaTimeZone.WIT),
        CityLocation("merauke", "Merauke", "Papua Selatan", -8.4932, 140.4018, IndonesiaTimeZone.WIT),
    )

    fun findNearest(lat: Double, lon: Double): CityLocation {
        return allCities.minByOrNull { haversineKm(lat, lon, it.latitude, it.longitude) }
            ?: defaultCity
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
