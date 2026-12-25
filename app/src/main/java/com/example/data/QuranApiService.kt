package com.example.data

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlQuranPageResponse(
    val code: Int,
    val status: String,
    val data: AlQuranPagePayload,
)

@JsonClass(generateAdapter = true)
data class AlQuranPagePayload(
    val number: Int,
    val ayahs: List<AlQuranAyahDto>,
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int,
    val text: String,
    val surah: AlQuranSurahDto,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
)

interface QuranApiService {
    @GET("v1/page/{page}/quran-uthmani")
    suspend fun getPage(@Path("page") page: Int): AlQuranPageResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/"

        fun create(): QuranApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(QuranApiService::class.java)
        }
    }
}
