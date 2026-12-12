package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.api.MaterialCalculatorEngine
import com.example.data.model.CalculatorLead
import com.example.data.model.FinishingTier
import com.example.data.model.MaterialCalculationResult
import com.example.data.model.RoomKind
import com.example.data.model.RoomSpaceInput
import com.example.data.model.UiState
import com.example.data.model.WorkType
import com.example.ui.components.CopperGradientButton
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
import com.example.ui.viewmodel.LeadSubmitState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialCalculatorScreen(
    isGuest: Boolean,
    selectedFinishingTier: FinishingTier,
    selectedWorkType: WorkType,
    kitchensCount: Int,
    bathroomsCount: Int,
    spaces: List<RoomSpaceInput>,
    calculationResult: MaterialCalculationResult,
    leadSubmitState: LeadSubmitState,
    userLeadsState: UiState<List<CalculatorLead>>,
    defaultCustomerName: String?,
    defaultPhone: String? = null,
    onSelectFinishingTier: (FinishingTier) -> Unit,
    onSelectWorkType: (WorkType) -> Unit,
    onAdjustKitchensCount: (Int) -> Unit,
    onAdjustBathroomsCount: (Int) -> Unit,
    onAdjustRoomCount: (RoomKind, Int) -> Unit,
    onUpdateRoomField: (spaceId: String, length: String?, width: String?, height: String?, openings: String?) -> Unit,
    onSubmitLead: (name: String, phone: String, notes: String?) -> Unit,
    onDeleteLead: (String) -> Unit,
    onResetSubmitState: () -> Unit,
    onRequestInspection: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    var customerName by remember(defaultCustomerName) { mutableStateOf(defaultCustomerName.orEmpty()) }
    var phone by remember(defaultPhone) { mutableStateOf(defaultPhone.orEmpty()) }
    var softGateDismissed by remember { mutableStateOf(false) }
    var workTypeMenuExpanded by remember { mutableStateOf(false) }
    var tierMenuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val roomCount = spaces.count { it.kind == RoomKind.ROOM }
    val receptionCount = spaces.count { it.kind == RoomKind.RECEPTION }
    val hallwayCount = spaces.count { it.kind == RoomKind.HALLWAY }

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
                .widthIn(max = 820.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card with Work Type Dropdown, Finishing Tier Dropdown & Space Steppers
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "حاسبة المواد بنظام الغرف الديناميكي",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "حدد نوع الشغل ومستوى التشطيب وعدد الغرف والمطابخ والحمامات",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }

                    // 1. Work Type Dropdown ("نوع الشغل المطلوب")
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
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("calculator_work_type_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = workTypeMenuExpanded,
                            onDismissRequest = { workTypeMenuExpanded = false }
                        ) {
                            WorkType.entries.forEach { workType ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(workType.labelAr, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = workType.shortHint,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                    },
                                    onClick = {
                                        onSelectWorkType(workType)
                                        workTypeMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 2. Finishing Tier Dropdown (shown for paint calculations)
                    if (selectedWorkType != WorkType.CERAMIC_ONLY) {
                        ExposedDropdownMenuBox(
                            expanded = tierMenuExpanded,
                            onExpandedChange = { tierMenuExpanded = !tierMenuExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedFinishingTier.badgeTitle,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("مستوى التشطيب (الباقة) *") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = tierMenuExpanded)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("calculator_tier_dropdown")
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
                                                    color = InkSecondary
                                                )
                                            }
                                        },
                                        onClick = {
                                            onSelectFinishingTier(tier)
                                            tierMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Surface(
                            color = CreamWarm,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = selectedFinishingTier.summaryDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = NeutralBorder, modifier = Modifier.padding(vertical = 2.dp))

                    // Kitchens & Bathrooms Counters (always relevant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpaceStepperBox(
                            label = "عدد المطابخ",
                            count = kitchensCount,
                            onIncrement = { onAdjustKitchensCount(+1) },
                            onDecrement = { onAdjustKitchensCount(-1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calculator_kitchens_stepper")
                        )
                        SpaceStepperBox(
                            label = "عدد الحمامات",
                            count = bathroomsCount,
                            onIncrement = { onAdjustBathroomsCount(+1) },
                            onDecrement = { onAdjustBathroomsCount(-1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calculator_bathrooms_stepper")
                        )
                    }

                    if (selectedWorkType != WorkType.CERAMIC_ONLY) {
                        if (kitchensCount > 0 || bathroomsCount > 0) {
                            Surface(
                                color = Color(0xFFF3F7FA),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFD0E1EE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = Color(0xFF1F5D8C),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "تم استبعاد حوائط المطابخ (10 م²/مطبخ) والحمامات (4 م²/حمام) لأنها سيراميك، وتمت إضافة أسقفها فقط (${fmtSqm(calculationResult.serviceCeilingSqm)} م²) لحساب الدهانات.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF1F4562)
                                    )
                                }
                            }
                        }

                        // Step Counters for Rooms / Receptions / Hallways
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpaceStepperBox(
                                label = "عدد الغرف",
                                count = roomCount,
                                onIncrement = { onAdjustRoomCount(RoomKind.ROOM, +1) },
                                onDecrement = { onAdjustRoomCount(RoomKind.ROOM, -1) },
                                modifier = Modifier.weight(1f)
                            )
                            SpaceStepperBox(
                                label = "عدد الريسبشن",
                                count = receptionCount,
                                onIncrement = { onAdjustRoomCount(RoomKind.RECEPTION, +1) },
                                onDecrement = { onAdjustRoomCount(RoomKind.RECEPTION, -1) },
                                modifier = Modifier.weight(1f)
                            )
                            SpaceStepperBox(
                                label = "الطرق/الفراغات",
                                count = hallwayCount,
                                onIncrement = { onAdjustRoomCount(RoomKind.HALLWAY, +1) },
                                onDecrement = { onAdjustRoomCount(RoomKind.HALLWAY, -1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (selectedWorkType == WorkType.CERAMIC_ONLY) {
                // Ceramic Only Notice Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.4.dp, CopperPrimary.copy(alpha = 0.55f)),
                    colors = CardDefaults.cardColors(containerColor = CreamWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculator_ceramic_only_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(CopperPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = "مقايسة السيراميك تتم بالمعاينة الميدانية",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "أعمال السيراميك والبورسلين تتطلب رفع المقاسات الفعلية للأرضيات والحوائط على الطبيعة لتحديد كميات الأمتار والغراء والمونة والوزرات بدقة 100%.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CopperGradientButton(
                                onClick = onRequestInspection,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ceramic_request_inspection_button")
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("طلب معاينة سيراميك")
                            }
                            Button(
                                onClick = {
                                    val msg = Uri.encode(
                                        "السلام عليكم، أرغب في حجز معاينة ميدانية لمقايسة سيراميك (عدد المطابخ: $kitchensCount | عدد الحمامات: $bathroomsCount)."
                                    )
                                    openExternalUrl(context, "https://wa.me/201115134295?text=$msg")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("واتساب", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Per-Space Dimension Cards
                spaces.forEach { space ->
                    val summary = calculationResult.roomSummaries[space.id]
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, NeutralBorder),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = space.displayTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                if (summary != null) {
                                    Surface(
                                        color = CreamChip,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.25f))
                                    ) {
                                        Text(
                                            text = "السقف: ${fmtSqm(summary.ceilingSqm)} • الحوائط: ${fmtSqm(summary.netWallsSqm)} • الإجمالي: ${fmtSqm(summary.totalSqm)} م²",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CopperPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DimensionField(
                                    value = space.lengthMeters,
                                    label = "الطول (م)",
                                    onValueChange = { onUpdateRoomField(space.id, it, null, null, null) },
                                    modifier = Modifier.weight(1f)
                                )
                                DimensionField(
                                    value = space.widthMeters,
                                    label = "العرض (م)",
                                    onValueChange = { onUpdateRoomField(space.id, null, it, null, null) },
                                    modifier = Modifier.weight(1f)
                                )
                                DimensionField(
                                    value = space.heightMeters,
                                    label = "الارتفاع (م)",
                                    onValueChange = { onUpdateRoomField(space.id, null, null, it, null) },
                                    modifier = Modifier.weight(1f)
                                )
                                DimensionField(
                                    value = space.openingsSqm,
                                    label = "الفوارغ (م²)",
                                    onValueChange = { onUpdateRoomField(space.id, null, null, null, it) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 3 Summary Boxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AreaSummaryBox(
                        title = "إجمالي الأسقف",
                        valueText = "${fmtSqm(calculationResult.ceilingTotalSqm)} م²",
                        highlight = false,
                        modifier = Modifier.weight(1f)
                    )
                    AreaSummaryBox(
                        title = "صافي الحوائط",
                        valueText = "${fmtSqm(calculationResult.netWallsTotalSqm)} م²",
                        highlight = false,
                        modifier = Modifier.weight(1f)
                    )
                    AreaSummaryBox(
                        title = "إجمالي الدهان",
                        valueText = "${fmtSqm(calculationResult.totalPaintAreaSqm)} م²",
                        highlight = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Alert banner when Paints + Ceramic is selected
                if (calculationResult.requiresCeramicInspection) {
                    Surface(
                        color = Color(0xFFFFF5E8),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, CopperPrimary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_ceramic_inspection_alert")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "تنبيه: نظراً لاختيار (دهانات وسيراميك)، هناك معاينة سيراميك ميدانية مطلوبة لتحديد أمتار السيراميك والمونة بدقة بجانب مقايسة الدهانات أدناه.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                        }
                    }
                }

                // Materials Table
                if (calculationResult.items.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                Text(
                                    text = "جدول الخامات المطلوبة",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Surface(color = CreamChip, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "${calculationResult.finishTier.labelAr} • ${fmtSqm(calculationResult.totalPaintAreaSqm)} م²",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CopperPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF6F6F8))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الخامة",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1.2f)
                                )
                                Text(
                                    text = "الكمية المقدرة",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            val grouped = calculationResult.items.groupBy { it.stage }
                            grouped.forEach { (stage, stageItems) ->
                                Text(
                                    text = stage,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CopperPrimary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                stageItems.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1.1f)
                                        )
                                        Text(
                                            text = item.quantityText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = CopperPrimary,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    HorizontalDivider(color = NeutralBorder.copy(alpha = 0.7f))
                                }
                            }

                            // Action Buttons: WhatsApp, Inspection, Catalog
                            Button(
                                onClick = {
                                    val summary = MaterialCalculatorEngine.formatSummary(calculationResult)
                                    val msg = Uri.encode("السلام عليكم، هذه مقايسة المواد المحسوبة من تطبيق شركة الرضا:\n$summary")
                                    openExternalUrl(context, "https://wa.me/201115134295?text=$msg")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("calculator_whatsapp_share_button")
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("واتساب (01115134295)", fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CopperGradientButton(
                                    onClick = onRequestInspection,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("طلب معاينة")
                                }

                                OutlinedButton(
                                    onClick = { onNavigateRoute("jotun_colors") },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, InkPrimary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                ) {
                                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("كتالوج الألوان", color = InkPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Mandatory Engineering Disclaimer Info Box (Always visible below results)
            Surface(
                color = CreamChip.copy(alpha = 0.85f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calculator_engineering_disclaimer_box")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = CopperPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "ملاحظة هندسية: الكميات والتكاليف المذكورة تقديرية وتخضع للتأكيد النهائي بعد المعاينة الميدانية الفعلية بواسطة فريقنا.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary
                    )
                }
            }

            // Soft Gate Card for Phone Submission (works smoothly for both Guest & Signed-in users!)
            if (!softGateDismissed) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, CopperMid.copy(alpha = 0.45f)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF6F2))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "عايز تبعت الحسبة دي وتحجز معاينة مجانية؟ سيب رقمك هنا وهنتواصل معاك.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; onResetSubmitState() },
                            label = { Text("الاسم (اختياري)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("lead_name_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; onResetSubmitState() },
                            label = { Text("رقم الموبايل (01xxxxxxxxx) *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("lead_phone_input")
                        )

                        when (leadSubmitState) {
                            is LeadSubmitState.Error -> ErrorBanner(message = leadSubmitState.message)
                            is LeadSubmitState.Success -> {
                                Surface(
                                    color = EmeraldSoftBg,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                        Text(
                                            text = "تم حفظ الحسبة وطلب المعاينة في قاعدة البيانات بنجاح! سنتواصل معك على $phone قريباً.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = EmeraldSuccess
                                        )
                                    }
                                }
                            }
                            else -> Unit
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CopperGradientButton(
                                onClick = {
                                    val displayName = customerName.trim().ifBlank { "عميل حاسبة المواد" }
                                    val roomInfo = "نوع الشغل: ${selectedWorkType.labelAr} | مطابخ: $kitchensCount | حمامات: $bathroomsCount | غرف: $roomCount | ريسبشن: $receptionCount | طرق: $hallwayCount"
                                    onSubmitLead(displayName, phone, roomInfo)
                                },
                                enabled = leadSubmitState !is LeadSubmitState.Submitting,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lead_submit_button")
                            ) {
                                if (leadSubmitState is LeadSubmitState.Submitting) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                                } else {
                                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إرسال")
                                }
                            }

                            TextButton(onClick = { softGateDismissed = true }) {
                                Text("تخطي", color = InkSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (isGuest) {
                OutlinedButton(
                    onClick = { onNavigateRoute("account") },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("calculator_signin_saved_leads_button")
                ) {
                    Text(
                        text = "سجل الدخول برقم الهاتف لإدارة حساباتك المحفوظة",
                        color = CopperPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (userLeadsState is UiState.Success && userLeadsState.data.isNotEmpty()) {
                Text(
                    text = "حساباتك وطلباتك المحفوظة (${userLeadsState.data.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                userLeadsState.data.forEach { lead ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, NeutralBorder),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${lead.customerName} — ${lead.areaSqm.toInt()} م²", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                Text(
                                    text = "${lead.workType} (${lead.finishTier}) • مطابخ: ${lead.kitchensCount} • حمامات: ${lead.bathroomsCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CopperPrimary
                                )
                                Text("هاتف: ${lead.phone} • الحالة: ${lead.status}", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                            }
                            IconButton(onClick = { onDeleteLead(lead.id) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الطلب", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpaceStepperBox(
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onDecrement,
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.5f)),
                    modifier = Modifier.size(30.dp)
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
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "زيادة $label", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DimensionField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun AreaSummaryBox(
    title: String,
    valueText: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (highlight) CreamChip else Color.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (highlight) CopperMid.copy(alpha = 0.5f) else NeutralBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) CopperPrimary else InkPrimary
            )
        }
    }
}

private fun fmtSqm(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else String.format(Locale.US, "%.1f", value)
}
