package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.api.PhoneAuthManager
import com.example.data.model.CalculatorLead
import com.example.data.model.ClientReview
import com.example.data.model.FaqItem
import com.example.data.model.UiState
import com.example.ui.components.AuthScreen
import com.example.ui.components.CopperGradientButton
import com.example.ui.components.ElRedaTopBar
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.AmberStar
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.LeadSubmitState
import kotlinx.coroutines.launch

@Composable
fun AboutScreen(onBack: () -> Unit, onNavigateContact: () -> Unit) {
    Scaffold(
        topBar = { ElRedaTopBar(title = "من نحن", subtitle = "شركة الرضا للدهانات والديكور", onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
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
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "شغل محترف ومضمون منذ أكثر من 15 عاماً",
                            style = MaterialTheme.typography.titleLarge,
                            color = CopperPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "شركة الرضا للدهانات والديكور من رواد تشطيبات الدهانات المعمارية والديكورات العصرية الفاخرة في مصر. نلتزم بتقديم أعلى معايير الجودة في التأسيس والتشطيب حسب الباقة المختارة (اقتصادي، لوكس، سوبر لوكس) وبعقد رسمي يضمن حقوق العميل مع أحدث ألوان جوتن الأصلية.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("نطاق خدماتنا وتغطيتنا", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "• دهانات الحوائط والأسقف المعمارية.\n• تركيب بديل الخشب WPC وبديل الرخام UV.\n• تنفيذ مكتبات وتجليد شيبورد MDF.\n• التجمع الخامس - القاهرة الجديدة | الشيخ زايد وجميع أنحاء القاهرة الكبرى.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                CopperGradientButton(onClick = onNavigateContact, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("اطلب معاينة هندسية لموقعك")
                }
            }
        }
    }
}

@Composable
fun ReviewsScreen(
    isGuest: Boolean,
    reviewsState: UiState<List<ClientReview>>,
    reviewSubmitState: LeadSubmitState,
    defaultName: String?,
    onSubmitReview: (name: String, area: String, service: String, rating: Int, comment: String) -> Unit,
    onResetState: () -> Unit,
    onRequestSignIn: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember(defaultName) { mutableStateOf(defaultName.orEmpty()) }
    var area by remember { mutableStateOf("القاهرة الجديدة") }
    var service by remember { mutableStateOf("دهانات جوتن") }
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    Scaffold(
        topBar = { ElRedaTopBar(title = "آراء العملاء", subtitle = "تقييمات 5 نجوم على أعمالنا", onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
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
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (reviewsState is UiState.Success) {
                    reviewsState.data.forEach { review ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.25f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(review.clientName, style = MaterialTheme.typography.titleMedium)
                                        if (review.areaLocation.isNotBlank() || review.serviceType.isNotBlank()) {
                                            Text(
                                                text = listOf(review.areaLocation, review.serviceType).filter { it.isNotBlank() }.joinToString(" • "),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CopperPrimary
                                            )
                                        }
                                    }
                                    Row {
                                        repeat(review.rating.coerceIn(1, 5)) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberStar, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = CopperMid, modifier = Modifier.size(18.dp))
                                    Text(review.comment, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // Add Review Card (enabled for both Guest Mode and Signed-In users)
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("أضف تقييمك لتجربتك معنا", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("التقييم: ", style = MaterialTheme.typography.bodyMedium)
                            (1..5).forEach { star ->
                                IconButton(onClick = { rating = star }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "$star نجوم",
                                        tint = if (star <= rating) AmberStar else MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                        OutlinedTextField(value = name, onValueChange = { name = it; onResetState() }, label = { Text("الاسم *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("المنطقة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = service, onValueChange = { service = it }, label = { Text("الخدمة المنفذة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = comment, onValueChange = { comment = it; onResetState() }, label = { Text("رأيك في الخدمة *") }, maxLines = 3, modifier = Modifier.fillMaxWidth())

                        if (reviewSubmitState is LeadSubmitState.Error) ErrorBanner(reviewSubmitState.message)
                        if (reviewSubmitState is LeadSubmitState.Success) {
                            Surface(color = EmeraldSoftBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    Text("شكراً لك! تم حفظ ونشر تقييمك في قاعدة البيانات بنجاح.", color = EmeraldSuccess)
                                }
                            }
                        }
                        CopperGradientButton(
                            onClick = { onSubmitReview(name, area, service, rating, comment) },
                            enabled = reviewSubmitState !is LeadSubmitState.Submitting,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (reviewSubmitState is LeadSubmitState.Submitting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("نشر التقييم")
                            }
                        }
                        if (isGuest) {
                            OutlinedButton(onClick = onRequestSignIn, modifier = Modifier.fillMaxWidth()) {
                                Text("أو سجل الدخول برقم الهاتف لربط التقييم بحسابك")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FaqScreen(faqItems: List<FaqItem>, onBack: () -> Unit) {
    var expandedId by remember { mutableStateOf<String?>(faqItems.firstOrNull()?.id) }

    Scaffold(
        topBar = { ElRedaTopBar(title = "الأسئلة الشائعة", subtitle = "كل ما تحتاج معرفته قبل البدء", onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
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
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                faqItems.forEach { faq ->
                    val expanded = expandedId == faq.id
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CopperMid.copy(alpha = if (expanded) 0.55f else 0.24f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .clickable { expandedId = if (expanded) null else faq.id }
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(faq.category, style = MaterialTheme.typography.labelSmall, color = CopperPrimary)
                                    Text(faq.question, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = CopperPrimary
                                )
                            }
                            if (expanded) {
                                Text(faq.answer, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackScreen(
    isGuest: Boolean,
    feedbackSubmitState: LeadSubmitState,
    defaultName: String?,
    defaultPhone: String? = null,
    onSubmitFeedback: (name: String, phone: String, type: String, message: String) -> Unit,
    onResetState: () -> Unit,
    onRequestSignIn: () -> Unit,
    onBack: () -> Unit
) {
    var type by remember { mutableStateOf("suggestion") }
    var name by remember(defaultName) { mutableStateOf(defaultName.orEmpty()) }
    var phone by remember(defaultPhone) { mutableStateOf(defaultPhone.orEmpty()) }
    var message by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(
        topBar = { ElRedaTopBar(title = "الشكاوى والاقتراحات", subtitle = "رأيك يهمنا لتطوير خدماتنا", onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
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
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = type == "suggestion",
                                onClick = { type = "suggestion" },
                                label = { Text("اقتراح تطوير") }
                            )
                            FilterChip(
                                selected = type == "complaint",
                                onClick = { type = "complaint" },
                                label = { Text("تقديم شكوى") }
                            )
                        }

                        OutlinedTextField(value = name, onValueChange = { name = it; onResetState() }, label = { Text("الاسم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { phone = it; onResetState() }, label = { Text("رقم الهاتف") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = message, onValueChange = { message = it; onResetState() }, label = { Text("تفاصيل الرسالة") }, maxLines = 5, modifier = Modifier.fillMaxWidth())

                        if (feedbackSubmitState is LeadSubmitState.Error) ErrorBanner(feedbackSubmitState.message)
                        if (feedbackSubmitState is LeadSubmitState.Success) {
                            Surface(color = EmeraldSoftBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    Text("تم استلام رسالتك وسيتم متابعتها من الإدارة.", color = EmeraldSuccess)
                                }
                            }
                        }

                        CopperGradientButton(
                            onClick = { onSubmitFeedback(name, phone, type, message) },
                            enabled = feedbackSubmitState !is LeadSubmitState.Submitting,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (feedbackSubmitState is LeadSubmitState.Submitting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("إرسال للإدارة")
                            }
                        }

                        Button(
                            onClick = {
                                val label = if (type == "complaint") "شكوى" else "اقتراح"
                                val encoded = Uri.encode("$label من $name ($phone):\n$message")
                                openExternalUrl(context, "https://wa.me/201115134295?text=$encoded")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("أو إرسال مباشرة عبر واتساب")
                        }

                        if (isGuest) {
                            OutlinedButton(onClick = onRequestSignIn, modifier = Modifier.fillMaxWidth()) {
                                Text("تسجيل الدخول برقم الهاتف لحفظ المتابعة في حسابك")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = { ElRedaTopBar(title = "الشروط والأحكام", subtitle = "سياسة الضمان والتعاقد", onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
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
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CopperPrimary)
                        Text("ضمان شركة الرضا 100%", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "1. تلتزم شركة الرضا للدهانات والديكور باستخدام خامات أصلية ومعتمدة وتنفيذ أعمال التأسيس والدهان بعقد رسمي يضمن حقوق العميل وفق الباقة المختارة (اقتصادي / لوكس / سوبر لوكس).\n\n" +
                            "2. الكميات الظاهرة في حاسبة المواد والمستشار الذكي هي تقديرات هندسية قياسية على أساس مساحة 70 متر أرضية وقد تختلف بشكل طفيف حسب طبيعة المحارة أو الارتفاعات.\n\n" +
                            "3. المعاينة الهندسية داخل التجمع الخامس والقاهرة الجديدة والشيخ زايد مجانية لتحديد المقايسة النهائية بدقة.\n\n" +
                            "4. بيانات العملاء المسجلة لطلبات المعاينة سرية تماماً وتستخدم فقط للتواصل وتنفيذ الخدمة.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AccountScreen(
    isGuest: Boolean,
    userName: String?,
    userEmail: String?,
    userPhone: String? = null,
    userLeadsState: UiState<List<CalculatorLead>>,
    onAuthSuccess: (isNewUser: Boolean) -> Unit,
    onProfileUpdated: () -> Unit = {},
    onDeleteLead: (String) -> Unit = {},
    onNavigateOrderTracking: () -> Unit = {},
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var editableName by remember(userName) { mutableStateOf(userName.orEmpty()) }
    var isSavingName by remember { mutableStateOf(false) }
    var nameUpdateFeedback by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            ElRedaTopBar(
                title = "حسابي",
                subtitle = if (isGuest) "تسجيل الدخول برقم الهاتف" else "حسابك في شركة الرضا",
                onBackClick = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isGuest) {
                AuthScreen(
                    onAuthSuccess = onAuthSuccess,
                    onContinueAsGuest = onBack
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.28f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = CopperPrimary, modifier = Modifier.size(32.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = userName?.takeIf { it.isNotBlank() } ?: "عميل شركة الرضا",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!userPhone.isNullOrBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = userPhone,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = CopperPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    if (!userEmail.isNullOrBlank()) {
                                        Text(
                                            text = userEmail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (userName.isNullOrBlank()) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.24f)),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "أضف اسمك (اختياري)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    OutlinedTextField(
                                        value = editableName,
                                        onValueChange = { editableName = it; nameUpdateFeedback = null },
                                        label = { Text("الاسم الكامل") },
                                        placeholder = { Text("مثال: أحمد محمود") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("account_name_input")
                                    )
                                    if (nameUpdateFeedback != null) {
                                        Text(
                                            text = nameUpdateFeedback!!,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CopperPrimary
                                        )
                                    }
                                    CopperGradientButton(
                                        onClick = {
                                            isSavingName = true
                                            nameUpdateFeedback = null
                                            scope.launch {
                                                val res = PhoneAuthManager.updateDisplayName(editableName)
                                                isSavingName = false
                                                res.fold(
                                                    onSuccess = {
                                                        nameUpdateFeedback = "تم حفظ الاسم بنجاح."
                                                        onProfileUpdated()
                                                    },
                                                    onFailure = { err ->
                                                        nameUpdateFeedback = err.localizedMessage ?: "تعذر حفظ الاسم."
                                                    }
                                                )
                                            }
                                        },
                                        enabled = !isSavingName && editableName.trim().length >= 2,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (isSavingName) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                        } else {
                                            Text("حفظ الاسم")
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onNavigateOrderTracking,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = CopperPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تتبع حالة طلباتك", color = CopperPrimary, fontWeight = FontWeight.Bold)
                        }

                        if (userLeadsState is UiState.Success) {
                            Text("سجل طلبات المعاينة (${userLeadsState.data.size})", style = MaterialTheme.typography.titleMedium)
                            if (userLeadsState.data.isEmpty()) {
                                Text("لا توجد طلبات معاينة محفوظة بعد.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                userLeadsState.data.forEach { lead ->
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.22f)),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("${lead.customerName} — ${lead.areaSqm.toInt()} م²", style = MaterialTheme.typography.titleMedium)
                                                Text("الحالة: ${lead.status} • هاتف: ${lead.phone}", style = MaterialTheme.typography.bodyMedium, color = CopperPrimary)
                                            }
                                            IconButton(onClick = { onDeleteLead(lead.id) }, modifier = Modifier.size(48.dp)) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الطلب", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("account_sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تسجيل الخروج (العودة لوضع الزائر)")
                        }
                    }
                }
            }
        }
    }
}
