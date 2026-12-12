package com.example.data.api

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.R
import com.example.data.model.GalleryProject
import com.example.data.model.JotunColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class PreparedDesignShare(
    val shareId: String,
    val designId: String,
    val designTitle: String,
    val smartLink: String,
    val imageUri: Uri?,
    val captionText: String
)

object DesignShareManager {
    private const val TAG = "DesignShareManager"

    fun generateShareId(): String =
        "shr_${UUID.randomUUID().toString().replace("-", "").take(12)}"

    suspend fun prepareDesignShare(
        context: Context,
        project: GalleryProject,
        fallbackDrawableRes: Int
    ): PreparedDesignShare = withContext(Dispatchers.IO) {
        val shareId = generateShareId()
        val safeDesignId = DeepLinkParser.sanitizeId(project.id) ?: "design_showcase"
        val smartLink = DeepLinkParser.buildSmartDesignLink(
            designId = safeDesignId,
            shareId = shareId,
            source = TrafficSource.SHARE.key
        )

        val baseBitmap = loadDesignBitmap(
            context = context,
            imageUrl = project.imageUrl,
            fallbackDrawableRes = project.localDrawableRes ?: fallbackDrawableRes
        )

        val brandedFile = baseBitmap?.let { bmp ->
            val branded = renderBrandedThumbnail(
                source = bmp,
                title = project.title,
                subtitle = listOf(project.colorCode, project.category)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
            )
            saveShareBitmap(context, safeDesignId, branded)
        }

        val imageUri = brandedFile?.let { file ->
            runCatching {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            }.onFailure { err ->
                Log.w(TAG, "FileProvider URI failed: ${err.message}")
            }.getOrNull()
        }

        val specLine = listOf(
            project.materialName.takeIf { it.isNotBlank() }?.let { "الخامة: $it" },
            project.colorCode.takeIf { it.isNotBlank() }?.let { "الكود: $it" }
        ).filterNotNull().joinToString(" | ")

        val caption = buildString {
            appendLine("تصميم مميز من ديكورات الرضا 2026–2027:")
            appendLine(project.title)
            if (specLine.isNotBlank()) {
                appendLine(specLine)
            }
            appendLine("${GrowthConfig.COMPANY_NAME_AR} — تنفيذ احترافي بعقد رسمي")
            appendLine("شاهد التصميم وحمّل التطبيق مباشرة:")
            append(smartLink)
        }

        PreparedDesignShare(
            shareId = shareId,
            designId = safeDesignId,
            designTitle = project.title,
            smartLink = smartLink,
            imageUri = imageUri,
            captionText = caption
        )
    }

    suspend fun prepareColorShare(
        context: Context,
        color: JotunColor
    ): PreparedDesignShare = withContext(Dispatchers.IO) {
        val shareId = generateShareId()
        val safeCode = DeepLinkParser.sanitizeId(color.code) ?: "1519"
        val smartLink = DeepLinkParser.buildSmartColorLink(
            colorCode = safeCode,
            shareId = shareId,
            source = TrafficSource.SHARE.key
        )

        val baseBitmap = loadDesignBitmap(
            context = context,
            imageUrl = color.imageUrl,
            fallbackDrawableRes = color.localImageRes ?: R.drawable.img_company_hero_1796760807349
        )

        val brandedFile = baseBitmap?.let { bmp ->
            val branded = renderBrandedThumbnail(
                source = bmp,
                title = "جوتن ${color.nameAr} (${color.code})",
                subtitle = "${color.nameEn} • ${color.finishType}"
            )
            saveShareBitmap(context, "color_$safeCode", branded)
        }

        val imageUri = brandedFile?.let { file ->
            runCatching {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            }.getOrNull()
        }

        val caption = buildString {
            appendLine("لون جوتن ${color.nameAr} (${color.nameEn}) — كود: ${color.code}")
            appendLine("مختار من كتالوج ${GrowthConfig.COMPANY_NAME_AR}")
            appendLine("افتح اللون في التطبيق مباشرة:")
            append(smartLink)
        }

        PreparedDesignShare(
            shareId = shareId,
            designId = "jotun_$safeCode",
            designTitle = "لون جوتن ${color.nameAr} (${color.code})",
            smartLink = smartLink,
            imageUri = imageUri,
            captionText = caption
        )
    }

    fun launchSystemShareSheet(
        context: Context,
        prepared: PreparedDesignShare
    ): Boolean {
        val intent = if (prepared.imageUri != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, prepared.imageUri)
                putExtra(Intent.EXTRA_TEXT, prepared.captionText)
                putExtra(Intent.EXTRA_SUBJECT, prepared.designTitle)
                clipData = ClipData.newRawUri("shared_design", prepared.imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, prepared.captionText)
                putExtra(Intent.EXTRA_SUBJECT, prepared.designTitle)
            }
        }

        val chooser = Intent.createChooser(intent, "مشاركة التصميم").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (prepared.imageUri != null) {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        return runCatching {
            context.startActivity(chooser)
            true
        }.onFailure { err ->
            Log.w(TAG, "Share chooser failed: ${err.message}")
        }.getOrDefault(false)
    }

    private suspend fun loadDesignBitmap(
        context: Context,
        imageUrl: String,
        fallbackDrawableRes: Int
    ): Bitmap? {
        if (imageUrl.isNotBlank()) {
            val remoteBitmap = runCatching {
                val loader = ImageLoader(context)
                val req = ImageRequest.Builder(context)
                    .data(imageUrl.trim())
                    .allowHardware(false)
                    .size(960, 720)
                    .build()
                val res = loader.execute(req)
                if (res is SuccessResult) {
                    (res.drawable as? BitmapDrawable)?.bitmap
                } else {
                    null
                }
            }.getOrNull()
            if (remoteBitmap != null) return remoteBitmap
        }
        return runCatching {
            BitmapFactory.decodeResource(context.resources, fallbackDrawableRes)
        }.getOrNull()
    }

    private fun renderBrandedThumbnail(
        source: Bitmap,
        title: String,
        subtitle: String
    ): Bitmap {
        val targetWidth = 960
        val imgHeight = ((source.height.toFloat() / source.width.coerceAtLeast(1)) * targetWidth)
            .toInt()
            .coerceIn(520, 760)
        val bannerHeight = 148
        val out = Bitmap.createBitmap(targetWidth, imgHeight + bannerHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        // Draw crisp cover-fitted design photo
        val scale = maxOf(
            targetWidth.toFloat() / source.width.coerceAtLeast(1),
            imgHeight.toFloat() / source.height.coerceAtLeast(1)
        )
        val scaledW = source.width * scale
        val scaledH = source.height * scale
        val left = (targetWidth - scaledW) / 2f
        val top = (imgHeight - scaledH) / 2f
        val destRect = RectF(left, top, left + scaledW, top + scaledH)
        canvas.save()
        canvas.clipRect(0, 0, targetWidth, imgHeight)
        canvas.drawBitmap(source, null, destRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        canvas.restore()

        // Warm copper accent divider strip
        val stripPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                imgHeight.toFloat(),
                targetWidth.toFloat(),
                imgHeight.toFloat(),
                Color.parseColor("#8D4C21"),
                Color.parseColor("#C87A3E"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, imgHeight.toFloat(), targetWidth.toFloat(), (imgHeight + 6).toFloat(), stripPaint)

        // Clean pure-white footer card
        val footerPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(
            0f,
            (imgHeight + 6).toFloat(),
            targetWidth.toFloat(),
            (imgHeight + bannerHeight).toFloat(),
            footerPaint
        )

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8D4C21")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D1916")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#61564E")
            textSize = 22f
            textAlign = Paint.Align.RIGHT
        }

        val rightEdge = targetWidth - 32f
        canvas.drawText("${GrowthConfig.COMPANY_NAME_AR}  •  ديكورات 2026–2027", rightEdge, imgHeight + 46f, brandPaint)
        canvas.drawText(title.take(44), rightEdge, imgHeight + 88f, titlePaint)
        if (subtitle.isNotBlank()) {
            canvas.drawText(subtitle.take(56), rightEdge, imgHeight + 124f, subPaint)
        }

        // Top-right badge pill on photo
        val pillRect = RectF(targetWidth - 280f, 22f, targetWidth - 22f, 68f)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(228, 255, 255, 255)
        }
        canvas.drawRoundRect(pillRect, 24f, 24f, pillBg)
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8D4C21")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val textBounds = Rect()
        pillText.getTextBounds("الرضا للديكور", 0, 12, textBounds)
        canvas.drawText("الرضا للديكور", pillRect.centerX(), pillRect.centerY() + 8f, pillText)

        return out
    }

    private fun saveShareBitmap(context: Context, safeId: String, bitmap: Bitmap): File? {
        return runCatching {
            val dir = File(context.cacheDir, "shared_designs").apply {
                if (!exists()) mkdirs()
            }
            val outFile = File(dir, "$safeId.jpg")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                fos.flush()
            }
            outFile
        }.onFailure { err ->
            Log.w(TAG, "Saving share bitmap failed: ${err.message}")
        }.getOrNull()
    }
}
