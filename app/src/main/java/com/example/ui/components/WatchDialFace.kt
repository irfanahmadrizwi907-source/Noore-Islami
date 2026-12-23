package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomDialFont
import com.example.data.DEFAULT_CUSTOM_DIAL_FONT_ID
import com.example.data.WatchBezelStyle
import com.example.data.WatchDial
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NunitoFontFamily
import java.io.File
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WatchDialFace(
    dial: WatchDial,
    nowMillis: Long,
    timeZone: TimeZone,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    showSecondHand: Boolean = true,
    showBezelAndCrown: Boolean = true,
    showGlassSheen: Boolean = true,
    showOverlayMarkers: Boolean = true,
    customName: String = "",
    customTopLabel: String = "",
    customFontId: String = DEFAULT_CUSTOM_DIAL_FONT_ID,
    customImagePath: String? = null,
    customImageVersion: Long = 0L,
) {
    val cal = remember(nowMillis / 1_000L, timeZone.id) {
        Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
    }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val useClassicAdaptive = dial.drawableRes == null && !dial.isCustomEditable
    val handColor = if (useClassicAdaptive) {
        if (isDark) Color(0xFFF3F0E8) else Color(0xFF161616)
    } else {
        dial.handColor
    }
    val secondHandColor = if (useClassicAdaptive) Color(0xFFC62828) else dial.secondHandColor
    val pinColor = if (useClassicAdaptive) Color(0xFFC8A24D) else dial.centerPinColor
    val coreColor = if (useClassicAdaptive) handColor else dial.centerCoreColor
    val rimColor = if (useClassicAdaptive) {
        if (isDark) Color(0xFF33494B) else Color(0xFFE7E2D7)
    } else {
        dial.rimColor
    }
    val handShadowColor = Color.Black.copy(alpha = if (dial.isDarkFace || (useClassicAdaptive && isDark)) 0.55f else 0.28f)
    val handLumeColor = if (dial.isDarkFace || (useClassicAdaptive && isDark)) {
        Color.White.copy(alpha = 0.85f)
    } else {
        Color(0xFFEFEADF).copy(alpha = 0.72f)
    }

    val urduHours = remember {
        listOf("۱۲", "۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۱۰", "۱۱")
    }

    // Metallic bezel palette tuned per dial family
    val bezelColors = remember(dial.bezelStyle, isDark) {
        when (dial.bezelStyle) {
            WatchBezelStyle.GOLD -> listOf(
                Color(0xFFF6E3A0),
                Color(0xFFC4973D),
                Color(0xFF7B5A1C),
                Color(0xFFE8C872),
                Color(0xFF9F772A),
            )
            WatchBezelStyle.DARK_STEEL -> listOf(
                Color(0xFF5A656B),
                Color(0xFF282E32),
                Color(0xFF101417),
                Color(0xFF454E54),
                Color(0xFF1E2326),
            )
            WatchBezelStyle.SILVER -> if (isDark && useClassicAdaptive) {
                listOf(
                    Color(0xFF9DA7AC),
                    Color(0xFF4E575B),
                    Color(0xFF262D30),
                    Color(0xFF818B90),
                    Color(0xFF394145),
                )
            } else {
                listOf(
                    Color(0xFFF7F8FA),
                    Color(0xFFC3C9CF),
                    Color(0xFF7A8289),
                    Color(0xFFE8ECEF),
                    Color(0xFFA0A8B0),
                )
            }
        }
    }

    val customImageBitmap = remember(dial.isCustomEditable, customImagePath, customImageVersion) {
        if (!dial.isCustomEditable || customImagePath.isNullOrBlank()) {
            null
        } else {
            runCatching {
                val file = File(customImagePath)
                if (file.exists() && file.canRead() && file.length() > 0L) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }.getOrNull()
        }
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val outerSize = maxWidth.coerceAtMost(maxHeight)
        val dialSize = outerSize
        val sizeScale = (dialSize.value / 116f).coerceIn(0.60f, 1.85f)
        val bezelThickness = if (showBezelAndCrown) (2.4f * sizeScale).coerceIn(1.6f, 4.2f).dp else 0.dp
        val faceSize = dialSize - bezelThickness * 2f

        Box(
            modifier = Modifier.size(outerSize),
            contentAlignment = Alignment.Center,
        ) {
            // 1) Metallic Case Bezel (Crown removed so the watch fills its full circular size)
            if (showBezelAndCrown) {
                Canvas(modifier = Modifier.size(outerSize)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val bezelOuterR = dialSize.toPx() / 2f

                    // Outer metallic watch case bezel ring
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = bezelColors + bezelColors.first(),
                            center = center,
                        ),
                        radius = bezelOuterR,
                        center = center,
                    )
                    // Outer crisp highlight edge
                    drawCircle(
                        color = Color.White.copy(alpha = 0.30f),
                        radius = bezelOuterR - 0.5.dp.toPx(),
                        center = center,
                        style = Stroke(width = 0.8.dp.toPx()),
                    )
                    // Inner recessed bezel lip
                    val innerLipR = bezelOuterR - bezelThickness.toPx() + 0.5.dp.toPx()
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.42f),
                        radius = innerLipR,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                }
            }

            // 2) Dial Face Content (Image / Classic Urdu / Custom Photo & Name)
            Box(
                modifier = Modifier
                    .size(faceSize)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    dial.isCustomEditable -> {
                        val dialFace = Color(0xFFFFFFFF)
                        val tickColor = Color(0xFF121212)
                        val numeralColor = Color(0xFF111111)
                        val numeralRadiusDp = faceSize * 0.365f
                        val selectedCustomFont = remember(customFontId) {
                            CustomDialFont.fromId(customFontId)
                        }
                        val customDialFontFamily = remember(selectedCustomFont) {
                            resolveCustomDialFontFamily(selectedCustomFont)
                        }
                        val customDialFontWeight = if (selectedCustomFont.useSyntheticBold) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                        val nameHasRtlScript = remember(customName) {
                            customName.any { ch ->
                                val dir = Character.getDirectionality(ch)
                                dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT ||
                                    dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(1.dp, rimColor.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val radius = size.minDimension / 2f
                                val center = Offset(size.width / 2f, size.height / 2f)

                                drawCircle(color = dialFace, radius = radius, center = center)

                                for (i in 0 until 60) {
                                    val isHourTick = i % 5 == 0
                                    val angle = (i * 6.0 - 90.0) * PI / 180.0
                                    val outerR = radius * 0.96f
                                    val innerR = radius * if (isHourTick) 0.865f else 0.90f
                                    val start = Offset(
                                        center.x + (outerR * cos(angle)).toFloat(),
                                        center.y + (outerR * sin(angle)).toFloat(),
                                    )
                                    val end = Offset(
                                        center.x + (innerR * cos(angle)).toFloat(),
                                        center.y + (innerR * sin(angle)).toFloat(),
                                    )
                                    drawLine(
                                        color = tickColor,
                                        start = start,
                                        end = end,
                                        strokeWidth = if (isHourTick) {
                                            (2.1f * sizeScale).coerceIn(1.3f, 3.8f).dp.toPx()
                                        } else {
                                            (0.95f * sizeScale).coerceIn(0.6f, 1.8f).dp.toPx()
                                        },
                                        cap = StrokeCap.Butt,
                                    )
                                }
                            }

                            urduHours.forEachIndexed { idx, glyph ->
                                val angleRad = (idx * 30.0 - 90.0) * PI / 180.0
                                val ox = numeralRadiusDp * cos(angleRad).toFloat()
                                val oy = numeralRadiusDp * sin(angleRad).toFloat()
                                Text(
                                    text = glyph,
                                    fontFamily = customDialFontFamily,
                                    fontWeight = customDialFontWeight,
                                    fontSize = (10.2f * sizeScale).coerceIn(7.2f, 17f).sp,
                                    lineHeight = (15.5f * sizeScale).coerceIn(11f, 25f).sp,
                                    color = numeralColor,
                                    modifier = Modifier.offset(x = ox, y = oy - 0.5.dp),
                                )
                            }

                            if (customTopLabel.isNotBlank()) {
                                Text(
                                    text = customTopLabel.trim().uppercase(),
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = (4.8f * sizeScale).coerceIn(4.0f, 8.6f).sp,
                                    letterSpacing = (0.3f * sizeScale).sp,
                                    color = Color(0xFF1A1A1A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .offset(y = -faceSize * 0.22f)
                                        .padding(horizontal = faceSize * 0.29f),
                                )
                            }

                            val artSize = faceSize * 0.39f
                            if (customImageBitmap != null) {
                                Image(
                                    bitmap = customImageBitmap,
                                    contentDescription = customName.ifBlank { dial.titleEn },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .offset(y = -faceSize * 0.015f)
                                        .size(artSize)
                                        .clip(CircleShape)
                                        .border(
                                            width = (1.1f * sizeScale).coerceIn(0.8f, 2.0f).dp,
                                            color = Color(0xFFC8A24D).copy(alpha = 0.85f),
                                            shape = CircleShape,
                                        ),
                                )
                            } else if (dial.drawableRes != null) {
                                Image(
                                    painter = painterResource(id = dial.drawableRes),
                                    contentDescription = dial.titleEn,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .offset(y = -faceSize * 0.015f)
                                        .size(artSize * 1.06f),
                                )
                            }

                            if (customName.isNotBlank()) {
                                Text(
                                    text = customName.trim(),
                                    fontFamily = if (nameHasRtlScript) customDialFontFamily else NunitoFontFamily,
                                    fontWeight = if (nameHasRtlScript) customDialFontWeight else FontWeight.Bold,
                                    fontSize = (if (nameHasRtlScript) 9.6f else 8.4f).let { base ->
                                        (base * sizeScale).coerceIn(6.6f, 16f).sp
                                    },
                                    lineHeight = (if (nameHasRtlScript) 17.5f else 13f).let { base ->
                                        (base * sizeScale).coerceIn(11f, 30f).sp
                                    },
                                    color = Color(0xFF141414),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .offset(y = faceSize * 0.235f)
                                        .padding(horizontal = faceSize * 0.20f),
                                )
                            }
                        }
                    }

                    dial.drawableRes != null -> {
                        Image(
                            painter = painterResource(id = dial.drawableRes),
                            contentDescription = dial.titleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    else -> {
                        val numeralRadiusDp = faceSize * 0.34f
                        val dialFace = if (isDark) Color(0xFF1F2F31) else Color(0xFFFFFFFF)
                        val tickColor = if (isDark) Color(0xFFB8C4C2) else Color(0xFF222222)
                        val numeralColor = if (isDark) Color(0xFFF5F2EA) else Color(0xFF141414)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f
                            val center = Offset(size.width / 2f, size.height / 2f)

                            drawCircle(color = dialFace, radius = radius, center = center)
                            if (!showBezelAndCrown) {
                                drawCircle(
                                    color = rimColor,
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 1.5.dp.toPx()),
                                )
                            }

                            for (i in 0 until 60) {
                                val isHourTick = i % 5 == 0
                                val angle = (i * 6.0 - 90.0) * PI / 180.0
                                val outerR = radius * 0.94f
                                val innerR = radius * if (isHourTick) 0.855f else 0.89f
                                val start = Offset(
                                    center.x + (outerR * cos(angle)).toFloat(),
                                    center.y + (outerR * sin(angle)).toFloat(),
                                )
                                val end = Offset(
                                    center.x + (innerR * cos(angle)).toFloat(),
                                    center.y + (innerR * sin(angle)).toFloat(),
                                )
                                drawLine(
                                    color = if (isHourTick) tickColor else tickColor.copy(alpha = 0.65f),
                                    start = start,
                                    end = end,
                                    strokeWidth = if (isHourTick) (1.4f * sizeScale).dp.toPx() else (0.85f * sizeScale).dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }

                        urduHours.forEachIndexed { idx, glyph ->
                            val angleRad = (idx * 30.0 - 90.0) * PI / 180.0
                            val ox = numeralRadiusDp * cos(angleRad).toFloat()
                            val oy = numeralRadiusDp * sin(angleRad).toFloat()
                            Text(
                                text = glyph,
                                fontFamily = NastaliqFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (11.2f * sizeScale).coerceIn(8.2f, 18.5f).sp,
                                lineHeight = (13.5f * sizeScale).coerceIn(10f, 22f).sp,
                                color = numeralColor,
                                modifier = Modifier.offset(x = ox, y = oy - 1.dp),
                            )
                        }
                    }
                }

                // 3) Smart Luxury Hour & Minute Markers + Cardinal Dots for Sacred Scene Dials
                if (showOverlayMarkers && dial.showOverlayMarkers) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val markerColor = dial.overlayMarkerColor
                        val shadowColor = Color.Black.copy(alpha = 0.72f)

                        // Subtle recessed chapter track ring inside the bezel framing the indices
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.24f),
                            radius = radius * 0.89f,
                            center = center,
                            style = Stroke(width = (3.4f * sizeScale).coerceIn(2.0f, 6.0f).dp.toPx()),
                        )

                        for (i in 0 until 60) {
                            val isHour = i % 5 == 0
                            val isCardinal = i % 15 == 0
                            val angle = (i * 6.0 - 90.0) * PI / 180.0
                            val outerR = radius * 0.945f
                            val innerR = radius * when {
                                isCardinal -> 0.815f
                                isHour -> 0.845f
                                else -> 0.905f
                            }
                            val s = Offset(
                                center.x + (outerR * cos(angle)).toFloat(),
                                center.y + (outerR * sin(angle)).toFloat(),
                            )
                            val e = Offset(
                                center.x + (innerR * cos(angle)).toFloat(),
                                center.y + (innerR * sin(angle)).toFloat(),
                            )
                            val sw = when {
                                isCardinal -> (2.5f * sizeScale).coerceIn(1.5f, 4.2f).dp.toPx()
                                isHour -> (1.7f * sizeScale).coerceIn(1.1f, 3.0f).dp.toPx()
                                else -> (0.75f * sizeScale).coerceIn(0.45f, 1.3f).dp.toPx()
                            }
                            // Dark halo backing so markers remain razor-sharp on bright domes & dark skies
                            drawLine(
                                color = shadowColor,
                                start = s,
                                end = e,
                                strokeWidth = sw + 1.2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = if (isHour) markerColor else markerColor.copy(alpha = 0.72f),
                                start = s,
                                end = e,
                                strokeWidth = sw,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }

                // 4) Luxury Dauphine Clock Hands (Hour, Minute, Lollipop Second, 3-Layer Center Pin)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val hs = dial.handScale
                    val hw = (sizeScale * 0.92f).coerceIn(0.66f, 1.48f)
                    val shadowOffset = Offset((1.1f * hw).dp.toPx(), (1.4f * hw).dp.toPx())

                    // Hour Hand (tapered dauphine sword + drop shadow + subtle lume center strip)
                    val hourAngle = (hour + minute / 60f) * 30f
                    rotate(degrees = hourAngle, pivot = center) {
                        val hPath = Path().apply {
                            moveTo(center.x, center.y - radius * 0.45f * hs)
                            lineTo(center.x + (2.9f * hw).dp.toPx(), center.y - radius * 0.16f * hs)
                            lineTo(center.x + (1.55f * hw).dp.toPx(), center.y + (4.2f * hw).dp.toPx())
                            lineTo(center.x - (1.55f * hw).dp.toPx(), center.y + (4.2f * hw).dp.toPx())
                            lineTo(center.x - (2.9f * hw).dp.toPx(), center.y - radius * 0.16f * hs)
                            close()
                        }
                        rotate(degrees = 0f, pivot = center) {
                            drawPath(
                                path = Path().apply {
                                    addPath(hPath, offset = shadowOffset * 0.7f)
                                },
                                color = handShadowColor,
                            )
                        }
                        drawPath(hPath, color = handColor)
                        drawLine(
                            color = handLumeColor,
                            start = Offset(center.x, center.y - radius * 0.12f * hs),
                            end = Offset(center.x, center.y - radius * 0.37f * hs),
                            strokeWidth = (1.1f * hw).dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Minute Hand (longer tapered sword + drop shadow + lume strip)
                    val minuteAngle = (minute + second / 60f) * 6f
                    rotate(degrees = minuteAngle, pivot = center) {
                        val mPath = Path().apply {
                            moveTo(center.x, center.y - radius * 0.69f * hs)
                            lineTo(center.x + (2.25f * hw).dp.toPx(), center.y - radius * 0.28f * hs)
                            lineTo(center.x + (1.25f * hw).dp.toPx(), center.y + (4.5f * hw).dp.toPx())
                            lineTo(center.x - (1.25f * hw).dp.toPx(), center.y + (4.5f * hw).dp.toPx())
                            lineTo(center.x - (2.25f * hw).dp.toPx(), center.y - radius * 0.28f * hs)
                            close()
                        }
                        drawPath(
                            path = Path().apply {
                                addPath(mPath, offset = shadowOffset * 0.7f)
                            },
                            color = handShadowColor,
                        )
                        drawPath(mPath, color = handColor)
                        drawLine(
                            color = handLumeColor,
                            start = Offset(center.x, center.y - radius * 0.16f * hs),
                            end = Offset(center.x, center.y - radius * 0.57f * hs),
                            strokeWidth = (0.95f * hw).dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Second Hand (slim needle with counterweight tail & lollipop ring)
                    if (showSecondHand) {
                        val secondAngle = second * 6f
                        rotate(degrees = secondAngle, pivot = center) {
                            drawLine(
                                color = handShadowColor.copy(alpha = 0.35f),
                                start = Offset(center.x + 0.6.dp.toPx(), center.y + radius * 0.18f * hs + 0.7.dp.toPx()),
                                end = Offset(center.x + 0.6.dp.toPx(), center.y - radius * 0.76f * hs + 0.7.dp.toPx()),
                                strokeWidth = (1.15f * hw).dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = secondHandColor,
                                start = Offset(center.x, center.y + radius * 0.18f * hs),
                                end = Offset(center.x, center.y - radius * 0.76f * hs),
                                strokeWidth = (1.15f * hw).dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            // Classic lollipop counterweight dot
                            drawCircle(
                                color = secondHandColor,
                                radius = (2.1f * hw).dp.toPx(),
                                center = Offset(center.x, center.y + radius * 0.13f * hs),
                            )
                        }
                    }

                    // 3-layer brushed Center Pin cap
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.35f),
                        radius = (4.8f * hw).dp.toPx(),
                        center = center + Offset(0.5.dp.toPx(), 0.7.dp.toPx()),
                    )
                    drawCircle(color = pinColor, radius = (4.3f * hw).dp.toPx(), center = center)
                    drawCircle(color = coreColor, radius = (2.15f * hw).dp.toPx(), center = center)
                    drawCircle(color = pinColor.copy(alpha = 0.85f), radius = (0.9f * hw).dp.toPx(), center = center)
                }

                // 5) Domed Sapphire Glass / Crystal Sheen Overlay (subtle, never obscures artwork)
                if (showGlassSheen) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Soft radial domed crystal gloss along upper-left quadrant
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (dial.isDarkFace) 0.17f else 0.24f),
                                    Color.White.copy(alpha = 0.04f),
                                    Color.Transparent,
                                ),
                                center = Offset(center.x - radius * 0.34f, center.y - radius * 0.38f),
                                radius = radius * 0.88f,
                            ),
                            radius = radius,
                            center = center,
                        )

                        // Subtle curved inner crystal vignette for authentic watch depth
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.18f),
                                ),
                                center = center,
                                radius = radius,
                            ),
                            radius = radius,
                            center = center,
                        )

                        // Crisp diagonal upper sapphire arc glint
                        drawArc(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.32f),
                                    Color.White.copy(alpha = 0.0f),
                                ),
                            ),
                            startAngle = 206f,
                            sweepAngle = 62f,
                            useCenter = false,
                            topLeft = Offset(center.x - radius * 0.86f, center.y - radius * 0.86f),
                            size = Size(radius * 1.72f, radius * 1.72f),
                            style = Stroke(width = (1.6f * sizeScale).coerceIn(1.0f, 3.0f).dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
    }
}
