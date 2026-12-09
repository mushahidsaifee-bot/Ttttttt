package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class InquiryCardData(
    val masjidName: String,
    val organisationName: String,
    val fullName: String,
    val mobileNumber: String,
    val emailAddress: String,
    val subject: String,
    val message: String,
    val recipientLabel: String,
    val contactDisplay: String,
    val dateText: String = SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).format(Date()).uppercase(Locale.ENGLISH)
)

object InquiryCardGenerator {

    fun generateAndSaveInquiryCard(context: Context, data: InquiryCardData): Uri {
        val bitmap = renderInquiryCardBitmap(context, data)
        val dir = File(context.cacheDir, "shared_inquiries").apply { mkdirs() }
        val file = File(dir, "masjid_inquiry_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun renderInquiryCardBitmap(context: Context, data: InquiryCardData): Bitmap {
        val width = 1080
        val height = 1380
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val poppinsTypeface = ResourcesCompat.getFont(context, R.font.poppins) ?: Typeface.SANS_SERIF
        val arabicTypeface = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF

        // 1. Warm ivory canvas background
        canvas.drawColor(Color.parseColor("#F8F7F2"))

        // 2. Top Masjid Hero Header using the user's plain masjid photo (R.drawable.img_masjid_main)
        val headerHeight = 420f
        val masjidPhoto = BitmapFactory.decodeResource(context.resources, R.drawable.img_masjid_main)
        if (masjidPhoto != null) {
            val srcRatio = masjidPhoto.width.toFloat() / masjidPhoto.height.toFloat()
            val dstRatio = width.toFloat() / headerHeight
            val srcRect = if (srcRatio > dstRatio) {
                val cropW = (masjidPhoto.height * dstRatio).toInt()
                val left = (masjidPhoto.width - cropW) / 2
                Rect(left, 0, left + cropW, masjidPhoto.height)
            } else {
                val cropH = (masjidPhoto.width / dstRatio).toInt()
                val top = ((masjidPhoto.height - cropH) * 0.35f).toInt().coerceAtLeast(0)
                Rect(0, top, masjidPhoto.width, (top + cropH).coerceAtMost(masjidPhoto.height))
            }
            canvas.drawBitmap(masjidPhoto, srcRect, RectF(0f, 0f, width.toFloat(), headerHeight), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            masjidPhoto.recycle()
        } else {
            canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, Paint().apply { color = Color.parseColor("#073F32") })
        }

        // Deep forest-emerald gradient overlay for legibility
        val overlayPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, headerHeight,
                intArrayOf(
                    Color.argb(65, 7, 63, 50),
                    Color.argb(150, 7, 63, 50),
                    Color.argb(235, 7, 63, 50)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, overlayPaint)

        // Gold hairline below header
        canvas.drawRect(
            0f, headerHeight - 5f, width.toFloat(), headerHeight,
            Paint().apply { color = Color.parseColor("#C6A15B") }
        )

        // Emblem circle + arch + crescent on bottom-left of header
        val emblemCx = 104f
        val emblemCy = 324f
        val emblemRadius = 46f
        canvas.drawCircle(emblemCx, emblemCy, emblemRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(210, 7, 63, 50)
        })
        canvas.drawCircle(emblemCx, emblemCy, emblemRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            color = Color.parseColor("#E8D8B3")
        })
        // Arch inside emblem
        val archPath = Path().apply {
            moveTo(emblemCx - 20f, emblemCy + 24f)
            lineTo(emblemCx - 20f, emblemCy - 2f)
            cubicTo(emblemCx - 20f, emblemCy - 22f, emblemCx, emblemCy - 28f, emblemCx, emblemCy - 28f)
            cubicTo(emblemCx, emblemCy - 28f, emblemCx + 20f, emblemCy - 22f, emblemCx + 20f, emblemCy - 2f)
            lineTo(emblemCx + 20f, emblemCy + 24f)
            close()
        }
        canvas.drawPath(archPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#C6A15B")
        })
        // Crescent dot inside arch
        canvas.drawCircle(emblemCx, emblemCy + 3f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C6A15B")
        })
        canvas.drawCircle(emblemCx + 4f, emblemCy + 1f, 6.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 7, 63, 50)
        })

        // Masjid Title & Subtitle
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(arabicTypeface, Typeface.BOLD)
        }
        canvas.drawText(data.masjidName, 174f, 322f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8D8B3")
            textSize = 21f
            letterSpacing = 0.08f
            typeface = Typeface.create(poppinsTypeface, Typeface.BOLD)
        }
        canvas.drawText("${data.organisationName.uppercase(Locale.ENGLISH)} • OFFICIAL WHATSAPP INQUIRY CARD", 174f, 358f, subtitlePaint)

        // Arabic Salam on right
        val salamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0E4C8")
            textSize = 36f
            textAlign = Paint.Align.RIGHT
            typeface = arabicTypeface
        }
        canvas.drawText("اَلسَّلَامُ عَلَيْكُمْ", width - 56f, 344f, salamPaint)

        // 3. Elevated White Inquiry Card with Gold Border
        val cardRect = RectF(54f, 464f, width - 54f, 1236f)
        val cardRadius = 24f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 7, 63, 50)
        }
        canvas.drawRoundRect(
            RectF(cardRect.left, cardRect.top + 6f, cardRect.right, cardRect.bottom + 10f),
            cardRadius, cardRadius, shadowPaint
        )
        canvas.drawRoundRect(cardRect, cardRadius, cardRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        })
        canvas.drawRoundRect(cardRect, cardRadius, cardRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.parseColor("#C6A15B")
        })

        // Card Inner Header: DATE & TO
        val metaPaintLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#126B50")
            textSize = 22f
            typeface = Typeface.create(poppinsTypeface, Typeface.BOLD)
        }
        val metaPaintRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#073F32")
            textSize = 22f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(poppinsTypeface, Typeface.BOLD)
        }
        canvas.drawText("DATE: ${data.dateText}", 100f, 526f, metaPaintLeft)
        canvas.drawText("TO: ${data.recipientLabel}", width - 100f, 526f, metaPaintRight)

        canvas.drawLine(
            100f, 554f, width - 100f, 554f,
            Paint().apply { color = Color.parseColor("#E3DEC9"); strokeWidth = 2f }
        )

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#126B50")
            textSize = 20f
            letterSpacing = 0.06f
            typeface = Typeface.create(poppinsTypeface, Typeface.BOLD)
        }
        val valueBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#18231F")
            textSize = 31f
            typeface = Typeface.create(poppinsTypeface, Typeface.BOLD)
        }
        val valueRegularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#18231F")
            textSize = 29f
            typeface = poppinsTypeface
        }

        var cursorY = 606f
        canvas.drawText("FULL NAME", 100f, cursorY, labelPaint)
        canvas.drawText(data.fullName.ifBlank { "Community Member" }, 100f, cursorY + 40f, valueBoldPaint)

        cursorY += 98f
        canvas.drawText("MOBILE NUMBER", 100f, cursorY, labelPaint)
        canvas.drawText(data.mobileNumber.ifBlank { "Not provided" }, 100f, cursorY + 38f, valueRegularPaint)

        cursorY += 96f
        canvas.drawText("EMAIL ADDRESS", 100f, cursorY, labelPaint)
        canvas.drawText(data.emailAddress.ifBlank { "Not provided" }, 100f, cursorY + 38f, valueRegularPaint)

        cursorY += 96f
        canvas.drawText("SUBJECT", 100f, cursorY, labelPaint)
        canvas.drawText(data.subject.ifBlank { "General Masjid Inquiry" }, 100f, cursorY + 40f, valueBoldPaint)

        cursorY += 92f
        canvas.drawText("INQUIRY MESSAGE", 100f, cursorY, labelPaint)

        val msgBoxRect = RectF(100f, cursorY + 20f, width - 100f, 1188f)
        canvas.drawRoundRect(msgBoxRect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4F2EA")
        })
        canvas.drawRoundRect(msgBoxRect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#DCD6C0")
        })

        val msgTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#18231F")
            textSize = 27f
            typeface = poppinsTypeface
        }
        val messageText = data.message.ifBlank { "Assalamu Alaikum, please connect regarding this inquiry." }
        val textLayout = StaticLayout.Builder
            .obtain(messageText, 0, messageText.length, msgTextPaint, (msgBoxRect.width() - 56f).toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(6f, 1.1f)
            .setMaxLines(6)
            .build()

        canvas.save()
        canvas.translate(msgBoxRect.left + 28f, msgBoxRect.top + 26f)
        textLayout.draw(canvas)
        canvas.restore()

        // 4. Deep Green Footer Bar
        val footerTop = 1278f
        canvas.drawRect(0f, footerTop, width.toFloat(), height.toFloat(), Paint().apply {
            color = Color.parseColor("#073F32")
        })
        canvas.drawRect(0f, footerTop, width.toFloat(), footerTop + 3f, Paint().apply {
            color = Color.parseColor("#C6A15B")
        })

        val footerLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8D8B3")
            textSize = 28f
            typeface = Typeface.create(arabicTypeface, Typeface.NORMAL)
        }
        val footerRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(poppinsTypeface, Typeface.BOLD)
        }
        canvas.drawText(data.masjidName, 54f, 1340f, footerLeftPaint)
        canvas.drawText("Contact: ${data.contactDisplay}", width - 54f, 1340f, footerRightPaint)

        return bitmap
    }
}
