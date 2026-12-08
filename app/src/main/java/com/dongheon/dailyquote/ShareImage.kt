package com.dongheon.dailyquote

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File

/** 앱의 글 카드 모양(종이 배경 + 둥근 카드)으로 공유용 이미지를 만듭니다. */
object ShareImage {
    private const val W = 1080
    private const val H = 1350

    fun render(title: String, body: String, footer: String): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#F5F2EC"))
        // 위쪽 세이지→안개빛 블루 띠
        val band = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, W.toFloat(), 0f,
                Color.parseColor("#DCE8DF"), Color.parseColor("#DCE8F0"), android.graphics.Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(0f, 0f, W.toFloat(), 24f, band)

        val card = RectF(80f, 200f, W - 80f, H - 200f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBF9F5")
            setShadowLayer(24f, 0f, 8f, Color.parseColor("#1A000000"))
        }
        c.drawRoundRect(card, 64f, 64f, cardPaint)

        val ink = Color.parseColor("#232623")
        val accent = Color.parseColor("#5E7D66")

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent; textSize = 44f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }
        c.drawText(title, W / 2f, 130f, titlePaint)

        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent; textSize = 160f; typeface = Typeface.SERIF; textAlign = Paint.Align.CENTER
        }
        c.drawText("“", W / 2f, card.top + 190f, quotePaint)

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink; textSize = 60f; typeface = Typeface.SERIF
        }
        val width = (card.width() - 160f).toInt()
        val layout = StaticLayout.Builder.obtain(body, 0, body.length, bodyPaint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, 1.35f)
            .build()
        val textTop = card.centerY() - layout.height / 2f + 20f
        c.save()
        c.translate(card.left + 80f, textTop)
        layout.draw(c)
        c.restore()

        val footPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#575C57"); textSize = 40f; textAlign = Paint.Align.CENTER
        }
        c.drawText(footer, W / 2f, card.bottom - 90f, footPaint)

        val brand = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#575C57"); textSize = 36f; textAlign = Paint.Align.CENTER
        }
        c.drawText(com.dongheon.dailyquote.i18n.t("brand_line"), W / 2f, H - 100f, brand)
        return bmp
    }

    /** 갤러리(사진/오글)에 저장합니다. 성공하면 true. Android 10 이상에서만 저장합니다. */
    fun saveToGallery(context: Context, bmp: Bitmap): Boolean {
        if (Build.VERSION.SDK_INT < 29) return false
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "ogeul_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/오글")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)!!
            context.contentResolver.openOutputStream(uri)!!.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            true
        }.getOrDefault(false)
    }

    /** 이미지를 공유 시트로 보냅니다. */
    fun share(context: Context, bmp: Bitmap, text: String) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "ogeul.png")
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, com.dongheon.dailyquote.i18n.t("share_chooser")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
