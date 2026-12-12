package com.example.data.api

object GrowthConfig {
    const val DEEP_LINK_SCHEME = "https"
    const val CUSTOM_SCHEME = "elreda"
    const val DEEP_LINK_HOST = "elreda-paints.web.app"
    val SUPPORTED_HOSTS = setOf(
        "elreda-paints.web.app",
        "elreda-paints.firebaseapp.com",
        "elredapaints.com",
        "www.elredapaints.com"
    )
    const val SMART_LANDING_BASE_URL = "https://elreda-paints.web.app"
    const val PLAY_STORE_PACKAGE = "com.aistudio.elredapaints.xkqmvz"
    const val PLAY_STORE_URL =
        "https://play.google.com/store/apps/details?id=com.aistudio.elredapaints.xkqmvz"

    const val COMPANY_NAME_AR = "شركة الرضا للدهانات والديكور"
    const val COMPANY_TAGLINE_AR = "ديكورات الرضا 2026–2027 • شغل محترف ومضمون بعقد رسمي"
    const val COMPANY_PHONE = "01115134295"
    const val WHATSAPP_DIRECT_URL = "https://wa.me/201115134295"
}
