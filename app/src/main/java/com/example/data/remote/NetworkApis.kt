package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ---- AlAdhan API (Method 20 = Kemenag RI) ----

@JsonClass(generateAdapter = true)
data class AlAdhanResponse(
    val code: Int,
    val data: AlAdhanData?,
)

@JsonClass(generateAdapter = true)
data class AlAdhanData(
    val timings: AlAdhanTimings,
    val date: AlAdhanDate?,
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimings(
    val Imsak: String,
    val Fajr: String,
    val Sunrise: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String,
)

@JsonClass(generateAdapter = true)
data class AlAdhanDate(
    val hijri: AlAdhanHijri?,
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijri(
    val day: String?,
    val month: AlAdhanHijriMonth?,
    val year: String?,
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriMonth(
    val en: String?,
    val number: Int?,
)

interface AlAdhanApi {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") dateDdMmYyyy: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 20, // Kemenag RI
        @Query("school") school: Int = 0,  // 0 = Syafi'i, 1 = Hanafi
        @Query("timezonestring") timeZone: String,
    ): AlAdhanResponse
}

// ---- Equran.id v2 API (Indonesian Kemenag Al-Quran) ----

@JsonClass(generateAdapter = true)
data class EquranListResponse(
    val code: Int,
    val data: List<EquranSurahDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class EquranDetailResponse(
    val code: Int,
    val data: EquranSurahDetailDto?,
)

@JsonClass(generateAdapter = true)
data class EquranSurahDto(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val deskripsi: String = "",
    val audioFull: Map<String, String> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class EquranSurahDetailDto(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val deskripsi: String = "",
    val audioFull: Map<String, String> = emptyMap(),
    val ayat: List<EquranAyahDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class EquranAyahDto(
    val nomorAyat: Int,
    val teksArab: String,
    val teksLatin: String,
    val teksIndonesia: String,
    val audio: Map<String, String> = emptyMap(),
)

interface EquranApi {
    @GET("api/v2/surat")
    suspend fun getAllSurahs(): EquranListResponse

    @GET("api/v2/surat/{nomor}")
    suspend fun getSurahDetail(@Path("nomor") nomor: Int): EquranDetailResponse
}

// ---- OpenStreetMap Overpass API (Real Nearby Mosque Finder) ----

@JsonClass(generateAdapter = true)
data class OverpassResponse(
    val elements: List<OverpassElement> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OverpassElement(
    val id: Long = 0L,
    val type: String = "",
    val lat: Double? = null,
    val lon: Double? = null,
    val center: OverpassCenter? = null,
    val tags: Map<String, String>? = null,
)

@JsonClass(generateAdapter = true)
data class OverpassCenter(
    val lat: Double,
    val lon: Double,
)

interface OverpassApi {
    @FormUrlEncoded
    @Headers("User-Agent: AdzaniAndroidApp/1.0 (https://adzani.app)")
    @POST("api/interpreter")
    suspend fun queryNearby(@Field("data") query: String): OverpassResponse
}

object NetworkModule {
    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            )
            .build()
    }

    val alAdhanApi: AlAdhanApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlAdhanApi::class.java)
    }

    val equranApi: EquranApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://equran.id/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(EquranApi::class.java)
    }

    val overpassApi: OverpassApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://overpass-api.de/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OverpassApi::class.java)
    }
}
