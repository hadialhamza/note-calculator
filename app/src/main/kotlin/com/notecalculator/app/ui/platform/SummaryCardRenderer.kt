package com.notecalculator.app.ui.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withTranslation
import com.notecalculator.app.R
import com.notecalculator.app.domain.format.SummaryCardData
import com.notecalculator.app.domain.format.SummaryVarianceKind
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.ui.theme.NoteColors
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Renders [SummaryCardData] to a crisp branded Emerald & Charcoal PNG stored in
 * `cacheDir/shared_cards/` and exposed through [FileProvider].
 */
class SummaryCardRenderer(context: Context, private val ioDispatcher: CoroutineDispatcher) {
    private val appContext = context.applicationContext
    private val typefaceCache = ConcurrentHashMap<Int, Typeface>()

    suspend fun renderToUri(cardData: SummaryCardData, language: Language): Uri = withContext(ioDispatcher) {
        val uiRegular = loadTypeface(
            if (language == Language.BN) R.font.hind_siliguri_regular else R.font.plus_jakarta_sans_regular
        )
        val uiBold = loadTypeface(
            if (language == Language.BN) R.font.hind_siliguri_bold else R.font.plus_jakarta_sans_bold
        )
        val paints = CardPaints(
            uiRegular = uiRegular,
            uiBold = uiBold,
            monoBold = loadTypeface(R.font.jetbrains_mono_bold),
            monoSemiBold = loadTypeface(R.font.jetbrains_mono_semibold)
        )
        val wordsLayout = buildStaticLayout(cardData.amountInWords, paints.heroWords, CONTENT_WIDTH - HERO_PAD_2X)
        val totalHeight = computeCardHeight(cardData, wordsLayout.height)
        val bitmap = createBitmap(CARD_WIDTH, totalHeight, Bitmap.Config.ARGB_8888)
        try {
            drawCard(Canvas(bitmap), cardData, wordsLayout, paints, totalHeight)
            val outputFile = writeCardPng(bitmap)
            FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", outputFile)
        } finally {
            bitmap.recycle()
        }
    }

    private fun drawCard(
        canvas: Canvas,
        cardData: SummaryCardData,
        wordsLayout: StaticLayout,
        paints: CardPaints,
        height: Int
    ) {
        canvas.drawColor(COLOR_BG)
        val cardRect = RectF(OUTER_PAD, OUTER_PAD, CARD_WIDTH - OUTER_PAD, height - OUTER_PAD)
        canvas.drawRoundRect(cardRect, CARD_RADIUS, CARD_RADIUS, paints.cardFill)
        canvas.drawRoundRect(cardRect, CARD_RADIUS, CARD_RADIUS, paints.cardBorder)

        var cursorY = drawHeader(canvas, cardData, paints, OUTER_PAD + INNER_PAD)
        cursorY = drawHero(canvas, cardData, wordsLayout, paints, cursorY)
        cursorY = drawRows(canvas, cardData, paints, cursorY)
        cardData.varianceLabel?.let { label ->
            cursorY = drawVarianceBadge(canvas, label, cardData.varianceKind, paints, cursorY)
        }
        drawFooter(canvas, cardData.footerLabel, paints, cursorY)
    }

    private fun drawHeader(canvas: Canvas, data: SummaryCardData, paints: CardPaints, startY: Float): Float {
        var y = startY
        canvas.drawText(
            ellipsize(data.appTitle, paints.title, CONTENT_WIDTH.toFloat()),
            CARD_LEFT,
            y + HEADER_TITLE_OFFSET,
            paints.title
        )
        y += HEADER_TITLE_HEIGHT
        data.sessionTitle?.let { sessionTitle ->
            val safeTitle = ellipsize(sessionTitle, paints.sessionTitle, CONTENT_WIDTH.toFloat())
            canvas.drawText(safeTitle, CARD_LEFT, y + SUBTITLE_OFFSET, paints.sessionTitle)
            y += SUBTITLE_HEIGHT
        }
        canvas.drawText(data.timestampLabel, CARD_LEFT, y + TIMESTAMP_OFFSET, paints.muted)
        return y + TIMESTAMP_HEIGHT + SECTION_GAP
    }

    private fun drawHero(
        canvas: Canvas,
        data: SummaryCardData,
        wordsLayout: StaticLayout,
        paints: CardPaints,
        startY: Float
    ): Float {
        val heroHeight = HERO_FIXED_HEIGHT + wordsLayout.height
        val heroRect = RectF(CARD_LEFT, startY, CARD_RIGHT, startY + heroHeight)
        paints.heroFill.shader = LinearGradient(
            heroRect.left,
            heroRect.top,
            heroRect.right,
            heroRect.bottom,
            COLOR_HERO_START,
            COLOR_HERO_END,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(heroRect, HERO_RADIUS, HERO_RADIUS, paints.heroFill)
        val innerX = heroRect.left + HERO_PAD
        val maxHeroTextWidth = (CONTENT_WIDTH - HERO_PAD_2X).toFloat()
        canvas.drawText(data.totalLabel, innerX, startY + HERO_LABEL_Y, paints.heroMuted)
        val fittedTotalSize = fitTextSize(data.grandTotalLabel, paints.heroTotal, maxHeroTextWidth, HERO_MIN_TOTAL_SIZE)
        paints.heroTotal.textSize = fittedTotalSize
        canvas.drawText(data.grandTotalLabel, innerX, startY + HERO_TOTAL_Y, paints.heroTotal)
        canvas.withTranslation(x = innerX, y = startY + HERO_WORDS_Y) {
            wordsLayout.draw(this)
        }
        canvas.drawText(data.totalNotesLabel, innerX, startY + heroHeight - HERO_NOTES_BOTTOM_OFFSET, paints.heroMuted)
        return startY + heroHeight + SECTION_GAP
    }

    private fun drawRows(canvas: Canvas, data: SummaryCardData, paints: CardPaints, startY: Float): Float {
        var y = startY
        if (data.rows.isEmpty()) {
            canvas.drawText(data.emptyMessage.orEmpty(), CARD_LEFT, y + ROW_HEIGHT / 2f, paints.muted)
            return y + ROW_HEIGHT + SECTION_GAP
        }
        for ((index, row) in data.rows.withIndex()) {
            val pillRect = RectF(
                CARD_LEFT,
                y + PILL_TOP_OFFSET,
                CARD_LEFT + PILL_WIDTH,
                y + ROW_HEIGHT - PILL_TOP_OFFSET
            )
            paints.pillFill.color = NoteColors.parseHexColorArgb(row.colorHex).toInt()
            canvas.drawRoundRect(pillRect, PILL_RADIUS, PILL_RADIUS, paints.pillFill)
            canvas.drawText(
                row.denominationLabel,
                pillRect.centerX(),
                centeredBaseline(pillRect.centerY(), paints.pillText),
                paints.pillText
            )

            val subtotalText = row.subtotalLabel
            val subtotalWidth = paints.rowSubtotal.measureText(subtotalText)
            val exprLeft = CARD_LEFT + PILL_WIDTH + EXPR_GAP
            val availableExprWidth = (CARD_RIGHT - exprLeft - subtotalWidth - EXPR_GAP).coerceAtLeast(0f)
            val safeExpr = ellipsize(row.countExpression, paints.rowExpr, availableExprWidth)
            val rowBaseline = centeredBaseline(y + ROW_HEIGHT / 2f, paints.rowSubtotal)
            canvas.drawText(safeExpr, exprLeft, rowBaseline, paints.rowExpr)
            canvas.drawText(subtotalText, CARD_RIGHT, rowBaseline, paints.rowSubtotal)
            y += ROW_HEIGHT
            if (index < data.rows.lastIndex) {
                canvas.drawLine(CARD_LEFT, y, CARD_RIGHT, y, paints.divider)
            }
        }
        return y + SECTION_GAP
    }

    private fun drawVarianceBadge(
        canvas: Canvas,
        label: String,
        kind: SummaryVarianceKind?,
        paints: CardPaints,
        startY: Float
    ): Float {
        val (bgColor, fgColor) = when (kind) {
            SummaryVarianceKind.SURPLUS -> COLOR_SURPLUS_BG to COLOR_SURPLUS_FG
            SummaryVarianceKind.SHORTAGE -> COLOR_SHORTAGE_BG to COLOR_SHORTAGE_FG
            else -> COLOR_MATCH_BG to COLOR_MATCH_FG
        }
        paints.pillFill.color = bgColor
        paints.badgeText.color = fgColor
        val rect = RectF(CARD_LEFT, startY, CARD_RIGHT, startY + BADGE_HEIGHT)
        canvas.drawRoundRect(rect, PILL_RADIUS, PILL_RADIUS, paints.pillFill)
        val safeLabel = ellipsize(label, paints.badgeText, CONTENT_WIDTH - EXPR_GAP * 2f)
        canvas.drawText(safeLabel, rect.centerX(), centeredBaseline(rect.centerY(), paints.badgeText), paints.badgeText)
        return startY + BADGE_HEIGHT + SECTION_GAP
    }

    private fun drawFooter(canvas: Canvas, footer: String, paints: CardPaints, startY: Float) {
        canvas.drawLine(CARD_LEFT, startY, CARD_RIGHT, startY, paints.divider)
        canvas.drawText(footer, CARD_WIDTH / 2f, startY + FOOTER_OFFSET, paints.footer)
    }

    private fun computeCardHeight(data: SummaryCardData, wordsHeight: Int): Int {
        var h = (OUTER_PAD + INNER_PAD) * 2f
        h += HEADER_TITLE_HEIGHT + TIMESTAMP_HEIGHT + SECTION_GAP
        if (data.sessionTitle != null) h += SUBTITLE_HEIGHT
        h += HERO_FIXED_HEIGHT + wordsHeight + SECTION_GAP
        h += (if (data.rows.isEmpty()) ROW_HEIGHT else data.rows.size * ROW_HEIGHT) + SECTION_GAP
        if (data.varianceLabel != null) h += BADGE_HEIGHT + SECTION_GAP
        h += FOOTER_HEIGHT
        return h.toInt()
    }

    private fun buildStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()

    private fun loadTypeface(fontResId: Int): Typeface = typefaceCache.getOrPut(fontResId) {
        ResourcesCompat.getFont(appContext, fontResId) ?: Typeface.DEFAULT
    }

    private fun writeCardPng(bitmap: Bitmap): File {
        val dir = File(appContext.cacheDir, SHARED_CARDS_DIR).apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - STALE_FILE_AGE_MS
        dir.listFiles()?.forEach { existing ->
            if (existing.lastModified() < cutoff) existing.delete()
        }
        val file = File(dir, "note_summary_${UUID.randomUUID()}.png")
        FileOutputStream(file).use { stream ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream)) {
                "Failed to compress summary card PNG"
            }
        }
        return file
    }

    private class CardPaints(uiRegular: Typeface, uiBold: Typeface, monoBold: Typeface, monoSemiBold: Typeface) {
        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SURFACE }
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = COLOR_BORDER
        }
        val heroFill = Paint(Paint.ANTI_ALIAS_FLAG)
        val pillFill = Paint(Paint.ANTI_ALIAS_FLAG)
        val divider = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 2f
            color = COLOR_BORDER
        }
        val title = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiBold
            textSize = 42f
            color = COLOR_TEXT_PRIMARY
        }
        val sessionTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiBold
            textSize = 30f
            color = COLOR_ACCENT
        }
        val muted = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiRegular
            textSize = 26f
            color = COLOR_TEXT_MUTED
        }
        val heroMuted = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiRegular
            textSize = 26f
            color = COLOR_HERO_MUTED
        }
        val heroTotal = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoBold
            textSize = 68f
            color = COLOR_WHITE
        }
        val heroWords = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiRegular
            textSize = 28f
            color = COLOR_HERO_WORDS
        }
        val pillText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoBold
            textSize = 26f
            color = COLOR_WHITE
            textAlign = Paint.Align.CENTER
        }
        val rowExpr = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoSemiBold
            textSize = 28f
            color = COLOR_TEXT_SECONDARY
        }
        val rowSubtotal = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoBold
            textSize = 30f
            color = COLOR_TEXT_PRIMARY
            textAlign = Paint.Align.RIGHT
        }
        val badgeText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiBold
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        val footer = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiRegular
            textSize = 24f
            color = COLOR_TEXT_MUTED
            textAlign = Paint.Align.CENTER
        }
    }

    private companion object {
        const val SHARED_CARDS_DIR = "shared_cards"
        const val STALE_FILE_AGE_MS = 24L * 60L * 60L * 1000L
        const val PNG_QUALITY = 100
        const val CARD_WIDTH = 1080
        const val OUTER_PAD = 40f
        const val INNER_PAD = 48f
        const val CARD_LEFT = OUTER_PAD + INNER_PAD
        const val CARD_RIGHT = CARD_WIDTH - OUTER_PAD - INNER_PAD
        const val CONTENT_WIDTH = (CARD_RIGHT - CARD_LEFT).toInt()
        const val CARD_RADIUS = 36f
        const val HERO_RADIUS = 28f
        const val HERO_PAD = 40f
        const val HERO_PAD_2X = 80
        const val HERO_FIXED_HEIGHT = 252f
        const val HERO_LABEL_Y = 58f
        const val HERO_TOTAL_Y = 136f
        const val HERO_WORDS_Y = 164f
        const val HERO_NOTES_BOTTOM_OFFSET = 32f
        const val HERO_MIN_TOTAL_SIZE = 42f
        const val HEADER_TITLE_OFFSET = 40f
        const val HEADER_TITLE_HEIGHT = 56f
        const val SUBTITLE_OFFSET = 32f
        const val SUBTITLE_HEIGHT = 44f
        const val TIMESTAMP_OFFSET = 28f
        const val TIMESTAMP_HEIGHT = 40f
        const val SECTION_GAP = 32f
        const val ROW_HEIGHT = 86f
        const val PILL_WIDTH = 164f
        const val PILL_TOP_OFFSET = 14f
        const val PILL_RADIUS = 16f
        const val EXPR_GAP = 24f
        const val BADGE_HEIGHT = 68f
        const val FOOTER_HEIGHT = 76f
        const val FOOTER_OFFSET = 48f

        const val COLOR_BG = 0xFFF8FAFC.toInt()
        const val COLOR_SURFACE = 0xFFFFFFFF.toInt()
        const val COLOR_BORDER = 0xFFE5E7EB.toInt()
        const val COLOR_ACCENT = 0xFF059669.toInt()
        const val COLOR_TEXT_PRIMARY = 0xFF0F172A.toInt()
        const val COLOR_TEXT_SECONDARY = 0xFF475569.toInt()
        const val COLOR_TEXT_MUTED = 0xFF64748B.toInt()
        const val COLOR_WHITE = 0xFFFFFFFF.toInt()
        const val COLOR_HERO_START = 0xFF0F172A.toInt()
        const val COLOR_HERO_END = 0xFF064E3B.toInt()
        const val COLOR_HERO_MUTED = 0xFFCBD5E1.toInt()
        const val COLOR_HERO_WORDS = 0xFF6EE7B7.toInt()
        const val COLOR_SURPLUS_BG = 0xFFD1FAE5.toInt()
        const val COLOR_SURPLUS_FG = 0xFF047857.toInt()
        const val COLOR_SHORTAGE_BG = 0xFFFEE2E2.toInt()
        const val COLOR_SHORTAGE_FG = 0xFFB91C1C.toInt()
        const val COLOR_MATCH_BG = 0xFFA7F3D0.toInt()
        const val COLOR_MATCH_FG = 0xFF065F46.toInt()
    }
}

internal fun ellipsize(text: String, paint: TextPaint, maxWidth: Float): String =
    TextUtils.ellipsize(text, paint, maxWidth, TextUtils.TruncateAt.END).toString()

internal fun fitTextSize(text: String, paint: TextPaint, maxWidth: Float, minSize: Float): Float {
    var size = paint.textSize
    while (size > minSize && paint.measureText(text) > maxWidth) {
        size -= 2f
        paint.textSize = size
    }
    return size
}

internal fun centeredBaseline(centerY: Float, paint: Paint): Float {
    val fm = paint.fontMetrics
    return centerY - (fm.ascent + fm.descent) / 2f
}
