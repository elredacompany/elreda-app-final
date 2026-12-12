package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Pure White + Jet Black + Metallic Copper + Chrome Palette (Matched to Official Logo)
val PageCanvas = Color(0xFFFFFFFF)
val CardWhite = Color(0xFFFFFFFF)
val CreamSurface = Color(0xFFF8F8FA)       // Subtle platinum-white surface
val CreamWarm = Color(0xFFFCF9F6)          // Whisper-soft warm white for featured cards
val CreamChip = Color(0xFFFAF1EA)          // Delicate copper-tinted white pill
val CreamHighlight = Color(0xFFF7EAE0)

// Metallic Copper Brand Palette (Sampled from "Al Reda" metallic logo)
val CopperPrimary = Color(0xFFB85A1E)
val CopperMid = Color(0xFFC86D2D)
val CopperDark = Color(0xFF833A0D)
val CopperDeepText = Color(0xFF702E08)
val CopperHover = Color(0xFFA24D17)
val CopperLight = Color(0xFFE2965F)
val CopperLightSoft = Color(0xFFECA978)
val CopperContainerLight = Color(0xFFFAF0E8)
val OnCopperContainerLight = Color(0xFF702E08)

val BronzeSecondary = Color(0xFF1F1F23)    // Deep charcoal/chrome black secondary accent
val BronzeContainerLight = Color(0xFFF4F4F6)
val OnBronzeContainerLight = Color(0xFF0A0A0A)

val WarmGoldTertiary = Color(0xFFC86D2D)
val WarmGoldContainerLight = Color(0xFFFAF1EA)
val OnWarmGoldContainerLight = Color(0xFF702E08)

// Crisp Black Typography & Metallic Chrome Borders
val InkPrimary = Color(0xFF0A0A0A)         // Deep Jet Black for primary titles & text
val InkSecondary = Color(0xFF27272A)       // Crisp Charcoal Black for body/subtitles
val InkMuted = Color(0xFF52525B)           // Muted Neutral Gray for captions
val WarmSurfaceVariant = Color(0xFFF6F6F8) // Light Platinum Chrome tint
val NeutralBorder = Color(0xFFE4E4E7)      // Chrome Silver border
val CopperBorderSoft = Color(0x47C86D2D)   // Subtle metallic copper border

// Dark AI Advisor Header & Dark Mode Surfaces
val AiHeaderStart = Color(0xFF141416)
val AiHeaderCenter = Color(0xFF0A0A0A)

val EspressoBackground = Color(0xFF14110F)
val EspressoSurface = Color(0xFF1E1916)
val EspressoSurfaceVariant = Color(0xFF2B231E)
val CopperContainerDark = Color(0xFF5A3314)
val OnCopperContainerDark = Color(0xFFFFDCC0)
val BronzeContainerDark = Color(0xFF3D3026)
val OnBronzeContainerDark = Color(0xFFEBDCD0)
val AlabasterInkLight = Color(0xFFF5EFE8)
val WarmStoneMuted = Color(0xFFB8A99B)
val EspressoOutline = Color(0xFF473B32)

// Status & Social Brand Colors
val WhatsAppGreen = Color(0xFF25D366)
val EmeraldSuccess = Color(0xFF059669)
val EmeraldSoftBg = Color(0xFFECFDF5)
val EmeraldBorder = Color(0xFFA7F3D0)
val AmberStar = Color(0xFFF59E0B)
val AmberSoftBg = Color(0xFFFFFBEB)
val ErrorRedLight = Color(0xFFDC2626)
val ErrorSoftBg = Color(0xFFFEF2F2)
val ErrorRedDark = Color(0xFFFFB4AB)
val FacebookBlue = Color(0xFF1877F2)
val InstagramPink = Color(0xFFE1306C)

// Signature Metallic Copper Gradients
val CopperButtonGradient = Brush.linearGradient(
    colors = listOf(CopperLight, CopperPrimary, CopperDark)
)

val CopperTextGradientColors = listOf(CopperDark, CopperMid, CopperDeepText)

val DarkAiHeaderBrush = Brush.horizontalGradient(
    colors = listOf(AiHeaderStart, AiHeaderCenter, AiHeaderStart)
)
