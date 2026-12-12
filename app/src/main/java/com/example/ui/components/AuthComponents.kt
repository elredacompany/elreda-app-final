package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.api.CountryDialCode
import com.example.data.api.PhoneAuthManager
import com.example.data.api.PhoneFormatResult
import com.example.data.api.PhoneNumberFormatter
import com.example.data.api.PhoneOtpSendOutcome
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.CreamChip
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeutralBorder
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (isNewUser: Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("إعدادات تسجيل الدخول عبر Google غير مكتملة.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activity = context.findActivity()
                ?: throw IllegalStateException("تعذر فتح نافذة تسجيل الدخول")
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authRes = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess(authRes.additionalUserInfo?.isNewUser == true)
            } else {
                onAuthError("نوع بيانات اعتماد غير متوقع.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "تعذر تسجيل الدخول، حاول مرة أخرى.")
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: (isNewUser: Boolean) -> Unit,
    onContinueAsGuest: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedCountry by remember { mutableStateOf(PhoneNumberFormatter.DEFAULT_COUNTRY) }
    var countryMenuExpanded by remember { mutableStateOf(false) }
    var rawPhone by remember { mutableStateOf("") }

    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendingToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var formattedE164Phone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var resendSecondsRemaining by remember { mutableIntStateOf(0) }

    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val isOtpStep = verificationId != null
    val isBusy = isSendingOtp || isVerifyingOtp || isGoogleLoading

    LaunchedEffect(isOtpStep, resendSecondsRemaining) {
        if (isOtpStep && resendSecondsRemaining > 0) {
            delay(1000L)
            resendSecondsRemaining -= 1
        }
    }

    fun startSendOtp(isResend: Boolean = false) {
        errorMessage = null
        infoMessage = null
        val targetE164 = if (isResend && formattedE164Phone.isNotBlank()) {
            formattedE164Phone
        } else {
            when (val formatted = PhoneNumberFormatter.formatToE164(selectedCountry, rawPhone)) {
                is PhoneFormatResult.Invalid -> {
                    errorMessage = formatted.errorMessageAr
                    return
                }
                is PhoneFormatResult.Valid -> formatted.e164
            }
        }

        val activity = context.findActivity()
        if (activity == null) {
            errorMessage = "تعذر العثور على نافذة التطبيق النشطة لإرسال رمز التحقق."
            return
        }

        formattedE164Phone = targetE164
        isSendingOtp = true

        PhoneAuthManager.sendOtpCode(
            activity = activity,
            e164PhoneNumber = targetE164,
            resendingToken = if (isResend) resendingToken else null
        ) { outcome ->
            isSendingOtp = false
            when (outcome) {
                is PhoneOtpSendOutcome.CodeSent -> {
                    verificationId = outcome.verificationId
                    resendingToken = outcome.resendingToken
                    resendSecondsRemaining = 60
                    infoMessage = if (isResend) {
                        "تمت إعادة إرسال رمز التحقق عبر SMS."
                    } else {
                        "تم إرسال رمز التحقق عبر رسالة SMS."
                    }
                }
                is PhoneOtpSendOutcome.AutoVerified -> {
                    onAuthSuccess(outcome.isNewUser)
                }
                is PhoneOtpSendOutcome.Failed -> {
                    errorMessage = outcome.messageAr
                }
            }
        }
    }

    fun submitOtpVerification() {
        val currentVerificationId = verificationId ?: return
        val normalizedCode = PhoneNumberFormatter.normalizeOtpCode(otpCode)
        if (normalizedCode.length != 6) {
            errorMessage = "يرجى إدخال رمز التحقق المكون من 6 أرقام."
            return
        }
        errorMessage = null
        infoMessage = null
        isVerifyingOtp = true
        scope.launch {
            val result = PhoneAuthManager.verifyOtpCode(
                verificationId = currentVerificationId,
                smsCode = normalizedCode
            )
            isVerifyingOtp = false
            result.fold(
                onSuccess = { isNew -> onAuthSuccess(isNew) },
                onFailure = { err ->
                    errorMessage = err.localizedMessage ?: "رمز التحقق غير صحيح، حاول مرة أخرى."
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = Color.White,
                shape = CircleShape,
                border = BorderStroke(1.5.dp, CopperMid.copy(alpha = 0.45f)),
                modifier = Modifier.size(92.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.elreda_logo),
                    contentDescription = "شعار شركة الرضا للدهانات والديكور",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isOtpStep) "أدخل رمز التحقق (OTP)" else "تسجيل الدخول برقم الهاتف",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isOtpStep) {
                        "أرسلنا رسالة SMS تحتوي على 6 أرقام للتحقق التلقائي أو اليدوي"
                    } else {
                        "سريع وآمن — يتم إنشاء حسابك تلقائياً إذا كان رقمك جديداً، أو تسجيل الدخول فوراً إذا كان مسجلاً."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!isOtpStep) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CreamChip),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = CopperPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "رقم الموبايل",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "يدعم الأرقام المصرية (+20) والدولية",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary
                                )
                            }
                        }

                        // Phone Row in explicit LTR so +20 sits cleanly to the left of digits
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = CreamWarm,
                                        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .height(56.dp)
                                            .clickable(enabled = !isBusy) { countryMenuExpanded = true }
                                            .testTag("phone_auth_country_picker")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = selectedCountry.flagEmoji,
                                                fontSize = 18.sp
                                            )
                                            Text(
                                                text = selectedCountry.dialCode,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDropDown,
                                                contentDescription = "اختر مفتاح الدولة",
                                                tint = CopperPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = countryMenuExpanded,
                                        onDismissRequest = { countryMenuExpanded = false }
                                    ) {
                                        PhoneNumberFormatter.SUPPORTED_COUNTRIES.forEach { country ->
                                            DropdownMenuItem(
                                                text = {
                                                    CountryRowItem(country = country)
                                                },
                                                onClick = {
                                                    selectedCountry = country
                                                    countryMenuExpanded = false
                                                    errorMessage = null
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = rawPhone,
                                    onValueChange = { next ->
                                        rawPhone = next.filter { ch ->
                                            ch.isDigit() || ch in '٠'..'٩' || ch in '۰'..'۹' || ch == ' ' || ch == '-' || ch == '+'
                                        }.take(18)
                                        errorMessage = null
                                    },
                                    placeholder = { Text(selectedCountry.exampleHint) },
                                    singleLine = true,
                                    enabled = !isBusy,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { if (!isBusy) startSendOtp(isResend = false) }
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("phone_auth_number_input")
                                )
                            }
                        }

                        Text(
                            text = "مثال لمصر: 01012345678 أو 1012345678",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )

                        if (errorMessage != null) {
                            ErrorBanner(message = errorMessage!!)
                        }

                        CopperGradientButton(
                            onClick = { startSendOtp(isResend = false) },
                            enabled = !isBusy && rawPhone.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_auth_send_otp_button")
                        ) {
                            if (isSendingOtp) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جاري إرسال الرمز...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("إرسال رمز التحقق SMS", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Step 2: OTP Input
                        Surface(
                            color = CreamWarm,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "الرقم المستلم للرمز:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkSecondary
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = formattedE164Phone,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        verificationId = null
                                        otpCode = ""
                                        errorMessage = null
                                        infoMessage = null
                                        resendSecondsRemaining = 0
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("phone_auth_change_number_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = CopperPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تغيير الرقم", color = CopperPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (infoMessage != null) {
                            Surface(
                                color = EmeraldSoftBg,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = infoMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { next ->
                                    otpCode = PhoneNumberFormatter.normalizeOtpCode(next)
                                    errorMessage = null
                                },
                                label = { Text("رمز التحقق (6 أرقام)") },
                                placeholder = { Text("------") },
                                singleLine = true,
                                enabled = !isBusy,
                                textStyle = MaterialTheme.typography.headlineSmall.copy(
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 6.sp
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { if (!isBusy) submitOtpVerification() }
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phone_auth_otp_input")
                            )
                        }

                        if (errorMessage != null) {
                            ErrorBanner(message = errorMessage!!)
                        }

                        CopperGradientButton(
                            onClick = { submitOtpVerification() },
                            enabled = !isBusy && otpCode.length == 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_auth_verify_otp_button")
                        ) {
                            if (isVerifyingOtp) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جاري التحقق...", fontWeight = FontWeight.Bold)
                            } else {
                                Text("تأكيد الرمز وتسجيل الدخول", fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { startSendOtp(isResend = true) },
                                enabled = !isBusy && resendSecondsRemaining == 0,
                                modifier = Modifier.testTag("phone_auth_resend_otp_button")
                            ) {
                                Text(
                                    text = if (resendSecondsRemaining > 0) {
                                        "إعادة إرسال الرمز بعد $resendSecondsRemaining ث"
                                    } else {
                                        "إعادة إرسال رمز التحقق"
                                    },
                                    color = if (resendSecondsRemaining > 0) InkSecondary else CopperPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Optional secondary Google Sign-In (never launched automatically)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = NeutralBorder)
                Text(
                    text = "أو",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = NeutralBorder)
            }

            OutlinedButton(
                onClick = {
                    errorMessage = null
                    infoMessage = null
                    isGoogleLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = { isNew ->
                            isGoogleLoading = false
                            onAuthSuccess(isNew)
                        },
                        onAuthError = { msg ->
                            isGoogleLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isGoogleLoading = false
                            errorMessage = "تم إلغاء تسجيل الدخول عبر Google."
                        }
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NeutralBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = InkPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isGoogleLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = CopperPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = CopperPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "المتابعة بحساب Google",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (onContinueAsGuest != null) {
                TextButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier.testTag("continue_as_guest_button")
                ) {
                    Text(
                        text = "متابعة التصفح كزائر بدون تسجيل",
                        color = CopperPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = CopperPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "اتصال مشفر ومحمي عبر Firebase Authentication",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
private fun CountryRowItem(country: CountryDialCode) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = country.flagEmoji, fontSize = 16.sp)
        Text(
            text = country.nameAr,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = InkPrimary
        )
        Text(
            text = country.dialCode,
            style = MaterialTheme.typography.labelMedium,
            color = CopperPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}
