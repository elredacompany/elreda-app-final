package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class GrowthSummary(
    val landingVisits: Long = 0L,
    val uniqueLandingVisitors: Long = 0L,
    val downloadClicks: Long = 0L,
    val androidClicks: Long = 0L,
    val iosClicks: Long = 0L,
    val desktopViews: Long = 0L,
    val totalShares: Long = 0L,
    val deepLinkOpens: Long = 0L,
    val deferredInstalls: Long = 0L,
    val newRegistrations: Long = 0L,
    val serviceRequests: Long = 0L,
    val sourceWhatsapp: Long = 0L,
    val sourceFacebook: Long = 0L,
    val sourceInstagram: Long = 0L,
    val sourceTiktok: Long = 0L,
    val sourceGoogle: Long = 0L,
    val sourceWeb: Long = 0L,
    val sourceShare: Long = 0L,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DesignStatsItem(
    @DocumentId val id: String = "",
    val designId: String = "",
    val title: String = "",
    val shareCount: Long = 0L,
    val openCount: Long = 0L,
    val requestCount: Long = 0L,
    val published: Boolean = true,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShareLinkRecord(
    @DocumentId val id: String = "",
    val shareId: String = "",
    val designId: String = "",
    val designTitle: String = "",
    val channel: String = "share",
    val clicks: Long = 0L,
    val installs: Long = 0L,
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class ChannelPerformance(
    val sourceKey: String,
    val labelAr: String,
    val count: Long
)

data class GrowthDashboardData(
    val summary: GrowthSummary = GrowthSummary(),
    val appTotalVisits: Long = 0L,
    val appUniqueVisitors: Long = 0L,
    val topChannels: List<ChannelPerformance> = emptyList(),
    val bestChannel: ChannelPerformance? = null,
    val designStats: List<DesignStatsItem> = emptyList(),
    val recentShareLinks: List<ShareLinkRecord> = emptyList()
)
