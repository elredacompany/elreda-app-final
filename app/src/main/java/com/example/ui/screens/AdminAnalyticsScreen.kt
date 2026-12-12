package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.api.DeepLinkParser
import com.example.data.api.TrafficSource
import com.example.data.model.GalleryProject
import com.example.data.model.GrowthDashboardData
import com.example.data.model.UiState
import com.example.ui.components.CopperGradientButton
import com.example.ui.components.ElRedaTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.CreamChip
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeutralBorder

@Composable
fun AdminAnalyticsScreen(
    dashboardState: UiState<GrowthDashboardData>,
    galleryState: UiState<List<GalleryProject>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val projects = (galleryState as? UiState.Success)?.data.orEmpty()
    var selectedSource by remember { mutableStateOf(TrafficSource.FACEBOOK) }
    var selectedDesignId by remember { mutableStateOf<String?>(null) }

    val generatedCampaignUrl = remember(selectedSource, selectedDesignId) {
        DeepLinkParser.buildCampaignLink(
            source = selectedSource,
            designId = selectedDesignId,
            campaign = "elreda_2027"
        )
    }

    Scaffold(
        topBar = {
            ElRedaTopBar(
                title = "إحصائيات الانتشار والحملات",
                subtitle = "بيانات حية من Firestore • بدون أي أرقام افتراضية",
                onBackClick = onBack
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (dashboardState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CopperPrimary)
                        }
                    }

                    is UiState.Error -> {
                        ErrorBanner(message = dashboardState.message)
                    }

                    is UiState.Success -> {
                        val data = dashboardState.data
                        val s = data.summary

                        // Top performing source spotlight
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.2.dp, CopperMid.copy(alpha = 0.45f)),
                            colors = CardDefaults.cardColors(containerColor = CreamWarm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analytics_best_channel_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = CopperPrimary.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = CopperPrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "أفضل مصدر للزيارات حتى الآن",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkSecondary
                                    )
                                    val best = data.bestChannel
                                    if (best != null && best.count > 0L) {
                                        Text(
                                            text = "${best.labelAr} (${best.count} زيارة)",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = CopperPrimary
                                        )
                                    } else {
                                        Text(
                                            text = "لم تُسجل زيارات مصادر بعد (العدادات عند 0)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }

                        // Primary Real KPIs Grid (2x2 rows)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiMetricCard(
                                title = "زيارات صفحة التحميل",
                                value = s.landingVisits.toString(),
                                subtitle = "زوار فريدون: ${s.uniqueLandingVisitors}",
                                icon = Icons.Rounded.Public,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                title = "نقرات التحميل",
                                value = s.downloadClicks.toString(),
                                subtitle = "أندرويد ${s.androidClicks} • آيفون ${s.iosClicks}",
                                icon = Icons.Rounded.Download,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiMetricCard(
                                title = "مشاركات التصاميم",
                                value = s.totalShares.toString(),
                                subtitle = "فتح روابط ذكية: ${s.deepLinkOpens}",
                                icon = Icons.Rounded.Share,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                title = "زيارات داخل التطبيق",
                                value = data.appTotalVisits.toString(),
                                subtitle = "زوار فريدون: ${data.appUniqueVisitors}",
                                icon = Icons.Rounded.Analytics,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiMetricCard(
                                title = "تثبيتات من روابط مشاركة",
                                value = s.deferredInstalls.toString(),
                                subtitle = "حسابات جديدة: ${s.newRegistrations}",
                                icon = Icons.Rounded.GroupAdd,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                title = "طلبات المعاينة والخدمات",
                                value = s.serviceRequests.toString(),
                                subtitle = "معاينة + حاسبة المواد",
                                icon = Icons.Rounded.RequestQuote,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // OS Breakdown Card
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, NeutralBorder),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "توزيع الأجهزة على صفحة التحميل",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    OsMiniBadge(
                                        icon = Icons.Rounded.PhoneAndroid,
                                        label = "أندرويد (Play)",
                                        count = s.androidClicks,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OsMiniBadge(
                                        icon = Icons.Rounded.PhoneIphone,
                                        label = "آيفون / آيباد",
                                        count = s.iosClicks,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OsMiniBadge(
                                        icon = Icons.Rounded.Public,
                                        label = "كمبيوتر (QR)",
                                        count = s.desktopViews,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Traffic Channels Ranking
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, NeutralBorder),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "ترتيب مصادر الزيارات (حقيقي)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                val maxChannel = (data.topChannels.maxOfOrNull { it.count } ?: 0L).coerceAtLeast(1L)
                                data.topChannels.forEach { channel ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = channel.labelAr,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "${channel.count}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = CopperPrimary
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = {
                                                if (channel.count == 0L) 0f
                                                else (channel.count.toFloat() / maxChannel.toFloat()).coerceIn(0.05f, 1f)
                                            },
                                            color = CopperPrimary,
                                            trackColor = Color(0xFFF1ECE7),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(CircleShape)
                                        )
                                    }
                                }
                            }
                        }

                        // Design Stats Breakdown
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, NeutralBorder),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "التصاميم الأكثر مشاركة وتفاعلاً",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                if (data.designStats.isEmpty()) {
                                    EmptyStateCard(
                                        title = "لا توجد مشاركات مسجلة بعد",
                                        subtitle = "بمجرد ضغط أي عميل على «مشاركة التصميم» ستظهر الإحصائيات الحية هنا فوراً.",
                                        icon = Icons.Rounded.Share
                                    )
                                } else {
                                    data.designStats.take(10).forEachIndexed { idx, item ->
                                        if (idx > 0) {
                                            HorizontalDivider(color = NeutralBorder.copy(alpha = 0.6f))
                                        }
                                        Column(
                                            modifier = Modifier.padding(vertical = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = item.title.ifBlank { item.designId },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    text = "مشاركات: ${item.shareCount}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = CopperPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "فتحات: ${item.openCount}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = InkSecondary
                                                )
                                                Text(
                                                    text = "طلبات خدمة: ${item.requestCount}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = EmeraldSuccess,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Recent Share Links
                        if (data.recentShareLinks.isNotEmpty()) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, NeutralBorder),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "أحدث روابط التتبع المستقلة (${data.recentShareLinks.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    data.recentShareLinks.take(8).forEachIndexed { idx, link ->
                                        if (idx > 0) {
                                            HorizontalDivider(color = NeutralBorder.copy(alpha = 0.55f))
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = link.designTitle.ifBlank { link.designId },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = InkPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "كود التتبع: ${link.shareId} • نقرات: ${link.clicks}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkSecondary
                                                )
                                            }
                                            Surface(
                                                color = EmeraldSoftBg,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "تثبيت: ${link.installs}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldSuccess,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Unified External Campaign Link Builder
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.2.dp, CopperMid.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.testTag("campaign_link_builder_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = CopperPrimary
                            )
                            Text(
                                text = "مولّد روابط الحملات الموحدة (السوشيال والإعلانات)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = "اختر منصة الإعلان والتصميم المستهدف للحصول على رابط ذكي موحد يتتبع الزيارات ويفتح التطبيق أو المتجر تلقائياً:",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    TrafficSource.FACEBOOK,
                                    TrafficSource.INSTAGRAM,
                                    TrafficSource.TIKTOK,
                                    TrafficSource.WHATSAPP,
                                    TrafficSource.GOOGLE,
                                    TrafficSource.WEB
                                )
                            ) { src ->
                                FilterChip(
                                    selected = selectedSource == src,
                                    onClick = { selectedSource = src },
                                    label = { Text(src.labelAr) }
                                )
                            }
                        }

                        if (projects.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedDesignId == null,
                                        onClick = { selectedDesignId = null },
                                        label = { Text("رابط التطبيق العام") }
                                    )
                                }
                                items(projects, key = { "camp_${it.id}" }) { proj ->
                                    FilterChip(
                                        selected = selectedDesignId == proj.id,
                                        onClick = { selectedDesignId = proj.id },
                                        label = {
                                            Text(
                                                text = proj.title.take(24),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        Surface(
                            color = Color(0xFFF7F6F3),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeutralBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = CopperPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = generatedCampaignUrl,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("campaign_url", generatedCampaignUrl))
                                    Toast.makeText(context, "تم نسخ رابط الحملة بنجاح", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, CopperPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_campaign_link_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = CopperPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("نسخ الرابط", color = CopperPrimary, fontWeight = FontWeight.Bold)
                            }

                            CopperGradientButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "شاهد أحدث تشطيبات شركة الرضا للدهانات والديكور وحمّل التطبيق:\n$generatedCampaignUrl"
                                        )
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(shareIntent, "مشاركة رابط الحملة"))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("مشاركة الرابط")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NeutralBorder),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = CreamChip,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = CopperPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = CopperPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OsMiniBadge(
    icon: ImageVector,
    label: String,
    count: Long,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFFFAF8F6),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CopperPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
