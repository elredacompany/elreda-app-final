package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class JotunColor(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val code: String = "",
    val hex: String = "#C87A3E",
    val imageUrl: String = "",
    @get:Exclude @DrawableRes val localImageRes: Int? = null,
    val category: String = "",
    val finishType: String = "جوتن فينوماستيك",
    val description: String = "",
    val theme: String = "",
    val isPopular: Boolean = false,
    val published: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class GalleryProject(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val category: String = "",
    val materialName: String = "",
    val imageUrl: String = "",
    @get:Exclude @DrawableRes val localDrawableRes: Int? = null,
    val colorCode: String = "",
    val areaSqm: String = "",
    val badgeText: String = "تم التنفيذ الفعلي",
    val published: Boolean = true
)

enum class RoomKind(val labelPrefix: String) {
    ROOM("غرفة"),
    RECEPTION("ريسبشن"),
    HALLWAY("طرقة / فراغ")
}

data class RoomSpaceInput(
    val id: String,
    val kind: RoomKind,
    val index: Int,
    val lengthMeters: String,
    val widthMeters: String,
    val heightMeters: String,
    val openingsSqm: String
) {
    val displayTitle: String
        get() = "${kind.labelPrefix} $index"
}

data class RoomCalculationSummary(
    val spaceId: String,
    val ceilingSqm: Double,
    val netWallsSqm: Double,
    val totalSqm: Double
)

enum class FinishingTier(
    val labelAr: String,
    val badgeTitle: String,
    val summaryDescription: String
) {
    ECONOMIC(
        labelAr = "اقتصادي",
        badgeTitle = "اقتصادي (توفير ذكي)",
        summaryDescription = "تأسيس موفر مع دهان بلاستيك اقتصادي عالي التغطية ومناسب للميزانية المحدودة."
    ),
    LUX(
        labelAr = "لوكس",
        badgeTitle = "لوكس (الجودة القياسية)",
        summaryDescription = "تأسيس متوازن ومعجون تنعيم متين مع دهانات جوتن الأصلية عالية الجودة."
    ),
    SUPER_LUX(
        labelAr = "سوبر لوكس",
        badgeTitle = "سوبر لوكس (تشطيب فاخر)",
        summaryDescription = "تأسيس مكثف وسنفرة ميكانيكية كاملة مع دهانات جوتن فينوماستيك الفاخرة المقاومة للغسيل."
    );

    companion object {
        fun fromLabel(label: String?): FinishingTier {
            val clean = label?.trim().orEmpty()
            return entries.firstOrNull { it.labelAr == clean } ?: LUX
        }
    }
}

enum class WorkType(
    val labelAr: String,
    val firestoreValue: String,
    val shortHint: String
) {
    PAINTS_ONLY(
        labelAr = "دهانات فقط",
        firestoreValue = "دهانات فقط",
        shortHint = "حساب كامل لدهانات الغرف والأسقف مع استبعاد حوائط المطابخ والحمامات."
    ),
    PAINTS_AND_CERAMIC(
        labelAr = "دهانات وسيراميك",
        firestoreValue = "دهانات وسيراميك",
        shortHint = "حساب الدهانات المطلوبة مع التنبيه لحجز معاينة سيراميك ميدانية."
    ),
    CERAMIC_ONLY(
        labelAr = "سيراميك فقط",
        firestoreValue = "سيراميك فقط",
        shortHint = "مقايسة السيراميك تتم بالمعاينة الميدانية لتحديد الأمتار والغراء والمونة."
    );

    companion object {
        fun fromLabel(label: String?): WorkType {
            val clean = label?.trim().orEmpty()
            return entries.firstOrNull { it.labelAr == clean || it.firestoreValue == clean } ?: PAINTS_ONLY
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CalculatorLead(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val phone: String = "",
    val areaSqm: Double = 0.0,
    val finishTier: String = FinishingTier.LUX.labelAr,
    val workType: String = WorkType.PAINTS_ONLY.firestoreValue,
    val kitchensCount: Int = 0,
    val bathroomsCount: Int = 0,
    val notes: String? = null,
    val materialsSummary: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InspectionOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val phone: String = "",
    val address: String = "",
    val serviceType: String = "",
    val finishTier: String = FinishingTier.LUX.labelAr,
    val workType: String = WorkType.PAINTS_ONLY.firestoreValue,
    val kitchensCount: Int = 0,
    val bathroomsCount: Int = 0,
    val areaSqm: Double = 100.0,
    val colorCode: String = "",
    val preferredDate: String? = null,
    val notes: String? = null,
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderTrackingInfo(
    @DocumentId val id: String = "",
    val orderId: String = "",
    val serviceType: String = "",
    val finishTier: String = FinishingTier.LUX.labelAr,
    val areaSqm: Double = 0.0,
    val status: String = "pending",
    val updatedAt: Timestamp? = null
) {
    fun statusArabic(): String = when (status.trim().lowercase()) {
        "completed" -> "تم التنفيذ"
        "reviewed", "in_progress" -> "جاري التنفيذ"
        else -> "قيد الانتظار"
    }
}

@Keep
@IgnoreExtraProperties
data class VisitorStats(
    @DocumentId val id: String = "visitorStats",
    val totalVisits: Long = 0L,
    val uniqueVisitors: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClientReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clientName: String = "",
    val areaLocation: String = "",
    val serviceType: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomerFeedback(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val phone: String = "",
    val type: String = "suggestion",
    val message: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class FaqItem(
    val id: String,
    val question: String,
    val answer: String,
    val category: String
)

data class MaterialEstimateItem(
    val name: String,
    val quantityText: String,
    val stage: String
)

data class MaterialCalculationResult(
    val ceilingTotalSqm: Double,
    val netWallsTotalSqm: Double,
    val totalPaintAreaSqm: Double,
    val finishTier: FinishingTier = FinishingTier.LUX,
    val workType: WorkType = WorkType.PAINTS_ONLY,
    val kitchensCount: Int = 0,
    val bathroomsCount: Int = 0,
    val serviceCeilingSqm: Double = 0.0,
    val excludedCeramicWallsSqm: Double = 0.0,
    val requiresCeramicInspection: Boolean = false,
    val roomSummaries: Map<String, RoomCalculationSummary> = emptyMap(),
    val items: List<MaterialEstimateItem> = emptyList()
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val isError: Boolean = false
)
