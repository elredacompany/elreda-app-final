package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class TelegramSendMessageRequest(
    @Json(name = "chat_id") val chatId: String,
    @Json(name = "text") val text: String,
    @Json(name = "parse_mode") val parseMode: String = "HTML",
    @Json(name = "disable_web_page_preview") val disableWebPagePreview: Boolean = true
)

@JsonClass(generateAdapter = true)
data class TelegramSendMessageResponse(
    @Json(name = "ok") val ok: Boolean = false
)

interface TelegramApiService {
    @POST("bot{token}/sendMessage")
    suspend fun sendMessage(
        @Path("token", encoded = true) botToken: String,
        @Body request: TelegramSendMessageRequest
    ): TelegramSendMessageResponse

    companion object {
        private const val BASE_URL = "https://api.telegram.org/"

        fun create(): TelegramApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(TelegramApiService::class.java)
        }
    }
}

class TelegramNotifier(
    private val service: TelegramApiService = TelegramApiService.create()
) {
    private val botToken: String = BuildConfig.TELEGRAM_BOT_TOKEN.trim()
    private val chatId: String = BuildConfig.TELEGRAM_CHAT_ID.trim()

    val isConfigured: Boolean
        get() = botToken.isNotBlank() &&
            botToken != "MY_TELEGRAM_BOT_TOKEN" &&
            chatId.isNotBlank() &&
            chatId != "MY_TELEGRAM_CHAT_ID"

    suspend fun notifyNewVisitor(totalVisits: Long, uniqueVisitors: Long) {
        val message = """
            <b>زائر جديد لتطبيق شركة الرضا للدهانات والديكور</b>
            • إجمالي الزيارات: <b>$totalVisits</b>
            • الزوار الفريدون: <b>$uniqueVisitors</b>
        """.trimIndent()
        sendFormatted(message)
    }

    suspend fun notifyCalculatorLead(
        customerName: String,
        phone: String,
        areaSqm: Double,
        materialsSummary: String,
        notes: String?
    ) {
        val safeNotes = notes?.takeIf { it.isNotBlank() }?.let { "\n• ملاحظات: ${escapeHtml(it)}" }.orEmpty()
        val message = """
            <b>طلب مقايسة جديدة من حاسبة المواد</b>
            • الاسم: ${escapeHtml(customerName)}
            • رقم الهاتف: <code>${escapeHtml(phone)}</code>
            • مساحة الأرضية: <b>${areaSqm.toInt()} م²</b>
            $safeNotes
            
            <b>الكميات المحسوبة:</b>
            ${escapeHtml(materialsSummary)}
        """.trimIndent()
        sendFormatted(message)
    }

    suspend fun notifyOrder(
        customerName: String,
        phone: String,
        address: String,
        serviceType: String,
        areaSqm: Double,
        colorCode: String,
        notes: String?
    ) {
        val safeColor = colorCode.takeIf { it.isNotBlank() }?.let { "\n• كود اللون: ${escapeHtml(it)}" }.orEmpty()
        val safeNotes = notes?.takeIf { it.isNotBlank() }?.let { "\n• تفاصيل إضافية: ${escapeHtml(it)}" }.orEmpty()
        val message = """
            <b>طلب معاينة جديد (شركة الرضا)</b>
            • الاسم: ${escapeHtml(customerName)}
            • رقم الهاتف: <code>${escapeHtml(phone)}</code>
            • العنوان: ${escapeHtml(address)}
            • نوع الخدمة: ${escapeHtml(serviceType)}
            • المساحة التقريبية: <b>${areaSqm.toInt()} م²</b>$safeColor$safeNotes
        """.trimIndent()
        sendFormatted(message)
    }

    suspend fun notifyComplaintOrSuggestion(
        senderName: String,
        phone: String,
        type: String,
        messageText: String
    ) {
        val label = if (type == "complaint") "شكوى عميل جديدة" else "اقتراح جديد من عميل"
        val message = """
            <b>$label — خدمة العملاء</b>
            • الاسم: ${escapeHtml(senderName)}
            • رقم الهاتف: <code>${escapeHtml(phone)}</code>
            • الرسالة:
            ${escapeHtml(messageText)}
        """.trimIndent()
        sendFormatted(message)
    }

    private suspend fun sendFormatted(htmlText: String) {
        if (!isConfigured) {
            Log.d("TelegramNotifier", "Skipping Telegram notification: TELEGRAM_BOT_TOKEN or TELEGRAM_CHAT_ID not configured.")
            return
        }
        runCatching {
            service.sendMessage(
                botToken = botToken,
                request = TelegramSendMessageRequest(
                    chatId = chatId,
                    text = htmlText
                )
            )
        }.onFailure { err ->
            Log.w("TelegramNotifier", "Telegram notification failed: ${err.message}")
        }
    }

    private fun escapeHtml(raw: String): String {
        return raw
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }
}
