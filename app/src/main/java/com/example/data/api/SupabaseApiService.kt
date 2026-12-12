package com.example.data.api

import android.util.Log
import com.example.R
import com.example.data.model.GalleryProject
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SupabaseComplaintDto(
    @Json(name = "sender_name") val senderName: String,
    @Json(name = "phone") val phone: String,
    @Json(name = "type") val type: String,
    @Json(name = "message") val message: String,
    @Json(name = "status") val status: String = "pending"
)

interface SupabaseRestApi {
    @GET("portfolio?select=*")
    suspend fun getPortfolioRaw(): List<Map<String, Any?>>

    @Headers("Prefer: return=minimal")
    @POST("complaints")
    suspend fun postComplaint(@Body body: SupabaseComplaintDto): Response<Unit>

    companion object {
        private const val BASE_URL = "https://ucsczvdlxogmktgbuwfs.supabase.co/rest/v1/"
        private const val ANON_KEY = "sb_publishable_APY5D7rR9Yb7eeaD8ZynqQ_47WoPNab"

        fun create(): SupabaseRestApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .addHeader("apikey", ANON_KEY)
                        .addHeader("Authorization", "Bearer $ANON_KEY")
                        .addHeader("Content-Type", "application/json")
                        .build()
                    chain.proceed(req)
                }
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SupabaseRestApi::class.java)
        }
    }
}

class SupabaseApiService(
    private val restApi: SupabaseRestApi = SupabaseRestApi.create()
) {
    suspend fun fetchPortfolioProjects(): List<GalleryProject> {
        return runCatching {
            restApi.getPortfolioRaw().mapNotNull { row ->
                val published = (row["published"] as? Boolean) ?: true
                if (!published) return@mapNotNull null

                val title = row.firstString("title", "name") ?: return@mapNotNull null
                val imageUrl = row.firstString("imageUrl", "image_url", "img", "url").orEmpty()
                val rawId = row["id"]?.toString()?.takeIf { it.isNotBlank() }
                    ?: "sup_${title.hashCode()}"
                val category = row.firstString("category", "service_type", "type") ?: "دهانات"
                val materialName = row.firstString("materialName", "material_name", "material", "description")
                    ?: "تشطيب معتمد من شركة الرضا للدهانات والديكور"
                val colorCode = row.firstString("colorCode", "color_code", "code") ?: "الرضا للديكور"
                val badgeText = row.firstString("badgeText", "badge_text") ?: "تم التنفيذ الفعلي"
                val location = row.firstString("location") ?: "الرضا للدهانات والديكور الحديث"
                val areaSqm = row.firstString("areaSqm", "area_sqm").orEmpty()

                GalleryProject(
                    id = rawId,
                    title = title,
                    description = row.firstString("description") ?: title,
                    location = location,
                    category = category,
                    materialName = materialName,
                    imageUrl = imageUrl,
                    localDrawableRes = R.drawable.img_company_hero_1796760807349,
                    colorCode = colorCode,
                    areaSqm = areaSqm,
                    badgeText = badgeText,
                    published = true
                )
            }
        }.onFailure { err ->
            Log.w("SupabaseApiService", "Supabase portfolio sync skipped: ${err.message}")
        }.getOrDefault(emptyList())
    }

    suspend fun insertComplaint(
        senderName: String,
        phone: String,
        type: String,
        message: String
    ) {
        runCatching {
            val response = restApi.postComplaint(
                SupabaseComplaintDto(
                    senderName = senderName,
                    phone = phone,
                    type = type,
                    message = message
                )
            )
            if (!response.isSuccessful) {
                Log.w("SupabaseApiService", "Supabase complaint insert returned ${response.code()}")
            }
        }.onFailure { err ->
            Log.w("SupabaseApiService", "Supabase complaint insert skipped: ${err.message}")
        }
    }

    private fun Map<String, Any?>.firstString(vararg keys: String): String? {
        for (k in keys) {
            val v = this[k]?.toString()?.trim()
            if (!v.isNullOrEmpty() && v != "null") return v
        }
        return null
    }
}
