package com.example.data.api

import android.content.Context
import android.util.Log
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class StoredAttribution(
    val source: TrafficSource,
    val referredDesignId: String?,
    val referredShareId: String?
)

object InstallReferrerAttributionManager {
    private const val TAG = "AttributionManager"
    private const val PREFS_NAME = "elreda_growth_prefs"
    private const val KEY_SOURCE = "attribution_source"
    private const val KEY_DESIGN_ID = "referred_design_id"
    private const val KEY_SHARE_ID = "referred_share_id"
    private const val KEY_INSTALL_REFERRER_CHECKED = "install_referrer_checked"
    private const val KEY_REG_ATTRIBUTED = "registration_attributed"

    fun captureIntentUri(context: Context, uriString: String?): DeepLinkPayload? {
        val payload = DeepLinkParser.parseUri(uriString) ?: return null
        saveAttribution(context, payload)
        return payload
    }

    fun saveAttribution(context: Context, payload: DeepLinkPayload) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_SOURCE, payload.source.key)
            if (!payload.designId.isNullOrBlank()) {
                putString(KEY_DESIGN_ID, payload.designId)
            }
            if (!payload.shareId.isNullOrBlank()) {
                putString(KEY_SHARE_ID, payload.shareId)
            }
        }.apply()
    }

    fun getStoredAttribution(context: Context): StoredAttribution {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sourceKey = prefs.getString(KEY_SOURCE, TrafficSource.WEB.key)
        return StoredAttribution(
            source = TrafficSource.fromRaw(sourceKey),
            referredDesignId = prefs.getString(KEY_DESIGN_ID, null),
            referredShareId = prefs.getString(KEY_SHARE_ID, null)
        )
    }

    fun hasRecordedRegistrationAttribution(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_REG_ATTRIBUTED, false)
    }

    fun markRegistrationAttributionRecorded(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_REG_ATTRIBUTED, true).apply()
    }

    suspend fun resolveDeferredInstallReferrerOnce(context: Context): DeepLinkPayload? {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_INSTALL_REFERRER_CHECKED, false)) {
            return null
        }

        val payload = withTimeoutOrNull(3500L) {
            fetchInstallReferrer(appContext)
        }

        // Mark checked so subsequent opens don't re-trigger first-install routing
        prefs.edit().putBoolean(KEY_INSTALL_REFERRER_CHECKED, true).apply()

        if (payload != null) {
            saveAttribution(appContext, payload)
        }
        return payload
    }

    private suspend fun fetchInstallReferrer(context: Context): DeepLinkPayload? =
        suspendCancellableCoroutine { continuation ->
            val client = runCatching {
                InstallReferrerClient.newBuilder(context).build()
            }.getOrNull()

            if (client == null) {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            continuation.invokeOnCancellation {
                runCatching { client.endConnection() }
            }

            try {
                client.startConnection(object : InstallReferrerStateListener {
                    override fun onInstallReferrerSetupFinished(responseCode: Int) {
                        val result = when (responseCode) {
                            InstallReferrerClient.InstallReferrerResponse.OK -> {
                                runCatching {
                                    val details = client.installReferrer
                                    val rawUrl = details?.installReferrer
                                    DeepLinkParser.parseInstallReferrer(rawUrl)
                                }.onFailure { err ->
                                    Log.w(TAG, "Failed reading install referrer details: ${err.message}")
                                }.getOrNull()
                            }
                            else -> null
                        }
                        runCatching { client.endConnection() }
                        if (continuation.isActive) {
                            continuation.resume(result)
                        }
                    }

                    override fun onInstallReferrerServiceDisconnected() {
                        if (continuation.isActive) {
                            continuation.resume(null)
                        }
                    }
                })
            } catch (e: Exception) {
                Log.w(TAG, "InstallReferrerClient connection skipped: ${e.message}")
                runCatching { client.endConnection() }
                if (continuation.isActive) {
                    continuation.resume(null)
                }
            }
        }
}
