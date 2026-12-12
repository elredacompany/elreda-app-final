package com.example.data.api

import android.app.Activity
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

sealed interface PhoneOtpSendOutcome {
    data class CodeSent(
        val verificationId: String,
        val resendingToken: PhoneAuthProvider.ForceResendingToken
    ) : PhoneOtpSendOutcome

    data class AutoVerified(
        val isNewUser: Boolean
    ) : PhoneOtpSendOutcome

    data class Failed(
        val messageAr: String
    ) : PhoneOtpSendOutcome
}

object PhoneAuthManager {
    private const val TAG = "PhoneAuthManager"

    fun sendOtpCode(
        activity: Activity,
        e164PhoneNumber: String,
        resendingToken: PhoneAuthProvider.ForceResendingToken? = null,
        onOutcome: (PhoneOtpSendOutcome) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d(TAG, "Phone verification auto-completed for $e164PhoneNumber")
                Firebase.auth.signInWithCredential(credential)
                    .addOnSuccessListener { result ->
                        val isNew = result.additionalUserInfo?.isNewUser == true
                        onOutcome(PhoneOtpSendOutcome.AutoVerified(isNewUser = isNew))
                    }
                    .addOnFailureListener { error ->
                        Log.e(TAG, "Auto sign-in with phone credential failed", error)
                        onOutcome(PhoneOtpSendOutcome.Failed(mapPhoneAuthErrorToArabic(error)))
                    }
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                Log.e(TAG, "Phone verification failed: ${exception.message}", exception)
                onOutcome(PhoneOtpSendOutcome.Failed(mapPhoneAuthErrorToArabic(exception)))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d(TAG, "SMS OTP sent successfully. verificationId length=${verificationId.length}")
                onOutcome(
                    PhoneOtpSendOutcome.CodeSent(
                        verificationId = verificationId,
                        resendingToken = token
                    )
                )
            }
        }

        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(e164PhoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        if (resendingToken != null) {
            builder.setForceResendingToken(resendingToken)
        }

        try {
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        } catch (e: Exception) {
            Log.e(TAG, "verifyPhoneNumber threw synchronously", e)
            onOutcome(PhoneOtpSendOutcome.Failed(mapPhoneAuthErrorToArabic(e)))
        }
    }

    suspend fun verifyOtpCode(
        verificationId: String,
        smsCode: String
    ): Result<Boolean> {
        val cleanCode = PhoneNumberFormatter.normalizeOtpCode(smsCode)
        if (cleanCode.length != 6) {
            return Result.failure(IllegalArgumentException("يرجى إدخال رمز التحقق المكون من 6 أرقام."))
        }
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanCode)
            val result = Firebase.auth.signInWithCredential(credential).await()
            val isNewUser = result.additionalUserInfo?.isNewUser == true
            Result.success(isNewUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Manual OTP verification failed", e)
            Result.failure(IllegalStateException(mapPhoneAuthErrorToArabic(e), e))
        }
    }

    suspend fun updateDisplayName(newName: String): Result<Unit> {
        val clean = newName.trim()
        if (clean.length < 2) {
            return Result.failure(IllegalArgumentException("يرجى إدخال اسم من حرفين على الأقل."))
        }
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("لا يوجد مستخدم مسجل حالياً."))
        return try {
            val req = userProfileChangeRequest { displayName = clean }
            user.updateProfile(req).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("تعذر حفظ الاسم حالياً، حاول مرة أخرى.", e))
        }
    }

    fun mapPhoneAuthErrorToArabic(error: Throwable): String {
        val rawMsg = error.message.orEmpty()
        return when {
            error is FirebaseNetworkException ->
                "تعذر الاتصال بالإنترنت. يرجى التأكد من الشبكة والمحاولة مرة أخرى."
            error is FirebaseTooManyRequestsException || rawMsg.contains("TOO_MANY_ATTEMPTS", ignoreCase = true) ->
                "تم حظر الطلبات مؤقتاً بسبب كثرة المحاولات أو تجاوز حصة الرسائل. انتظر قليلاً ثم حاول مجدداً."
            error is FirebaseAuthMissingActivityForRecaptchaException ->
                "تعذر إتمام التحقق الأمني للهاتف على هذه الشاشة. أعد فتح صفحة الدخول وحاول مجدداً."
            rawMsg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ->
                "خدمة تسجيل الدخول برقم الهاتف غير مفعّلة في إعدادات Firebase Authentication لمشروع elreda-paints."
            rawMsg.contains("BILLING_NOT_ENABLED", ignoreCase = true) ->
                "إرسال رسائل SMS الحقيقية يتطلب تفعيل خطة Blaze أو التحقق من إعدادات حصة SMS في Firebase Console (أو استخدام أرقام الاختبار)."
            rawMsg.contains("APP_NOT_AUTHORIZED", ignoreCase = true) ||
                rawMsg.contains("INVALID_APP_CREDENTIAL", ignoreCase = true) ||
                rawMsg.contains("MISSING_CLIENT_IDENTIFIER", ignoreCase = true) ->
                "تعذر التحقق من هوية التطبيق (SHA-1 / SHA-256 أو Play Integrity). تأكد من مطابقة بصمة التوقيع في Firebase Console."
            rawMsg.contains("SESSION_EXPIRED", ignoreCase = true) ||
                (error is FirebaseAuthInvalidCredentialsException && error.errorCode == "ERROR_SESSION_EXPIRED") ->
                "انتهت صلاحية رمز التحقق. يرجى الضغط على «إعادة إرسال الرمز»."
            error is FirebaseAuthInvalidCredentialsException && error.errorCode == "ERROR_INVALID_VERIFICATION_CODE" ->
                "رمز التحقق غير صحيح. يرجى مراجعة الأرقام الـ 6 المرسلة في رسالة SMS."
            error is FirebaseAuthInvalidCredentialsException ->
                "بيانات الهاتف أو رمز التحقق غير صالحة. يرجى التحقق من الرقم مع مفتاح الدولة."
            else ->
                "تعذر إتمام التحقق برقم الهاتف حالياً. تأكد من صحة الرقم واتصال الإنترنت وحاول مجدداً."
        }
    }
}
