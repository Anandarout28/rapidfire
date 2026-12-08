package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.SessionAnswer
import com.example.data.model.SessionRecord
import com.example.data.model.ShareCardTheme
import java.io.File
import java.io.FileOutputStream

object QuoteCardRenderer {

    fun renderAndShareQuoteCard(
        context: Context,
        answer: SessionAnswer,
        theme: ShareCardTheme
    ) {
        val bitmap = renderQuoteBitmap(context, answer, theme)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "rapidfire_take_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "\"${answer.answerText}\" — My RapidFire take on \"${answer.questionText}\" #RapidFire #NoWrongAnswers"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Your RapidFire Take"))
    }

    fun shareSessionSummaryText(context: Context, session: SessionRecord) {
        val sb = StringBuilder()
        sb.appendLine("RAPIDFIRE — ${session.mode.title} Episode Cut")
        sb.appendLine("Category: ${session.categorySummary} • Language: ${session.language.displayName}")
        sb.appendLine("Answered: ${session.answeredCount}/${session.totalQuestions} • Duration: ${formatDuration(session.durationSeconds)}")
        sb.appendLine()
        session.answers.filter { !it.isSkipped && it.answerText.isNotBlank() }.forEachIndexed { index, ans ->
            val favTag = if (ans.id == session.favouriteAnswerId) " [MIC DROP PICK]" else ""
            sb.appendLine("Q${index + 1}: ${ans.questionText}$favTag")
            sb.appendLine("My Take: \"${ans.answerText}\"")
            if (!ans.followUpQuestion.isNullOrBlank() && !ans.followUpAnswer.isNullOrBlank()) {
                sb.appendLine("Host Follow-up: ${ans.followUpQuestion}")
                sb.appendLine("Reply: \"${ans.followUpAnswer}\"")
            }
            sb.appendLine()
        }
        sb.appendLine("No Right Answers. Just Your Honest Opinions. — RapidFire")

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My RapidFire Podcast Episode")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        context.startActivity(Intent.createChooser(intent, "Share Episode Summary"))
    }

    fun formatDuration(seconds: Long): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return "%02d:%02d".format(mins, secs)
    }

    private fun renderQuoteBitmap(
        context: Context,
        answer: SessionAnswer,
        theme: ShareCardTheme
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val syneTypeface = runCatching { ResourcesCompat.getFont(context, R.font.syne) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
        val jakartaTypeface = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }.getOrNull()
            ?: Typeface.DEFAULT
        val monoTypeface = runCatching { ResourcesCompat.getFont(context, R.font.jetbrains_mono) }.getOrNull()
            ?: Typeface.MONOSPACE

        val topColor = theme.bgTopHex.toInt()
        val bottomColor = theme.bgBottomHex.toInt()
        val accentColor = theme.accentHex.toInt()

        // 1. Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                topColor, bottomColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Ambient studio glow
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.8f, height * 0.2f, 650f,
                (accentColor and 0x00FFFFFF) or 0x40000000,
                0x00000000,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(width * 0.8f, height * 0.2f, 650f, glowPaint)

        // 3. Outer studio frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = (accentColor and 0x00FFFFFF) or 0x55000000
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 44f, 44f, framePaint)

        // 4. Masthead: RAPIDFIRE + Badge
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(syneTypeface, Typeface.BOLD)
            textSize = 44f
            color = 0xFFF6F4FA.toInt()
            letterSpacing = 0.08f
        }
        canvas.drawText("RAPIDFIRE", 96f, 146f, brandPaint)

        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(monoTypeface, Typeface.BOLD)
            textSize = 24f
            color = accentColor
            letterSpacing = 0.1f
        }
        val badgeText = "● ${theme.badgeText}"
        val badgeWidth = badgePaint.measureText(badgeText)
        canvas.drawText(badgeText, width - 96f - badgeWidth, 142f, badgePaint)

        // 5. Soundwave bars graphic
        val barHeights = listOf(22f, 44f, 68f, 36f, 82f, 52f, 30f, 64f, 40f, 24f, 56f, 32f)
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (accentColor and 0x00FFFFFF) or 0xAA000000.toInt()
        }
        var barX = 96f
        barHeights.forEach { h ->
            val top = 210f - h / 2f
            canvas.drawRoundRect(RectF(barX, top, barX + 10f, top + h), 5f, 5f, barPaint)
            barX += 22f
        }

        // 6. Category Pill
        val catPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(monoTypeface, Typeface.BOLD)
            textSize = 26f
            color = 0xFFD4CEE8.toInt()
            letterSpacing = 0.06f
        }
        canvas.drawText(answer.categoryName.uppercase(), 96f, 310f, catPaint)

        // 7. Question Text
        val qPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
            textSize = 44f
            color = 0xFFB8B0CE.toInt()
        }
        val qLayout = StaticLayout.Builder
            .obtain(answer.questionText, 0, answer.questionText.length, qPaint, width - 192)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(6f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(96f, 355f)
        qLayout.draw(canvas)
        canvas.restore()

        val answerTopY = (355f + qLayout.height + 64f).coerceAtLeast(520f)

        // 8. Accent quote bar + User's Quote
        val answerDisplay = "“${answer.answerText}”"
        val aPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(syneTypeface, Typeface.BOLD)
            textSize = when {
                answer.answerText.length > 180 -> 40f
                answer.answerText.length > 90 -> 48f
                else -> 58f
            }
            color = 0xFFFFFFFF.toInt()
        }
        val aLayout = StaticLayout.Builder
            .obtain(answerDisplay, 0, answerDisplay.length, aPaint, width - 240)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(8f, 1.18f)
            .build()

        val barAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
        }
        canvas.drawRoundRect(
            RectF(96f, answerTopY, 110f, (answerTopY + aLayout.height).coerceAtMost(1120f)),
            7f, 7f, barAccentPaint
        )

        canvas.save()
        canvas.translate(142f, answerTopY)
        aLayout.draw(canvas)
        canvas.restore()

        // 9. Footer & Organic Share Prompt
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x33FFFFFF
            strokeWidth = 2f
        }
        canvas.drawLine(96f, 1185f, width - 96f, 1185f, dividerPaint)

        val mottoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(jakartaTypeface, Typeface.BOLD)
            textSize = 28f
            color = 0xFFEAE6F5.toInt()
        }
        canvas.drawText("No Right Answers. Just Your Honest Opinions.", 96f, 1240f, mottoPaint)

        val ctaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(monoTypeface, Typeface.NORMAL)
            textSize = 23f
            color = accentColor
        }
        canvas.drawText("WHAT'S YOUR TAKE?  •  RAPIDFIRE BY ANANDA", 96f, 1280f, ctaPaint)

        return bitmap
    }
}
