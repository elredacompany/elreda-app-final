package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FinishingTier
import com.example.data.model.WorkType
import com.example.ui.components.CopperGradientButton
import com.example.ui.components.ElRedaTopBar
import com.example.ui.components.ErrorBanner
import com.example.ui.components.WrittenContractBannerCard
import com.example.ui.components.WrittenContractSampleDialog
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.LeadSubmitState

private const val COMPANY_PHONE = "01115134295"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(
    isGuest: Boolean,
    leadSubmitState: LeadSubmitState,
    defaultName: String?,
    defaultPhone: String? = null,
    prefillServiceType: String? = null,
    prefillWorkType: WorkType? = null,
    prefillFinishTier: FinishingTier? = null,
    prefillKitchensCount: Int = 1,
    prefillBathroomsCount: Int = 1,
    prefillAreaSqm: String? = null,
    prefillColorCode: String? = null,
    prefillNotes: String? = null,
    onSubmitOrder: (
        name: String,
        phone: String,
        address: String?,
        serviceType: String?,
        finishTier: String,
        workType: String,
        kitchensCount: Int,
        bathroomsCount: Int,
        areaSqm: Double,
        colorCode: String?,
        preferredDate: String?,
        notes: String?
    ) -> Unit,
    onResetState: () -> Unit,
    onRequestSignIn: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val serviceOptions = listOf("دهانات جوتن", "بديل الخشب والرخام", "شيبورد MDF", "تشطيب كامل")

    var name by remember(defaultName) { mutableStateOf(defaultName.orEmpty()) }
    var phone by remember(defaultPhone) { mutableStateOf(defaultPhone.orEmpty()) }
    var area by remember(prefillAreaSqm) {
        mutableStateOf(prefillAreaSqm?.takeIf { it.isNotBlank() } ?: "100")
    }
    var selectedWorkType by remember(prefillWorkType) {
        mutableStateOf(prefillWorkType ?: WorkType.PAINTS_ONLY)
    }
    var workTypeMenuExpanded by remember { mutableStateOf(false) }
    var kitchensCount by remember(prefillKitchensCount) {
        mutableIntStateOf(prefillKitchensCount.coerceIn(0, 20))
    }
    var bathroomsCount by remember(prefillBathroomsCount) {
        mutableIntStateOf(prefillBathroomsCount.coerceIn(0, 20))
    }
    var selectedTier by remember(prefillFinishTier) {
        mutableStateOf(prefillFinishTier ?: FinishingTier.LUX)
    }
    var tierMenuExpanded by remember { mutableStateOf(false) }
    var showContractDialog by remember { mutableStateOf(false) }

    var showOptionalFields by remember(prefillColorCode, prefillNotes) {
        mutableStateOf(!prefillColorCode.isNullOrBlank() || !prefillNotes.isNullOrBlank())
    }
    var address by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("") }
    var serviceType by remember(prefillServiceType) {
        mutableStateOf(prefillServiceType?.takeIf { it.isNotBlank() } ?: serviceOptions.first())
    }
    var colorCode by remember(prefillColorCode) { mutableStateOf(prefillColorCode.orEmpty()) }
    var notes by remember(prefillNotes) { mutableStateOf(prefillNotes.orEmpty()) }

    if (showContractDialog) {
        WrittenContractSampleDialog(onDismiss = { showContractDialog = false })
    }

    Scaffold(
        topBar = {
            ElRedaTopBar(
                title = "طلب معاينة سريعة",
                subtitle = "شركة الرضا للدهانات والديكور",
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
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WrittenContractBannerCard(
                    onViewContract = { showContractDialog = true }
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "احجز معاينة في ثوانٍ",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أدخل الاسم ورقم التليفون والمساحة التقريبية ونوع الشغل المطلوب ومستوى التشطيب.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; onResetState() },
                            label = { Text("اسم العميل *") },
                            placeholder = { Text("مثال: محمد أحمد") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("order_name_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; onResetState() },
                            label = { Text("رقم التليفون * (الأساسي للتواصل)") },
                            placeholder = { Text("01xxxxxxxxx") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("order_phone_input")
                        )

                        // Work Type Dropdown ("نوع الشغل المطلوب")
                        ExposedDropdownMenuBox(
                            expanded = workTypeMenuExpanded,
                            onExpandedChange = { workTypeMenuExpanded = !workTypeMenuExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedWorkType.labelAr,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("نوع الشغل المطلوب *") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = workTypeMenuExpanded)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("contact_work_type_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = workTypeMenuExpanded,
                                onDismissRequest = { workTypeMenuExpanded = false }
                            ) {
                                WorkType.entries.forEach { wt ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(wt.labelAr, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = wt.shortHint,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedWorkType = wt
                                            workTypeMenuExpanded = false
                                            onResetState()
                                        }
                                    )
                                }
                            }
                        }

                        // Kitchens & Bathrooms Counters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ContactStepperBox(
                                label = "عدد المطابخ",
                                count = kitchensCount,
                                onIncrement = { kitchensCount = (kitchensCount + 1).coerceAtMost(20); onResetState() },
                                onDecrement = { kitchensCount = (kitchensCount - 1).coerceAtLeast(0); onResetState() },
                                modifier = Modifier.weight(1f)
                            )
                            ContactStepperBox(
                                label = "عدد الحمامات",
                                count = bathroomsCount,
                                onIncrement = { bathroomsCount = (bathroomsCount + 1).coerceAtMost(20); onResetState() },
                                onDecrement = { bathroomsCount = (bathroomsCount - 1).coerceAtLeast(0); onResetState() },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (selectedWorkType != WorkType.PAINTS_ONLY) {
                            Surface(
                                color = CreamWarm,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CopperPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = CopperPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (selectedWorkType == WorkType.CERAMIC_ONLY) {
                                            "مقايسة السيراميك تتم بالمعاينة الميدانية لتحديد الأمتار والغراء والمونة بدقة."
                                        } else {
                                            "تنبيه: نظراً لاختيار (دهانات وسيراميك)، سيتم جدولة معاينة سيراميك ميدانية مع مقايسة الدهانات."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it; onResetState() },
                            label = { Text("المساحة التقريبية (م²) *") },
                            placeholder = { Text("100") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("order_area_input")
                        )

                        ExposedDropdownMenuBox(
                            expanded = tierMenuExpanded,
                            onExpandedChange = { tierMenuExpanded = !tierMenuExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedTier.badgeTitle,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("مستوى التشطيب المطلوب") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = tierMenuExpanded)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("contact_tier_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = tierMenuExpanded,
                                onDismissRequest = { tierMenuExpanded = false }
                            ) {
                                FinishingTier.entries.forEach { tier ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(tier.badgeTitle, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = tier.summaryDescription,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedTier = tier
                                            tierMenuExpanded = false
                                            onResetState()
                                        }
                                    )
                                }
                            }
                        }

                        TextButton(
                            onClick = { showOptionalFields = !showOptionalFields },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (showOptionalFields) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = CopperPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showOptionalFields) {
                                    "إخفاء التفاصيل الإضافية (اختياري)"
                                } else {
                                    "إضافة عنوان أو تاريخ أو ملاحظات (اختياري)"
                                },
                                color = CopperPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AnimatedVisibility(visible = showOptionalFields) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(serviceOptions) { option ->
                                        FilterChip(
                                            selected = serviceType == option,
                                            onClick = { serviceType = option },
                                            label = { Text(option) }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = address,
                                    onValueChange = { address = it; onResetState() },
                                    label = { Text("العنوان التفصيلي (اختياري)") },
                                    placeholder = { Text("التجمع الخامس، الشيخ زايد...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = preferredDate,
                                        onValueChange = { preferredDate = it },
                                        label = { Text("التاريخ المفضل (اختياري)") },
                                        placeholder = { Text("غداً مساءً") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = colorCode,
                                        onValueChange = { colorCode = it },
                                        label = { Text("كود اللون (اختياري)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    label = { Text("ملاحظات إضافية (اختياري)") },
                                    maxLines = 3,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (leadSubmitState is LeadSubmitState.Error) {
                            ErrorBanner(leadSubmitState.message)
                        }
                        if (leadSubmitState is LeadSubmitState.Success) {
                            Surface(
                                color = EmeraldSoftBg,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    Text(
                                        text = "تم إرسال طلب المعاينة بنجاح! يمكنك متابعة حالة الطلب من شاشة تتبع طلبي برقم تليفونك.",
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        CopperGradientButton(
                            onClick = {
                                val normalizedArea = area.trim().replace("٫", ".").replace(",", ".")
                                val parsedArea = normalizedArea.toDoubleOrNull() ?: 0.0
                                onSubmitOrder(
                                    name,
                                    phone,
                                    address.takeIf { it.isNotBlank() },
                                    serviceType.takeIf { it.isNotBlank() },
                                    selectedTier.labelAr,
                                    selectedWorkType.firestoreValue,
                                    kitchensCount,
                                    bathroomsCount,
                                    parsedArea,
                                    colorCode.takeIf { it.isNotBlank() },
                                    preferredDate.takeIf { it.isNotBlank() },
                                    notes.takeIf { it.isNotBlank() }
                                )
                            },
                            enabled = leadSubmitState !is LeadSubmitState.Submitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_submit_order_button")
                        ) {
                            if (leadSubmitState is LeadSubmitState.Submitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("تأكيد حجز المعاينة")
                            }
                        }

                        Button(
                            onClick = {
                                val optionalDetails = buildString {
                                    if (address.isNotBlank()) append("\nالعنوان: $address")
                                    if (preferredDate.isNotBlank()) append("\nالتاريخ المفضل: $preferredDate")
                                    if (colorCode.isNotBlank()) append("\nكود اللون: $colorCode")
                                    if (notes.isNotBlank()) append("\nملاحظات: $notes")
                                }
                                val msg = Uri.encode(
                                    "طلب معاينة سريع:\nالاسم: $name\nالتليفون: $phone\nنوع الشغل: ${selectedWorkType.labelAr}\nمطابخ: $kitchensCount | حمامات: $bathroomsCount\nالمساحة التقريبية: $area م²\nمستوى التشطيب: ${selectedTier.labelAr}$optionalDetails"
                                )
                                openExternalUrl(context, "https://wa.me/201115134295?text=$msg")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("أو إرسال سريع عبر واتساب")
                        }

                        if (isGuest) {
                            OutlinedButton(onClick = onRequestSignIn, modifier = Modifier.fillMaxWidth()) {
                                Text("تسجيل الدخول برقم الهاتف لحفظ طلباتك في حسابك")
                            }
                        }
                    }
                }

                // Direct Phone & WhatsApp Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "التواصل المباشر عبر التليفون والواتساب",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "0111 513 4295",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("phone", COMPANY_PHONE))
                                        Toast.makeText(context, "تم نسخ الرقم $COMPANY_PHONE", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CopperGradientButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$COMPANY_PHONE"))
                                    runCatching { context.startActivity(intent) }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_call_button")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اتصال")
                            }

                            Button(
                                onClick = { openExternalUrl(context, "https://wa.me/201115134295") },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("contact_whatsapp_button")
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
private fun ContactStepperBox(
    label: String,
    count: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFFF8F8FA),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, NeutralBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onDecrement,
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.5f)),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Remove, contentDescription = "نقص $label", tint = CopperPrimary, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
                Surface(
                    onClick = onIncrement,
                    shape = CircleShape,
                    color = CopperPrimary,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "زيادة $label", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
