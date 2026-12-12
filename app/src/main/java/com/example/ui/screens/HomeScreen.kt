package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.api.CuratedCatalog
import com.example.data.model.ClientReview
import com.example.data.model.FaqItem
import com.example.data.model.GalleryProject
import com.example.data.model.UiState
import com.example.ui.components.CopperGradientButton
import com.example.ui.components.WrittenContractBannerCard
import com.example.ui.components.WrittenContractSampleDialog
import com.example.ui.theme.AiHeaderCenter
import com.example.ui.theme.AmberStar
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.CreamChip
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.DarkAiHeaderBrush
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InstagramPink
import com.example.ui.theme.LuxurySerifFontFamily
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.WhatsAppGreen

@Composable
fun HomeScreen(
    userName: String?,
    galleryState: UiState<List<GalleryProject>>,
    reviewsState: UiState<List<ClientReview>>,
    faqItems: List<FaqItem>,
    onNavigateRoute: (String) -> Unit
) {
    val context = LocalContext.current
    val portfolioPreview = when (galleryState) {
        is UiState.Success -> galleryState.data.take(3)
        else -> CuratedCatalog.PORTFOLIO_ITEMS.take(3)
    }
    val reviewsPreview = when (reviewsState) {
        is UiState.Success -> reviewsState.data.take(3)
        else -> CuratedCatalog.clientReviews.take(3)
    }
    val faqPreview = faqItems.take(3)
    var expandedFaqId by remember { mutableStateOf<String?>(faqPreview.firstOrNull()?.id) }
    var showContractDialog by remember { mutableStateOf(false) }

    if (showContractDialog) {
        WrittenContractSampleDialog(onDismiss = { showContractDialog = false })
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 880.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. HERO CARD + Free Consultation Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, CopperMid.copy(alpha = 0.42f)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.elreda_logo),
                                contentDescription = "شعار شركة الرضا للدهانات والديكور",
                                modifier = Modifier.size(92.dp),
                                contentScale = ContentScale.Fit
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    color = CreamChip,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "شغل محترف ومضمون",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CopperPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "شركة الرضا للدهانات والديكور",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "AL REDA PAINTS & DECOR",
                                    fontFamily = LuxurySerifFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CopperMid,
                                    letterSpacing = 1.1.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            color = CreamChip.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_company_intro_statement")
                        ) {
                            Text(
                                text = "تنفيذ وتجديد كافة أعمال الدهانات والديكورات، بدءاً من إحياء الكلاسيكيات العريقة وصولاً إلى أحدث صيحات التصميم العصري بأعلى معايير الجودة.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 24.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }

                        // Crisp architectural showcase banner under intro statement (prevents empty gap)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CreamWarm)
                                .testTag("home_hero_showcase_banner")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_company_hero_1796760807349),
                                contentDescription = "نماذج تشطيبات شركة الرضا للدهانات والديكور",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.52f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "خبرة +15 عاماً • دهانات جوتن وديكورات عصرية",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    color = CopperPrimary,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "إشراف هندسي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        val greeting = if (!userName.isNullOrBlank()) {
                            "أهلاً بك يا $userName — تشطيبات دهانات وديكورات على المفتاح"
                        } else {
                            "تشطيبات دهانات معمارية وديكورات فاخرة على المفتاح"
                        }
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            color = CreamWarm,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.38f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "نقدم استشارة مجانية",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "معاينة موقعك وحساب الكميات بدقة بإشراف فريقنا الهندسي",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                                CopperGradientButton(
                                    onClick = { onNavigateRoute("contact") },
                                    modifier = Modifier.testTag("home_cta_book_now")
                                ) {
                                    Text("احجز الآن ←", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Track Order Button
                        OutlinedButton(
                            onClick = { onNavigateRoute("order_tracking") },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, CopperPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_track_order_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrackChanges,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تتبع حالة طلبك",
                                color = CopperPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Written Contract Trust Banner ("نعمل بعقد رسمي يضمن حقوقك" + "شاهد نموذج العقد")
                WrittenContractBannerCard(
                    onViewContract = { showContractDialog = true }
                )

                // 2. QUICK ACTION GRID (2x3)
                Text(
                    text = "خدمات وأدوات التطبيق السريعة:",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )

                val quickActions = listOf(
                    Triple("حاسبة المواد", "calculator", Icons.Rounded.Calculate),
                    Triple("كتالوج جوتن", "jotun_colors", Icons.Rounded.Palette),
                    Triple("معرض الأعمال", "portfolio", Icons.Rounded.PhotoLibrary),
                    Triple("طلب معاينة", "contact", Icons.Rounded.CalendarMonth),
                    Triple("الشكاوى والاقتراحات", "feedback", Icons.Rounded.Feedback),
                    Triple("خدمة العملاء", "customer_service", Icons.Rounded.HeadsetMic)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickActions.chunked(if (isWide) 3 else 2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (label, route, icon) ->
                                Surface(
                                    onClick = { onNavigateRoute(route) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, NeutralBorder),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("home_quick_$route")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(CreamChip),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                tint = CopperPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. DARK SMART ADVISOR AI BANNER
                Card(
                    onClick = { onNavigateRoute("smart_advisor") },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.65f)),
                    colors = CardDefaults.cardColors(containerColor = AiHeaderCenter),
                    modifier = Modifier.testTag("home_ai_advisor_banner")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkAiHeaderBrush)
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(CopperPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "المستشار الذكي لشركة الرضا",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                color = CopperPrimary,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "AI",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "اسأله عن ألوان مثل كالبريز 0552 أو احسب خامات شقتك فوراً",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(WhatsAppGreen)
                                )
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ابدأ المحادثة الهندسية الآن",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "متاح 24/7 ←",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CopperMid,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. WHY CHOOSE US (2x2 Grid)
                Text(
                    text = "ليه تختار الرضا؟",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )

                val whyCards = listOf(
                    Triple("+750 مشروع منجز", "تشطيبات فاخرة داخل التجمع والشيخ زايد", Icons.Rounded.Engineering),
                    Triple("خبرة +15 عاماً", "تنفيذ متقن بإشراف هندسي كامل", Icons.Rounded.EmojiEvents),
                    Triple("ضمان 100%", "على جودة التأسيس وثبات الألوان", Icons.Rounded.Verified),
                    Triple("تقييم 5 نجوم", "ثقة عملائنا في كل مراحل التسليم", Icons.Rounded.Star)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    whyCards.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (title, desc, icon) ->
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, NeutralBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(CreamChip),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (icon == Icons.Rounded.Star) AmberStar else CopperPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. WORK PROCESS (01, 02, 03)
                Text(
                    text = "خطوات العمل وتنفيذ مشروعك",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )

                val steps = listOf(
                    Triple("01", "معاينة مجانية", "زيارة الموقع ورفع المقاسات بدقة"),
                    Triple("02", "عرض سعر", "مقايسة شفافة للخامات والتكلفة"),
                    Triple("03", "تنفيذ وتسليم", "تسليم على المفتاح في الموعد المحدد")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    steps.forEach { (num, title, subtitle) ->
                        Surface(
                            color = CreamWarm,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.3f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = num,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CopperPrimary
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                // 6. EXECUTION STAGES CARD
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, tint = CopperPrimary)
                            Text(
                                text = "مراحل التنفيذ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = "السيلر المعالج - التأسيس حسب الباقة (اقتصادي / لوكس / سوبر لوكس) - الصنفرة الميكانيكية - بطانة - تشطيب نهائي معتمد",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        OutlinedButton(
                            onClick = { onNavigateRoute("contact") },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, CopperMid),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("احجز معاينة ←", color = CopperPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 7. LATEST PORTFOLIO SHOWCASE (First 3 Projects)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "أحدث تشطيباتنا المنفذة",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onNavigateRoute("portfolio") }) {
                        Text("معرض الأعمال ←", color = CopperPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                if (portfolioPreview.isEmpty()) {
                    PortfolioComingSoonPlaceholder(
                        onExploreClick = { onNavigateRoute("portfolio") }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        portfolioPreview.forEach { project ->
                            Card(
                                onClick = { onNavigateRoute("portfolio") },
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, NeutralBorder),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(CreamWarm),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (project.imageUrl.isNotBlank()) {
                                            SubcomposeAsyncImage(
                                                model = ImageRequest.Builder(context)
                                                    .data(project.imageUrl)
                                                    .crossfade(true)
                                                    .build(),
                                                contentDescription = project.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                                loading = {
                                                    PortfolioThumbnailPlaceholder(
                                                        fallbackDrawableRes = project.localDrawableRes
                                                    )
                                                },
                                                error = {
                                                    PortfolioThumbnailPlaceholder(
                                                        fallbackDrawableRes = project.localDrawableRes
                                                    )
                                                }
                                            )
                                        } else {
                                            PortfolioThumbnailPlaceholder(
                                                fallbackDrawableRes = project.localDrawableRes
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            color = EmeraldSoftBg,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = project.badgeText.ifBlank { "تم التنفيذ الفعلي" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = project.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = project.materialName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 8. CUSTOMER REVIEWS PREVIEW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "آراء العملاء وتقييماتهم",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onNavigateRoute("reviews") }) {
                        Text("جميع التقييمات ←", color = CopperPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    reviewsPreview.forEach { review ->
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, NeutralBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = review.clientName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                        Surface(
                                            color = EmeraldSoftBg,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "عميل موثق",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Row {
                                        repeat(review.rating.coerceIn(1, 5)) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = AmberStar,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { onNavigateRoute("reviews") },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("أضف تقييمك الآن", color = CopperPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                // 9. FAQ PREVIEW (Top 3 with copper "س" badge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الأسئلة الشائعة حول التشطيب",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onNavigateRoute("faq") }) {
                        Text("المزيد من الأسئلة ←", color = CopperPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    faqPreview.forEach { faq ->
                        val expanded = expandedFaqId == faq.id
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, if (expanded) CopperMid else NeutralBorder),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize()
                                .clickable { expandedFaqId = if (expanded) null else faq.id }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(CopperPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "س",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = faq.question,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = CopperPrimary
                                    )
                                }
                                if (expanded) {
                                    Text(
                                        text = faq.answer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // 10. COVERAGE BANNER & FOOTER
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamWarm),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CopperPrimary)
                            Text(
                                text = "نخدم القاهرة الكبرى وقريباً في باقي المحافظات",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "التجمع الخامس - القاهرة الجديدة | الشيخ زايد • 0111 513 4295",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SocialPillButton(
                                label = "واتساب",
                                color = WhatsAppGreen,
                                onClick = { openExternalUrl(context, "https://wa.me/201115134295") }
                            )
                            SocialPillButton(
                                label = "اتصال",
                                color = CopperPrimary,
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:01115134295")))
                                    }
                                }
                            )
                            SocialPillButton(
                                label = "فيسبوك",
                                color = FacebookBlue,
                                onClick = { openExternalUrl(context, "https://www.facebook.com/share/19myF656FZ/") }
                            )
                            SocialPillButton(
                                label = "إنستجرام",
                                color = InstagramPink,
                                onClick = { openExternalUrl(context, "https://www.instagram.com/el_reda_paints__decorations?rpxt=M2ZqZDB1aHZmaHd2") }
                            )
                        }
                        TextButton(onClick = { onNavigateRoute("terms") }) {
                            Text("الشروط والأحكام", color = InkSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun PortfolioThumbnailPlaceholder(fallbackDrawableRes: Int?) {
    if (fallbackDrawableRes != null) {
        Image(
            painter = painterResource(id = fallbackDrawableRes),
            contentDescription = "صورة عمل منفذ من شركة الرضا",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamWarm)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.elreda_logo),
                contentDescription = "شعار شركة الرضا",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun PortfolioComingSoonPlaceholder(
    onExploreClick: () -> Unit
) {
    Card(
        onClick = onExploreClick,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = CreamWarm),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_portfolio_placeholder")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.elreda_logo),
                contentDescription = "شعار شركة الرضا للدهانات والديكور",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(84.dp)
            )
            Text(
                text = "شاهد أحدث أعمالنا قريباً",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "نعمل على تحديث صور مشاريعنا المنفذة حديثاً بالتجمع الخامس والشيخ زايد",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SocialPillButton(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (label == "اتصال") Icons.Rounded.Call else Icons.Rounded.Chat,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

internal fun openExternalUrl(context: android.content.Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
        .onFailure {
            Toast.makeText(context, "تعذر فتح الرابط على هذا الجهاز", Toast.LENGTH_SHORT).show()
        }
}
