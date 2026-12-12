package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderTrackingInfo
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
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.OrderTrackingUiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OrderTrackingScreen(
    trackingState: OrderTrackingUiState,
    defaultPhone: String? = null,
    onSearchByPhone: (String) -> Unit,
    onResetState: () -> Unit,
    onNavigateContact: () -> Unit,
    onBack: () -> Unit
) {
    var phone by remember(defaultPhone) { mutableStateOf(defaultPhone.orEmpty()) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            ElRedaTopBar(
                title = "تتبع طلبي",
                subtitle = "متابعة حالة المعاينة والتنفيذ برقم التليفون",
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
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CreamChip),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrackChanges,
                                    contentDescription = null,
                                    tint = CopperPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "استعلم عن حالة طلبك",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "أدخل رقم التليفون المسجل في طلب المعاينة أو حاسبة المواد.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                onResetState()
                            },
                            label = { Text("رقم التليفون *") },
                            placeholder = { Text("01xxxxxxxxx") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = { onSearchByPhone(phone) }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tracking_phone_input")
                        )

                        CopperGradientButton(
                            onClick = { onSearchByPhone(phone) },
                            enabled = trackingState !is OrderTrackingUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tracking_search_button")
                        ) {
                            if (trackingState is OrderTrackingUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("عرض حالة الطلب", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                when (trackingState) {
                    is OrderTrackingUiState.Idle -> {
                        Surface(
                            color = CreamWarm,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, NeutralBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "مراحل متابعة الطلب:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "1. قيد الانتظار — تم استلام طلبك وجاري المراجعة.\n" +
                                        "2. جاري التنفيذ — تمت المعاينة وبدأ فريق العمل في التنفيذ.\n" +
                                        "3. تم التنفيذ — اكتمل التشطيب والتسليم بنجاح.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    is OrderTrackingUiState.Loading -> Unit

                    is OrderTrackingUiState.Error -> {
                        ErrorBanner(trackingState.message)
                    }

                    is OrderTrackingUiState.NotFound -> {
                        EmptyStateCard(
                            title = "لم يتم العثور على طلب لهذا الرقم",
                            subtitle = "تأكد من كتابة رقم التليفون بشكل صحيح أو احجز معاينة جديدة الآن.",
                            icon = Icons.Rounded.TrackChanges
                        )
                        OutlinedButton(
                            onClick = onNavigateContact,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, CopperPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("اطلب معاينة جديدة", color = CopperPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    is OrderTrackingUiState.Found -> {
                        trackingState.orders.forEach { order ->
                            OrderTrackingResultCard(order = order)
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NeutralBorder),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "هل تحتاج متابعة فورية مع الإدارة؟",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:01115134295")))
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CopperPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, tint = CopperPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اتصال مباشر", color = CopperPrimary, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val msg = Uri.encode("السلام عليكم، أود متابعة حالة طلبي المسجل برقم: $phone")
                                    openExternalUrl(context, "https://wa.me/201115134295?text=$msg")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("واتساب", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingResultCard(order: OrderTrackingInfo) {
    val normStatus = order.status.trim().lowercase()
    val currentStep = when (normStatus) {
        "completed" -> 3
        "reviewed", "in_progress" -> 2
        else -> 1
    }
    val statusLabel = order.statusArabic()
    val statusBg = when (currentStep) {
        3 -> EmeraldSoftBg
        2 -> CreamChip
        else -> Color(0xFFFFF4E5)
    }
    val statusColor = when (currentStep) {
        3 -> EmeraldSuccess
        2 -> CopperPrimary
        else -> Color(0xFFB45309)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, CopperMid.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracking_result_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.serviceType.ifBlank { "طلب معاينة وتنفيذ" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "باقة التشطيب: ${order.finishTier.ifBlank { "لوكس" }} • المساحة: ${order.areaSqm.toInt()} م²",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
                Surface(color = statusBg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            HorizontalDivider(color = NeutralBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TrackingStageStep(
                    label = "قيد الانتظار",
                    icon = Icons.Rounded.HourglassTop,
                    active = currentStep >= 1,
                    completed = currentStep > 1,
                    modifier = Modifier.weight(1f)
                )
                TrackingStageStep(
                    label = "جاري التنفيذ",
                    icon = Icons.Rounded.Engineering,
                    active = currentStep >= 2,
                    completed = currentStep > 2,
                    modifier = Modifier.weight(1f)
                )
                TrackingStageStep(
                    label = "تم التنفيذ",
                    icon = Icons.Rounded.CheckCircle,
                    active = currentStep >= 3,
                    completed = currentStep == 3,
                    modifier = Modifier.weight(1f)
                )
            }

            order.updatedAt?.toDate()?.let { date ->
                val fmt = remember { SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale("ar")) }
                Text(
                    text = "آخر تحديث: ${fmt.format(date)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
private fun TrackingStageStep(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        completed -> EmeraldSoftBg
        active -> CreamChip
        else -> Color(0xFFF3F4F6)
    }
    val tint = when {
        completed -> EmeraldSuccess
        active -> CopperPrimary
        else -> Color(0xFF9CA3AF)
    }

    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) InkPrimary else InkSecondary,
            textAlign = TextAlign.Center
        )
    }
}
