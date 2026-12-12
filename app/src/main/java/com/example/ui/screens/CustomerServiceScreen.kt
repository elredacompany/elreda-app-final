package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.CopperGradientButton
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.CreamChip
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.LeadSubmitState

@Composable
fun CustomerServiceScreen(
    feedbackSubmitState: LeadSubmitState,
    defaultName: String?,
    defaultPhone: String? = null,
    onSubmitComplaint: (name: String, phone: String, type: String, message: String) -> Unit,
    onResetFeedbackState: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val context = LocalContext.current
    var type by remember { mutableStateOf("complaint") }
    var name by remember(defaultName) { mutableStateOf(defaultName.orEmpty()) }
    var phone by remember(defaultPhone) { mutableStateOf(defaultPhone.orEmpty()) }
    var message by remember { mutableStateOf("") }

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
                .widthIn(max = 780.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Instant Call & WhatsApp Card
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CreamChip),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HeadsetMic,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "مركز خدمة العملاء",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "مكالمة فورية أو شات سريع • 0111 513 4295",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CopperPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CopperGradientButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:01115134295"))
                                runCatching { context.startActivity(intent) }
                                    .onFailure {
                                        Toast.makeText(context, "تعذر فتح تطبيق الاتصال", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cs_call_button")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مكالمة فورية")
                        }

                        Button(
                            onClick = { openExternalUrl(context, "https://wa.me/201115134295") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("cs_whatsapp_button")
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("شات سريع", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Inline Complaint / Inquiry Form -> Firestore + Supabase + Telegram
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "أرسل شكوى أو استفسار مباشر للإدارة",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = type == "complaint",
                            onClick = { type = "complaint" },
                            label = { Text("شكوى") }
                        )
                        FilterChip(
                            selected = type == "suggestion",
                            onClick = { type = "suggestion" },
                            label = { Text("استفسار / اقتراح") }
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; onResetFeedbackState() },
                        label = { Text("اسم العميل *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("cs_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; onResetFeedbackState() },
                        label = { Text("رقم الهاتف للتواصل *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("cs_phone_input")
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it; onResetFeedbackState() },
                        label = { Text("تفاصيل الشكوى أو الاستفسار *") },
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("cs_message_input")
                    )

                    when (feedbackSubmitState) {
                        is LeadSubmitState.Error -> ErrorBanner(feedbackSubmitState.message)
                        is LeadSubmitState.Success -> {
                            Surface(color = EmeraldSoftBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    Text(
                                        text = "تم حفظ وإرسال رسالتك إلى قاعدة بيانات شركة الرضا بنجاح وسنتواصل معك فوراً.",
                                        color = EmeraldSuccess
                                    )
                                }
                            }
                        }
                        else -> Unit
                    }

                    CopperGradientButton(
                        onClick = { onSubmitComplaint(name, phone, type, message) },
                        enabled = feedbackSubmitState !is LeadSubmitState.Submitting,
                        modifier = Modifier.fillMaxWidth().testTag("cs_submit_complaint_button")
                    ) {
                        if (feedbackSubmitState is LeadSubmitState.Submitting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إرسال الشكوى / الاستفسار")
                        }
                    }
                }
            }

            Text(
                text = "خدمات الدعم والمعلومات",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )

            val menuItems = listOf(
                Triple("طلب معاينة وحجز موعد", "احجز زيارة هندسية لموقعك مجاناً", Icons.Rounded.CalendarMonth to "contact"),
                Triple("الأسئلة الشائعة", "إجابات وافية حول المعجون والدهانات والضمان", Icons.Rounded.HelpOutline to "faq"),
                Triple("آراء وتقييمات العملاء", "تجارب عملائنا في التجمع الخامس والشيخ زايد", Icons.Rounded.Star to "reviews"),
                Triple("من نحن", "تعرف على تاريخ شركة الرضا وخبرة 15+ عاماً", Icons.Rounded.Info to "about"),
                Triple("الشروط والأحكام", "سياسة الضمان وجودة التنفيذ المعتمدة", Icons.Rounded.Description to "terms")
            )

            menuItems.forEach { (title, subtitle, iconAndRoute) ->
                ServiceMenuRow(
                    title = title,
                    subtitle = subtitle,
                    icon = iconAndRoute.first,
                    onClick = { onNavigateRoute(iconAndRoute.second) }
                )
            }
        }
    }
}

@Composable
private fun ServiceMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, NeutralBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CreamChip),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = CopperPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = null,
                tint = InkSecondary
            )
        }
    }
}
