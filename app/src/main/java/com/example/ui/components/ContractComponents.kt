package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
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
fun WrittenContractBannerCard(
    onViewContract: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, CopperMid.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = CreamWarm),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = EmeraldSoftBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "نعمل بعقد رسمي يضمن حقوقك",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldSuccess,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "عقد كتابي موثق يحدد الباقة والخامات الأصلية وموعد التسليم والضمان.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = onViewContract,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, CopperPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("view_contract_sample_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = CopperPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "شاهد نموذج العقد",
                    color = CopperPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun WrittenContractSampleDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.45f)),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(CreamChip),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "نموذج العقد الرسمي",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق",
                            tint = InkSecondary
                        )
                    }
                }

                Surface(
                    color = EmeraldSoftBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "عقد اتفاق وتنفيذ أعمال دهانات وديكور — شركة الرضا للدهانات والديكور",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldSuccess,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                HorizontalDivider(color = NeutralBorder)

                ContractClauseItem(
                    title = "1. نطاق العمل ومستوى التشطيب",
                    body = "يلتزم الطرف الأول (شركة الرضا للدهانات والديكور) بتنفيذ كافة بنود الدهانات والديكور المتفق عليها وفق الباقة المحددة في العقد (اقتصادي / لوكس / سوبر لوكس) وبالمساحات المرفوعة في المعاينة."
                )
                ContractClauseItem(
                    title = "2. التزام الخامات الأصلية",
                    body = "تُورّد جميع الدهانات ومواد التأسيس أصلية ومختومة ومطابقة لأكواد ألوان جوتن المختارة من العميل، ويحق للعميل مراجعة العبوات قبل التشغيل."
                )
                ContractClauseItem(
                    title = "3. الجدول الزمني وموعد التسليم",
                    body = "يحدد العقد تاريخ البدء وتاريخ التسليم النهائي على المفتاح باليوم، مع الالتزام بالنظافة الكاملة للموقع وحماية الأرضيات والألوميتال."
                )
                ContractClauseItem(
                    title = "4. القيمة المالية والدفعات",
                    body = "تُثبت التكلفة الإجمالية ومراحل السداد بوضوح تام عند التعاقد دون أي مصروفات إضافية غير متفق عليها كتابياً."
                )
                ContractClauseItem(
                    title = "5. ضمان الجودة بعد التسليم",
                    body = "تضمن الشركة جودة التأسيس وثبات الألوان وعدم التقشير أو التطبيل وفق شروط الباقة المتفق عليها ومواصفات التشغيل الهندسية."
                )

                CopperGradientButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("فهمت — إغلاق النموذج", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ContractClauseItem(title: String, body: String) {
    Surface(
        color = CreamWarm,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NeutralBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CopperPrimary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
    }
}
