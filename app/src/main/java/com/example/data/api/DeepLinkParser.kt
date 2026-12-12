package com.example.data.api

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

enum class TrafficSource(val key: String, val labelAr: String, val summaryField: String) {
    WHATSAPP("whatsapp", "واتساب", "sourceWhatsapp"),
    FACEBOOK("facebook", "فيسبوك", "sourceFacebook"),
    INSTAGRAM("instagram", "إنستجرام", "sourceInstagram"),
    TIKTOK("tiktok", "تيك توك", "sourceTiktok"),
    GOOGLE("google", "جوجل", "sourceGoogle"),
    SHARE("share", "مشاركة عملاء", "sourceShare"),
    WEB("web", "الموقع / مباشر", "sourceWeb");

    companion object {
        fun fromRaw(raw: String?, fullQueryHint: String? = null): TrafficSource {
            val cleaned = raw?.trim()?.lowercase().orEmpty()
            val hint = fullQueryHint?.trim()?.lowercase().orEmpty()
            return when {
                cleaned in setOf("wa", "whatsapp", "whats_app") -> WHATSAPP
                cleaned in setOf("fb", "facebook", "meta", "fbads") || hint.contains("fbclid=") -> FACEBOOK
                cleaned in setOf("ig", "instagram", "insta") -> INSTAGRAM
                cleaned in setOf("tt", "tiktok", "tik_tok") || hint.contains("ttclid=") -> TIKTOK
                cleaned in setOf("google", "gads", "google_ads", "adwords", "search") || hint.contains("gclid=") -> GOOGLE
                cleaned in setOf("share", "app_share", "referral", "invite") -> SHARE
                else -> WEB
            }
        }
    }
}

data class DeepLinkPayload(
    val designId: String? = null,
    val colorCode: String? = null,
    val shareId: String? = null,
    val source: TrafficSource = TrafficSource.WEB,
    val campaign: String? = null,
    val isDeferredInstall: Boolean = false
) {
    val hasDirectContentTarget: Boolean
        get() = !designId.isNullOrBlank() || !colorCode.isNullOrBlank()
}

object DeepLinkParser {
    private val safeIdRegex = Regex("^[a-zA-Z0-9_\\-]{1,128}$")

    fun sanitizeId(raw: String?): String? {
        val clean = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return if (safeIdRegex.matches(clean)) clean else null
    }

    fun buildSmartDesignLink(
        designId: String,
        shareId: String,
        source: String = "share"
    ): String {
        val safeDesign = sanitizeId(designId) ?: "showcase"
        val safeShare = sanitizeId(shareId) ?: "shr_direct"
        val encodedSource = urlEncode(source.trim().ifBlank { "share" })
        return "${GrowthConfig.SMART_LANDING_BASE_URL}/d/$safeDesign?shareId=$safeShare&src=$encodedSource"
    }

    fun buildSmartColorLink(
        colorCode: String,
        shareId: String,
        source: String = "share"
    ): String {
        val safeCode = sanitizeId(colorCode) ?: "1519"
        val safeShare = sanitizeId(shareId) ?: "shr_color"
        val encodedSource = urlEncode(source.trim().ifBlank { "share" })
        return "${GrowthConfig.SMART_LANDING_BASE_URL}/color/$safeCode?shareId=$safeShare&src=$encodedSource"
    }

    fun buildCampaignLink(
        source: TrafficSource,
        designId: String? = null,
        campaign: String? = null
    ): String {
        val base = sanitizeId(designId)?.let {
            "${GrowthConfig.SMART_LANDING_BASE_URL}/d/$it"
        } ?: GrowthConfig.SMART_LANDING_BASE_URL
        val params = buildList {
            add("src=${urlEncode(source.key)}")
            campaign?.trim()?.takeIf { it.isNotEmpty() }?.let {
                add("utm_campaign=${urlEncode(it)}")
            }
        }.joinToString("&")
        return "$base?$params"
    }

    fun parseUri(uriString: String?): DeepLinkPayload? {
        val raw = uriString?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val uri = runCatching { URI(raw) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase().orEmpty()
        val host = uri.host?.lowercase().orEmpty()

        val validScheme = when (scheme) {
            "https", "http" -> host in GrowthConfig.SUPPORTED_HOSTS
            GrowthConfig.CUSTOM_SCHEME -> true
            else -> false
        }
        if (!validScheme) return null

        val params = parseQueryMap(uri.rawQuery)
        val pathSegments = uri.path
            ?.split('/')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()

        var designId = sanitizeId(params["design"] ?: params["designId"] ?: params["id"])
        var colorCode = sanitizeId(params["color"] ?: params["colorCode"])

        if (scheme == GrowthConfig.CUSTOM_SCHEME) {
            when (host) {
                "d", "design" -> {
                    if (designId == null && pathSegments.isNotEmpty()) {
                        designId = sanitizeId(pathSegments.first())
                    }
                }
                "color" -> {
                    if (colorCode == null && pathSegments.isNotEmpty()) {
                        colorCode = sanitizeId(pathSegments.first())
                    }
                }
            }
        } else {
            if (pathSegments.size >= 2) {
                when (pathSegments[0].lowercase()) {
                    "d", "design" -> if (designId == null) designId = sanitizeId(pathSegments[1])
                    "color" -> if (colorCode == null) colorCode = sanitizeId(pathSegments[1])
                }
            }
        }

        val shareId = sanitizeId(params["shareId"] ?: params["sh"] ?: params["refId"])
        val rawSource = params["src"]
            ?: params["utm_source"]
            ?: params["source"]
            ?: params["ref"]
        val source = TrafficSource.fromRaw(rawSource, uri.rawQuery)
        val campaign = params["utm_campaign"] ?: params["campaign"]

        if (designId == null && colorCode == null && shareId == null && rawSource == null && campaign == null) {
            return null
        }

        return DeepLinkPayload(
            designId = designId,
            colorCode = colorCode,
            shareId = shareId,
            source = source,
            campaign = campaign,
            isDeferredInstall = false
        )
    }

    fun parseInstallReferrer(referrerString: String?): DeepLinkPayload? {
        val raw = referrerString?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val decoded = runCatching {
            URLDecoder.decode(raw, StandardCharsets.UTF_8.name())
        }.getOrDefault(raw)

        val params = parseQueryMap(decoded)
        val designId = sanitizeId(
            params["designId"]
                ?: params["design"]
                ?: params["utm_content"]
        )
        val colorCode = sanitizeId(params["color"] ?: params["colorCode"])
        val shareId = sanitizeId(params["shareId"] ?: params["sh"])
        val rawSource = params["src"] ?: params["utm_source"] ?: params["source"]
        val source = TrafficSource.fromRaw(rawSource, decoded)
        val campaign = params["utm_campaign"] ?: params["campaign"]

        // Ignore Play Store default organic referrer ("utm_source=google-play&utm_medium=organic")
        val isGenericOrganic = rawSource.equals("google-play", ignoreCase = true) &&
            designId == null && colorCode == null && shareId == null
        if (isGenericOrganic) return null

        if (designId == null && colorCode == null && shareId == null && rawSource == null) {
            return null
        }

        return DeepLinkPayload(
            designId = designId,
            colorCode = colorCode,
            shareId = shareId,
            source = source,
            campaign = campaign,
            isDeferredInstall = true
        )
    }

    fun parseQueryMap(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        val result = linkedMapOf<String, String>()
        val cleanQuery = rawQuery.removePrefix("?")
        cleanQuery.split('&').forEach { pair ->
            if (pair.isBlank()) return@forEach
            val idx = pair.indexOf('=')
            val key = if (idx >= 0) pair.substring(0, idx) else pair
            val value = if (idx >= 0) pair.substring(idx + 1) else ""
            val decodedKey = runCatching {
                URLDecoder.decode(key, StandardCharsets.UTF_8.name())
            }.getOrDefault(key).trim()
            val decodedValue = runCatching {
                URLDecoder.decode(value, StandardCharsets.UTF_8.name())
            }.getOrDefault(value).trim()
            if (decodedKey.isNotEmpty() && decodedValue.isNotEmpty()) {
                result[decodedKey] = decodedValue
            }
        }
        return result
    }

    private fun urlEncode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())
}
