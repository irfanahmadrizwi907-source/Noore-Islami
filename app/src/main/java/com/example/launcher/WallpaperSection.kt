package com.example.launcher

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.example.ui.components.NoorCard
import com.example.ui.theme.NoorColors
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private enum class IslamicWallpaperStyle(val id: String, val title: String) {
    RUB_EL_HIZB("rub_el_hizb", "Rub el Hizb"),
    MIHRAB_ARCH("mihrab_arch", "Mihrab Arch"),
    GIRIH_HEX("girih_hex", "Girih Lattice"),
    ARABESQUE_ROSETTE("arabesque_rosette", "Arabesque"),
    FANOUS_GLOW("fanous_glow", "Fanous Glow"),
    CRESCENT_DUNES("crescent_dunes", "Crescent Sky"),
}

/**
 * More screen section offering 6 code-drawn Islamic geometric wallpapers
 * dynamically harmonized with the active theme preset colors.
 */
@Composable
fun WallpaperSection(
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var applyingId by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    NoorCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wallpaper_section_card"),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Wallpaper",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = colors.inkColor,
                )
                Text(
                    text = "6 Islamic geometric wallpapers · Current theme colors",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = colors.mutColor,
                )
            }

            IslamicWallpaperStyle.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { style ->
                        val isBusy = applyingId == style.id
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.bgColor)
                                .border(1.dp, colors.dividerColor, RoundedCornerShape(16.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.68f)
                                    .clip(RoundedCornerShape(12.dp)),
                            ) {
                                ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                                    drawIntoCanvas { canvas ->
                                        drawIslamicWallpaper(
                                            canvas = canvas.nativeCanvas,
                                            width = size.width,
                                            height = size.height,
                                            style = style,
                                            colors = colors,
                                        )
                                    }
                                }
                            }

                            Text(
                                text = style.title,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.inkColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("wallpaper_apply_${style.id}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.accColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f))
                                    .clickable(
                                        enabled = applyingId == null,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true),
                                        onClick = {
                                            applyingId = style.id
                                            statusMessage = null
                                            scope.launch {
                                                val result = applyIslamicWallpaper(context, style, colors)
                                                applyingId = null
                                                if (result.isSuccess) {
                                                    isErrorStatus = false
                                                    statusMessage = "${style.title} wallpaper set ho gaya!"
                                                } else {
                                                    isErrorStatus = true
                                                    statusMessage = "Wallpaper set nahi ho saka."
                                                }
                                            }
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = colors.accColor,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Text(
                                        text = "Apply",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp,
                                        color = colors.accColor,
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            statusMessage?.let { msg ->
                Text(
                    text = msg,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (isErrorStatus) colors.mutColor else colors.accColor,
                    modifier = Modifier.testTag("wallpaper_status_message"),
                )
            }
        }
    }
}

private suspend fun applyIslamicWallpaper(
    context: Context,
    style: IslamicWallpaperStyle,
    colors: NoorColors,
): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
        val dm = context.resources.displayMetrics
        val width = dm.widthPixels.coerceIn(720, 1440)
        val height = dm.heightPixels.coerceIn(1280, 3200)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            drawIslamicWallpaper(
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                style = style,
                colors = colors,
            )
            WallpaperManager.getInstance(context.applicationContext).setBitmap(bitmap)
        } finally {
            bitmap.recycle()
        }
    }
}

private fun drawIslamicWallpaper(
    canvas: Canvas,
    width: Float,
    height: Float,
    style: IslamicWallpaperStyle,
    colors: NoorColors,
) {
    val bg = colors.bgColor.toArgb()
    val ca = colors.caColor.toArgb()
    val cb = colors.cbColor.toArgb()
    val acc = colors.accColor.toArgb()
    val gold = colors.goldColor.toArgb()
    val ink = colors.inkColor.toArgb()

    val strokeWidth = (min(width, height) * 0.0055f).coerceAtLeast(1f)
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.STROKE
        this.strokeWidth = strokeWidth
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.FILL
    }

    // 1) Base gradient harmonized with active preset
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = when (style) {
            IslamicWallpaperStyle.RUB_EL_HIZB -> LinearGradient(
                0f, 0f, width, height,
                intArrayOf(ca, bg, cb),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
            IslamicWallpaperStyle.MIHRAB_ARCH -> LinearGradient(
                0f, 0f, 0f, height,
                intArrayOf(cb, ca, bg),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP,
            )
            IslamicWallpaperStyle.GIRIH_HEX -> LinearGradient(
                width, 0f, 0f, height,
                intArrayOf(bg, ca, cb),
                floatArrayOf(0f, 0.50f, 1f),
                Shader.TileMode.CLAMP,
            )
            IslamicWallpaperStyle.ARABESQUE_ROSETTE -> LinearGradient(
                0f, 0f, width, height,
                intArrayOf(bg, cb, ca),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP,
            )
            IslamicWallpaperStyle.FANOUS_GLOW -> LinearGradient(
                0f, 0f, 0f, height,
                intArrayOf(ca, bg, ColorUtils.blendARGB(bg, ink, 0.14f)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
            IslamicWallpaperStyle.CRESCENT_DUNES -> LinearGradient(
                0f, 0f, 0f, height,
                intArrayOf(ColorUtils.blendARGB(bg, ink, 0.10f), ca, cb),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
    }
    canvas.drawRect(0f, 0f, width, height, bgPaint)

    // 2) Geometric Islamic overlay artwork
    when (style) {
        IslamicWallpaperStyle.RUB_EL_HIZB -> {
            val step = min(width, height) * 0.24f
            linePaint.color = ColorUtils.setAlphaComponent(gold, 110)
            var y = 0f
            while (y <= height + step) {
                var x = 0f
                while (x <= width + step) {
                    drawEightPointStar(canvas, x, y, step * 0.42f, linePaint)
                    fillPaint.color = ColorUtils.setAlphaComponent(acc, 36)
                    canvas.drawCircle(x, y, step * 0.10f, fillPaint)
                    x += step
                }
                y += step
            }
            // Central focal star
            linePaint.color = ColorUtils.setAlphaComponent(acc, 145)
            linePaint.strokeWidth = strokeWidth * 1.4f
            drawEightPointStar(canvas, width / 2f, height * 0.44f, min(width, height) * 0.28f, linePaint)
        }

        IslamicWallpaperStyle.MIHRAB_ARCH -> {
            val cx = width / 2f
            val baseBottom = height * 0.86f
            val archTop = height * 0.18f
            val archW = width * 0.72f
            for (i in 0..3) {
                val inset = i * (width * 0.065f)
                val path = createMihrabPath(cx, archTop + inset * 1.25f, baseBottom - inset * 0.4f, archW - inset * 2f)
                linePaint.color = ColorUtils.setAlphaComponent(if (i % 2 == 0) gold else acc, 140 - i * 24)
                linePaint.strokeWidth = strokeWidth * (1.6f - i * 0.2f).coerceAtLeast(0.8f)
                canvas.drawPath(path, linePaint)
            }
            // Subtle inner glow
            fillPaint.shader = RadialGradient(
                cx, height * 0.36f, min(width, height) * 0.40f,
                ColorUtils.setAlphaComponent(gold, 85),
                ColorUtils.setAlphaComponent(gold, 0),
                Shader.TileMode.CLAMP,
            )
            canvas.drawCircle(cx, height * 0.36f, min(width, height) * 0.40f, fillPaint)
            fillPaint.shader = null
            drawCrescent(canvas, cx, height * 0.34f, min(width, height) * 0.095f, ColorUtils.setAlphaComponent(gold, 210))
        }

        IslamicWallpaperStyle.GIRIH_HEX -> {
            val r = min(width, height) * 0.13f
            val dx = r * 1.5f
            val dy = (r * kotlin.math.sqrt(3.0)).toFloat()
            linePaint.color = ColorUtils.setAlphaComponent(acc, 105)
            var col = -1
            while (col * dx <= width + r * 2f) {
                var row = -1
                val offsetY = if (col % 2 == 0) 0f else dy / 2f
                while (row * dy <= height + r * 2f) {
                    val cx = col * dx
                    val cy = row * dy + offsetY
                    drawPolygon(canvas, cx, cy, r * 0.92f, 6, 0f, linePaint)
                    linePaint.color = ColorUtils.setAlphaComponent(gold, 75)
                    drawPolygon(canvas, cx, cy, r * 0.56f, 6, 30f, linePaint)
                    linePaint.color = ColorUtils.setAlphaComponent(acc, 105)
                    row++
                }
                col++
            }
        }

        IslamicWallpaperStyle.ARABESQUE_ROSETTE -> {
            val r = min(width, height) * 0.22f
            val stepX = r * 1.25f
            val stepY = r * 1.25f
            var y = 0f
            while (y <= height + r) {
                var x = 0f
                while (x <= width + r) {
                    linePaint.color = ColorUtils.setAlphaComponent(acc, 78)
                    canvas.drawCircle(x, y, r * 0.62f, linePaint)
                    linePaint.color = ColorUtils.setAlphaComponent(gold, 95)
                    canvas.drawCircle(x, y, r * 0.32f, linePaint)
                    x += stepX
                }
                y += stepY
            }
        }

        IslamicWallpaperStyle.FANOUS_GLOW -> {
            val cx = width / 2f
            val cy = height * 0.38f
            fillPaint.shader = RadialGradient(
                cx, cy, min(width, height) * 0.52f,
                ColorUtils.setAlphaComponent(gold, 115),
                ColorUtils.setAlphaComponent(gold, 0),
                Shader.TileMode.CLAMP,
            )
            canvas.drawCircle(cx, cy, min(width, height) * 0.52f, fillPaint)
            fillPaint.shader = null
            // Hanging chain
            linePaint.color = ColorUtils.setAlphaComponent(gold, 165)
            canvas.drawLine(cx, 0f, cx, cy - min(width, height) * 0.16f, linePaint)
            // Stylized geometric fanous diamond
            val lr = min(width, height) * 0.15f
            val lantern = Path().apply {
                moveTo(cx, cy - lr)
                lineTo(cx + lr * 0.72f, cy)
                lineTo(cx, cy + lr * 1.15f)
                lineTo(cx - lr * 0.72f, cy)
                close()
            }
            fillPaint.color = ColorUtils.setAlphaComponent(gold, 56)
            canvas.drawPath(lantern, fillPaint)
            linePaint.strokeWidth = strokeWidth * 1.35f
            canvas.drawPath(lantern, linePaint)
            drawEightPointStar(canvas, cx, cy, lr * 0.42f, linePaint)
            // Subtle background diamond mesh
            val step = min(width, height) * 0.18f
            linePaint.strokeWidth = strokeWidth * 0.7f
            linePaint.color = ColorUtils.setAlphaComponent(ink, 26)
            var d = -height
            while (d <= width + height) {
                canvas.drawLine(d, 0f, d + height, height, linePaint)
                canvas.drawLine(d, height, d + height, 0f, linePaint)
                d += step
            }
        }

        IslamicWallpaperStyle.CRESCENT_DUNES -> {
            // Soft star dots
            fillPaint.color = ColorUtils.setAlphaComponent(gold, 150)
            val starCoords = listOf(
                0.18f to 0.14f, 0.78f to 0.12f, 0.34f to 0.22f, 0.64f to 0.26f,
                0.14f to 0.32f, 0.86f to 0.30f, 0.50f to 0.11f, 0.26f to 0.40f,
                0.76f to 0.42f, 0.42f to 0.34f,
            )
            starCoords.forEachIndexed { idx, (fx, fy) ->
                val radius = min(width, height) * (if (idx % 3 == 0) 0.008f else 0.005f)
                canvas.drawCircle(width * fx, height * fy, radius, fillPaint)
            }
            // Crescent moon in upper sky
            drawCrescent(canvas, width * 0.50f, height * 0.28f, min(width, height) * 0.12f, ColorUtils.setAlphaComponent(gold, 215))
            // Layered desert dunes at bottom
            val duneColors = listOf(
                ColorUtils.setAlphaComponent(acc, 55),
                ColorUtils.setAlphaComponent(cb, 115),
                ColorUtils.setAlphaComponent(ca, 165),
            )
            val duneOffsets = listOf(0.62f, 0.72f, 0.82f)
            duneOffsets.forEachIndexed { i, startY ->
                val path = Path().apply {
                    moveTo(0f, height * startY)
                    cubicTo(
                        width * 0.30f, height * (startY - 0.08f),
                        width * 0.70f, height * (startY + 0.08f),
                        width, height * (startY - 0.02f),
                    )
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                fillPaint.color = duneColors[i]
                canvas.drawPath(path, fillPaint)
            }
        }
    }
}

private fun drawEightPointStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
    val half = radius * 0.72f
    val rect = RectF(cx - half, cy - half, cx + half, cy + half)
    canvas.drawRect(rect, paint)
    canvas.save()
    canvas.rotate(45f, cx, cy)
    canvas.drawRect(rect, paint)
    canvas.restore()
}

private fun drawPolygon(canvas: Canvas, cx: Float, cy: Float, radius: Float, sides: Int, startDeg: Float, paint: Paint) {
    val path = Path()
    for (i in 0 until sides) {
        val angle = ((startDeg + i * (360f / sides)) * PI / 180.0)
        val px = cx + (radius * cos(angle)).toFloat()
        val py = cy + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    canvas.drawPath(path, paint)
}

private fun createMihrabPath(cx: Float, top: Float, bottom: Float, width: Float): Path {
    val half = width / 2f
    val springY = top + (bottom - top) * 0.38f
    return Path().apply {
        moveTo(cx - half, bottom)
        lineTo(cx - half, springY)
        cubicTo(cx - half, top + (springY - top) * 0.35f, cx - half * 0.35f, top + 6f, cx, top)
        cubicTo(cx + half * 0.35f, top + 6f, cx + half, top + (springY - top) * 0.35f, cx + half, springY)
        lineTo(cx + half, bottom)
        close()
    }
}

private fun drawCrescent(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int) {
    val layerId = canvas.saveLayer(cx - radius * 1.4f, cy - radius * 1.4f, cx + radius * 1.4f, cy + radius * 1.4f, null)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    canvas.drawCircle(cx, cy, radius, paint)
    paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
    canvas.drawCircle(cx + radius * 0.36f, cy - radius * 0.16f, radius * 0.84f, paint)
    paint.xfermode = null
    canvas.restoreToCount(layerId)
}
