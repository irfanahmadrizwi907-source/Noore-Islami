package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TasbeehCounterModel
import com.example.data.TasbeehModelFamily
import com.example.ui.theme.DigitalFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Photorealistic 3D interactive Tasbih counter matching all 4 hardware reference models:
 * Wood & Brass ring counter, Glossy finger tally counter, Crystal Jewel tally counter,
 * and Handheld Wood/Marble Tasbih Wand with rolling beads & tassel.
 */
@Composable
fun TasbeehCounter3D(
    model: TasbeehCounterModel,
    count: Int,
    target: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (model.family) {
        TasbeehModelFamily.WOOD_BRASS -> WoodBrassCounter3D(
            model = model,
            count = count,
            target = target,
            onIncrement = onIncrement,
            onReset = onReset,
            modifier = modifier,
        )

        TasbeehModelFamily.CLASSIC_GLOSSY,
        TasbeehModelFamily.CRYSTAL_JEWEL -> FingerTallyCounter3D(
            model = model,
            count = count,
            target = target,
            onIncrement = onIncrement,
            onReset = onReset,
            modifier = modifier,
        )

        TasbeehModelFamily.TASBIH_WAND -> TasbihWandCounter3D(
            model = model,
            count = count,
            target = target,
            onIncrement = onIncrement,
            onReset = onReset,
            modifier = modifier,
        )
    }
}

@Composable
private fun WoodBrassCounter3D(
    model: TasbeehCounterModel,
    count: Int,
    target: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countCd = stringResource(R.string.cd_tasbeeh_button)
    var pulse by remember { mutableFloatStateOf(1f) }
    val btnScale by animateFloatAsState(
        targetValue = pulse,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 620f),
        finishedListener = { pulse = 1f },
        label = "woodBrassBtnScale",
    )

    Box(
        modifier = modifier
            .size(width = 236.dp, height = 310.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Ergonomic sculpted walnut wood body + brushed brass plates
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bodyPath = createErgonomicBodyPath(w, h, topPad = 10.dp.toPx(), bottomPad = 12.dp.toPx())

            // Ambient 3D ground shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.24f),
                topLeft = Offset(w * 0.14f, h * 0.05f),
                size = Size(w * 0.76f, h * 0.90f),
                cornerRadius = CornerRadius(72.dp.toPx(), 72.dp.toPx()),
            )

            // Walnut body base + rich wood lighting gradient
            drawPath(
                path = bodyPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        lerp(model.primaryColor, Color(0xFFD2A478), 0.28f),
                        model.primaryColor,
                        model.secondaryColor,
                        lerp(model.secondaryColor, Color.Black, 0.35f),
                    ),
                    start = Offset(w * 0.15f, 0f),
                    end = Offset(w * 0.9f, h),
                ),
            )

            // Natural walnut grain streaks across body
            for (i in 0..8) {
                val xFrac = 0.14f + i * 0.088f
                val grainPath = Path().apply {
                    moveTo(w * xFrac, h * 0.06f)
                    cubicTo(
                        w * (xFrac + 0.05f), h * 0.32f,
                        w * (xFrac - 0.04f), h * 0.65f,
                        w * (xFrac + 0.02f), h * 0.93f,
                    )
                }
                drawPath(
                    path = grainPath,
                    color = model.secondaryColor.copy(alpha = if (i % 2 == 0) 0.34f else 0.18f),
                    style = Stroke(width = (1.6f + (i % 3) * 0.9f).dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Specular highlight bevel on left & top rim
            drawPath(
                path = bodyPath,
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = 0.45f),
                        0.45f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.55f),
                    ),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
                style = Stroke(width = 3.dp.toPx()),
            )

            // Top brushed-brass plate housing the LCD
            val plateLeft = w * 0.13f
            val plateTop = h * 0.125f
            val plateW = w * 0.74f
            val plateH = h * 0.305f
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE1CFA1),
                        model.accentColor,
                        Color(0xFF7D6637),
                        Color(0xFFB39B62),
                    ),
                    start = Offset(plateLeft, plateTop),
                    end = Offset(plateLeft + plateW, plateTop + plateH),
                ),
                topLeft = Offset(plateLeft, plateTop),
                size = Size(plateW, plateH),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            )
            drawRoundRect(
                color = Color(0xFF3E2B14).copy(alpha = 0.55f),
                topLeft = Offset(plateLeft, plateTop),
                size = Size(plateW, plateH),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // Concentric brass socket rim around main button
            val cx = w * 0.50f
            val cy = h * 0.675f
            val outerRingR = 54.dp.toPx()
            drawCircle(
                color = Color.Black.copy(alpha = 0.36f),
                radius = outerRingR + 3.dp.toPx(),
                center = Offset(cx + 2.dp.toPx(), cy + 3.dp.toPx()),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE8D5A7), Color(0xFF9F8448), Color(0xFF5D481F)),
                    center = Offset(cx - 12.dp.toPx(), cy - 12.dp.toPx()),
                    radius = outerRingR * 1.4f,
                ),
                radius = outerRingR,
                center = Offset(cx, cy),
            )
        }

        // Wide olive-sage LCD screen inside the brass plate
        Column(
            modifier = Modifier
                .padding(top = 50.dp)
                .width(156.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFC5CEBE), Color(0xFFD5DDD0)),
                        ),
                    )
                    .border(2.dp, Color(0xFF4F442C), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    fontFamily = DigitalFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = Color(0xFF172118),
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "COUNT",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.5.sp,
                    letterSpacing = 0.9.sp,
                    color = Color(0xFF2B2010),
                )
                Text(
                    text = "RESET",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.5.sp,
                    letterSpacing = 0.9.sp,
                    color = Color(0xFF2B2010),
                )
            }
        }

        // Small domed brass RESET hardware button (upper right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 136.dp, end = 24.dp)
                .minimumInteractiveComponentSize()
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFF3E2B5), Color(0xFFA98C4B), Color(0xFF5D461D)),
                        center = Offset(10f, 10f),
                    ),
                )
                .border(1.5.dp, Color(0xFF3A2810), CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = false, radius = 22.dp),
                    onClick = onReset,
                ),
        )

        // Concentric grooved brass + ivory medallion main COUNT button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 158.dp)
                .size(102.dp)
                .scale(btnScale)
                .testTag("tasbeeh_counter_button")
                .semantics { contentDescription = countCd }
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        pulse = 0.92f
                        onIncrement()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val c = Offset(r, r)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE7D4A3), Color(0xFFB49756), Color(0xFF6B5324)),
                        center = Offset(r * 0.72f, r * 0.70f),
                        radius = r * 1.4f,
                    ),
                    radius = r,
                    center = c,
                )
                // Lathe concentric brass grooves
                for (ring in 1..6) {
                    drawCircle(
                        color = Color(0xFF5B431A).copy(alpha = 0.34f),
                        radius = r * (0.56f + ring * 0.068f),
                        center = c,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                // Ivory pearl medallion in center
                val innerR = r * 0.50f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFECE6D8), Color(0xFFD5CCB9)),
                        center = Offset(c.x - 4.dp.toPx(), c.y - 4.dp.toPx()),
                        radius = innerR * 1.4f,
                    ),
                    radius = innerR,
                    center = c,
                )
                drawCircle(
                    color = Color(0xFF7D6333),
                    radius = innerR,
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                // Miniature 3D wooden tasbih beads loop inside the center ivory medallion
                val beadRingR = innerR * 0.50f
                val beadCount = 12
                for (i in 0 until beadCount) {
                    val a = (-90.0 + (360.0 / beadCount) * i) * PI / 180.0
                    val bx = c.x + (beadRingR * cos(a)).toFloat()
                    val by = c.y - 1.5.dp.toPx() + (beadRingR * sin(a)).toFloat()
                    drawCircle(
                        color = Color(0xFF7D4322),
                        radius = 2.4.dp.toPx(),
                        center = Offset(bx, by),
                    )
                    drawCircle(
                        color = Color(0xFFE0B48D),
                        radius = 0.9.dp.toPx(),
                        center = Offset(bx - 0.7.dp.toPx(), by - 0.7.dp.toPx()),
                    )
                }
                // Tiny tassel at bottom of mini tasbih
                drawLine(
                    color = Color(0xFF9C552E),
                    start = Offset(c.x, c.y + beadRingR + 1.dp.toPx()),
                    end = Offset(c.x + 3.dp.toPx(), c.y + beadRingR + 7.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Subtle target indicator at bottom lip of wood body
        Text(
            text = "${count}/${target}",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            color = Color(0xFFF3DEC0).copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
        )
    }
}

@Composable
private fun FingerTallyCounter3D(
    model: TasbeehCounterModel,
    count: Int,
    target: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.colors
    val countCd = stringResource(R.string.cd_tasbeeh_button)
    var pulse by remember { mutableFloatStateOf(1f) }
    val btnScale by animateFloatAsState(
        targetValue = pulse,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 620f),
        finishedListener = { pulse = 1f },
        label = "tallyBtnScale",
    )
    val isJewel = model.family == TasbeehModelFamily.CRYSTAL_JEWEL

    Box(
        modifier = modifier.size(width = 232.dp, height = 318.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Clear translucent finger strap extending top & bottom
            val strapW = w * 0.28f
            val strapLeft = (w - strapW) / 2f
            val strapColor = if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFDCE4EA).copy(alpha = 0.65f)
            drawRoundRect(
                color = strapColor,
                topLeft = Offset(strapLeft, 4.dp.toPx()),
                size = Size(strapW, h - 8.dp.toPx()),
                cornerRadius = CornerRadius(strapW / 2f, strapW / 2f),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.48f),
                topLeft = Offset(strapLeft, 4.dp.toPx()),
                size = Size(strapW, h - 8.dp.toPx()),
                cornerRadius = CornerRadius(strapW / 2f, strapW / 2f),
                style = Stroke(width = 1.dp.toPx()),
            )
            // Strap buckle adjustment holes
            listOf(0.06f, 0.11f, 0.89f, 0.94f).forEach { yFrac ->
                drawCircle(
                    color = colors.bgColor.copy(alpha = 0.80f),
                    radius = 3.2.dp.toPx(),
                    center = Offset(w / 2f, h * yFrac),
                )
            }

            // Contoured hourglass tally body
            val bodyPath = createErgonomicBodyPath(w, h, topPad = 42.dp.toPx(), bottomPad = 42.dp.toPx())
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.17f, h * 0.16f),
                size = Size(w * 0.70f, h * 0.72f),
                cornerRadius = CornerRadius(58.dp.toPx(), 58.dp.toPx()),
            )
            drawPath(
                path = bodyPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        lerp(model.primaryColor, Color.White, 0.24f),
                        model.primaryColor,
                        model.secondaryColor,
                    ),
                    start = Offset(w * 0.2f, h * 0.14f),
                    end = Offset(w * 0.85f, h * 0.86f),
                ),
            )

            if (isJewel) {
                drawRhinestoneGems(
                    w = w,
                    h = h,
                    topPad = 42.dp.toPx(),
                    bottomPad = 42.dp.toPx(),
                    gemBase = model.primaryColor,
                    gemAccent = model.accentColor,
                    diamondCrown = model.hasDiamondCrown,
                )
            } else {
                // Glossy 3D molded highlight rim
                drawPath(
                    path = bodyPath,
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.72f),
                            0.42f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.42f),
                        ),
                        start = Offset(w * 0.15f, h * 0.14f),
                        end = Offset(w * 0.85f, h * 0.86f),
                    ),
                    style = Stroke(width = 2.6.dp.toPx()),
                )
            }

            // Dark molded "TALLY COUNTER" top bezel
            val bezelW = w * 0.56f
            val bezelH = h * 0.245f
            val bezelLeft = (w - bezelW) / 2f
            val bezelTop = h * 0.225f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF23262A), Color(0xFF0E1012)),
                ),
                topLeft = Offset(bezelLeft, bezelTop),
                size = Size(bezelW, bezelH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.25f),
                topLeft = Offset(bezelLeft, bezelTop),
                size = Size(bezelW, bezelH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Top bezel text + olive LCD + COUNT/RESET captions
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 74.dp)
                .width(122.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "TALLY COUNTER",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 6.5.sp,
                letterSpacing = 1.sp,
                color = Color.White.copy(alpha = 0.85f),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFBFC8B5))
                    .border(1.2.dp, Color(0xFF42483E), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    fontFamily = DigitalFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = Color(0xFF141B15),
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "COUNT",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 6.5.sp,
                    color = Color.White.copy(alpha = 0.80f),
                )
                Text(
                    text = "RESET",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 6.5.sp,
                    color = Color.White.copy(alpha = 0.80f),
                )
            }
        }

        // Small chrome RESET dome button (right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 158.dp, end = 52.dp)
                .minimumInteractiveComponentSize()
                .size(20.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFB5BDC4), Color(0xFF5D646B)),
                        center = Offset(7f, 7f),
                    ),
                )
                .border(1.2.dp, Color(0xFF2B2F33), CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = false, radius = 20.dp),
                    onClick = onReset,
                ),
        )

        // Large chrome dome main COUNT button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 172.dp)
                .size(64.dp)
                .scale(btnScale)
                .testTag("tasbeeh_counter_button")
                .semantics { contentDescription = countCd }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFD6DDE3),
                            Color(0xFF7D858E),
                            Color(0xFF4B5158),
                        ),
                        center = Offset(42f, 36f),
                    ),
                )
                .border(2.5.dp, Color(0xFF282C30), CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        pulse = 0.90f
                        onIncrement()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
                            center = Offset(18f, 14f),
                        ),
                    ),
            )
        }

        Text(
            text = "${count}/${target}",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 9.5.sp,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp),
        )
    }
}

@Composable
private fun TasbihWandCounter3D(
    model: TasbeehCounterModel,
    count: Int,
    target: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countCd = stringResource(R.string.cd_tasbeeh_button)
    var ledLit by remember { mutableStateOf(false) }
    var pulse by remember { mutableFloatStateOf(1f) }
    val beadShift by animateFloatAsState(
        targetValue = if (pulse < 1f) 5f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 550f),
        finishedListener = { pulse = 1f },
        label = "wandBeadShift",
    )

    Box(
        modifier = modifier.size(width = 186.dp, height = 344.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Handheld sculpted wand body + dark SXH5136 bezel + golden collar + crimson silk tassel
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Top lanyard loop
            drawCircle(
                color = model.secondaryColor,
                radius = 6.dp.toPx(),
                center = Offset(cx, 8.dp.toPx()),
                style = Stroke(width = 2.6.dp.toPx()),
            )

            // Wand silhouette from top oval head tapering down to smooth stick bottom
            val wandTop = 10.dp.toPx()
            val wandBot = h * 0.72f
            val wandPath = Path().apply {
                moveTo(cx - 34.dp.toPx(), wandTop + 16.dp.toPx())
                cubicTo(cx - 32.dp.toPx(), wandTop, cx + 32.dp.toPx(), wandTop, cx + 34.dp.toPx(), wandTop + 16.dp.toPx())
                cubicTo(cx + 42.dp.toPx(), wandTop + 44.dp.toPx(), cx + 34.dp.toPx(), wandTop + 76.dp.toPx(), cx + 26.dp.toPx(), wandTop + 100.dp.toPx())
                cubicTo(cx + 25.dp.toPx(), wandTop + 130.dp.toPx(), cx + 24.dp.toPx(), wandBot - 20.dp.toPx(), cx + 17.dp.toPx(), wandBot)
                cubicTo(cx + 10.dp.toPx(), wandBot + 10.dp.toPx(), cx - 10.dp.toPx(), wandBot + 10.dp.toPx(), cx - 17.dp.toPx(), wandBot)
                cubicTo(cx - 24.dp.toPx(), wandBot - 20.dp.toPx(), cx - 25.dp.toPx(), wandTop + 130.dp.toPx(), cx - 26.dp.toPx(), wandTop + 100.dp.toPx())
                cubicTo(cx - 34.dp.toPx(), wandTop + 76.dp.toPx(), cx - 42.dp.toPx(), wandTop + 44.dp.toPx(), cx - 34.dp.toPx(), wandTop + 16.dp.toPx())
                close()
            }

            // Soft ground shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.22f),
                topLeft = Offset(cx - 34.dp.toPx(), wandTop + 6.dp.toPx()),
                size = Size(72.dp.toPx(), wandBot - wandTop),
                cornerRadius = CornerRadius(34.dp.toPx(), 34.dp.toPx()),
            )

            drawPath(
                path = wandPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        lerp(model.primaryColor, Color.White, 0.20f),
                        model.primaryColor,
                        model.secondaryColor,
                    ),
                    startX = cx - 40.dp.toPx(),
                    endX = cx + 40.dp.toPx(),
                ),
            )

            // Wood grain or Carrara marble veins
            for (i in 0..5) {
                val xOff = (-22 + i * 9).dp.toPx()
                val veinPath = Path().apply {
                    moveTo(cx + xOff, wandTop + 14.dp.toPx())
                    cubicTo(
                        cx + xOff + 6.dp.toPx(), (wandTop + wandBot) * 0.45f,
                        cx + xOff - 6.dp.toPx(), (wandTop + wandBot) * 0.72f,
                        cx + xOff * 0.55f, wandBot - 8.dp.toPx(),
                    )
                }
                val veinColor = if (model.hasMarbleVeins) {
                    Color(0xFF9C9692).copy(alpha = 0.42f)
                } else {
                    model.secondaryColor.copy(alpha = 0.32f)
                }
                drawPath(veinPath, color = veinColor, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))
            }

            drawPath(
                path = wandPath,
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = 0.50f),
                        0.5f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.38f),
                    ),
                    start = Offset(cx - 40.dp.toPx(), wandTop),
                    end = Offset(cx + 40.dp.toPx(), wandBot),
                ),
                style = Stroke(width = 2.dp.toPx()),
            )

            // Top oval dark LCD bezel ("SXH5136")
            drawOval(
                brush = Brush.verticalGradient(colors = listOf(Color(0xFF232528), Color(0xFF0A0B0D))),
                topLeft = Offset(cx - 30.dp.toPx(), wandTop + 10.dp.toPx()),
                size = Size(60.dp.toPx(), 72.dp.toPx()),
            )

            // Recessed central channel holding the 3 rolling tasbih beads
            val channelTop = wandTop + 94.dp.toPx()
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.25f),
                topLeft = Offset(cx - 12.dp.toPx(), channelTop),
                size = Size(24.dp.toPx(), 64.dp.toPx()),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            )

            // 3 glossy 3D rolling bead spheres inside the channel (animate smoothly on count!)
            val beadBaseColor = if (model.hasMarbleVeins) Color(0xFFE7E3DF) else model.accentColor
            val beadDarkColor = if (model.hasMarbleVeins) Color(0xFFB3ACA6) else model.secondaryColor
            for (b in 0..2) {
                val by = channelTop + 13.dp.toPx() + b * 19.dp.toPx() + beadShift.dp.toPx() * (if (b == 1) 0.55f else 0.30f)
                val br = if (b == 1) 11.dp.toPx() else 9.2.dp.toPx()
                drawCircle(
                    color = Color.Black.copy(alpha = 0.28f),
                    radius = br,
                    center = Offset(cx + 1.5.dp.toPx(), by + 2.dp.toPx()),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            lerp(beadBaseColor, Color.White, 0.55f),
                            beadBaseColor,
                            beadDarkColor,
                        ),
                        center = Offset(cx - br * 0.32f, by - br * 0.32f),
                        radius = br * 1.45f,
                    ),
                    radius = br,
                    center = Offset(cx, by),
                )
            }

            // Golden-banded crimson red silk tassel hanging from bottom
            val cordTop = wandBot + 6.dp.toPx()
            drawLine(
                color = Color(0xFFC81A1A),
                start = Offset(cx, cordTop),
                end = Offset(cx, cordTop + 20.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // Tassel knot + gold ring collar
            val knotY = cordTop + 24.dp.toPx()
            drawCircle(Color(0xFFB91212), radius = 6.5.dp.toPx(), center = Offset(cx, knotY))
            drawRoundRect(
                color = Color(0xFFE4BF46),
                topLeft = Offset(cx - 5.5.dp.toPx(), knotY + 5.dp.toPx()),
                size = Size(11.dp.toPx(), 4.5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
            // Silk tassel strands
            val silkTop = knotY + 9.dp.toPx()
            val silkBot = h - 4.dp.toPx()
            for (s in -6..6) {
                val frac = s / 6f
                drawLine(
                    color = if (s % 2 == 0) Color(0xFFD61919) else Color(0xFFA80D0D),
                    start = Offset(cx + frac * 4.dp.toPx(), silkTop),
                    end = Offset(cx + frac * 11.dp.toPx(), silkBot),
                    strokeWidth = 1.9.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Top oval screen content ("SXH5136", LCD count, micro RESET & LED buttons)
        Column(
            modifier = Modifier
                .padding(top = 24.dp)
                .width(54.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "SXH5136",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 5.5.sp,
                letterSpacing = 0.5.sp,
                color = Color.White.copy(alpha = 0.78f),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (ledLit) Color(0xFF9DF2A5) else Color(0xFFB5BEB0),
                    )
                    .border(1.dp, Color(0xFF474C45), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    fontFamily = DigitalFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color(0xFF141C14),
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(model.accentColor)
                        .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 14.dp),
                            onClick = onReset,
                        ),
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (ledLit) Color(0xFF56E27E) else model.accentColor)
                        .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 14.dp),
                            onClick = { ledLit = !ledLit },
                        ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "RST",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 5.5.sp,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Text(
                    text = stringResource(R.string.tasbeeh_led_label),
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 5.5.sp,
                    color = if (ledLit) Color(0xFF7CF59D) else Color.White.copy(alpha = 0.72f),
                )
            }
        }

        // Tactile rolling-bead touch zone covering the 3 rolling beads in center
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 100.dp)
                .size(width = 74.dp, height = 84.dp)
                .testTag("tasbeeh_counter_button")
                .semantics { contentDescription = countCd }
                .clip(RoundedCornerShape(36.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        pulse = 0.85f
                        onIncrement()
                    },
                ),
        )

        // Active count/target indicator on lower stick shaft
        Text(
            text = "${count}/${target}",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 9.5.sp,
            color = if (model.hasMarbleVeins) Color(0xFF3E3A36) else Color.White.copy(alpha = 0.84f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 216.dp),
        )
    }
}

private fun createErgonomicBodyPath(
    w: Float,
    h: Float,
    topPad: Float,
    bottomPad: Float,
): Path {
    val usableH = h - topPad - bottomPad
    val cx = w / 2f
    val topY = topPad
    val botY = h - bottomPad
    val topHalfW = w * 0.37f
    val waistHalfW = w * 0.305f
    val botHalfW = w * 0.345f
    return Path().apply {
        moveTo(cx, topY)
        cubicTo(
            cx + topHalfW * 0.78f, topY,
            cx + topHalfW * 1.15f, topY + usableH * 0.16f,
            cx + topHalfW, topY + usableH * 0.34f,
        )
        cubicTo(
            cx + waistHalfW, topY + usableH * 0.50f,
            cx + waistHalfW * 0.98f, topY + usableH * 0.62f,
            cx + botHalfW, topY + usableH * 0.78f,
        )
        cubicTo(
            cx + botHalfW * 0.95f, botY - usableH * 0.04f,
            cx + botHalfW * 0.45f, botY,
            cx, botY,
        )
        cubicTo(
            cx - botHalfW * 0.45f, botY,
            cx - botHalfW * 0.95f, botY - usableH * 0.04f,
            cx - botHalfW, topY + usableH * 0.78f,
        )
        cubicTo(
            cx - waistHalfW * 0.98f, topY + usableH * 0.62f,
            cx - waistHalfW, topY + usableH * 0.50f,
            cx - topHalfW, topY + usableH * 0.34f,
        )
        cubicTo(
            cx - topHalfW * 1.15f, topY + usableH * 0.16f,
            cx - topHalfW * 0.78f, topY,
            cx, topY,
        )
        close()
    }
}

private fun DrawScope.drawRhinestoneGems(
    w: Float,
    h: Float,
    topPad: Float,
    bottomPad: Float,
    gemBase: Color,
    gemAccent: Color,
    diamondCrown: Boolean,
) {
    val usableH = h - topPad - bottomPad
    val cx = w / 2f
    val gemR = 4.6.dp.toPx()

    fun drawGem(x: Float, y: Float, isWhiteGem: Boolean) {
        val main = if (isWhiteGem) Color(0xFFE7ECF2) else lerp(gemBase, gemAccent, 0.35f)
        val dark = if (isWhiteGem) Color(0xFF9AA4AF) else lerp(gemBase, Color.Black, 0.45f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, main, dark),
                center = Offset(x - gemR * 0.3f, y - gemR * 0.3f),
                radius = gemR * 1.3f,
            ),
            radius = gemR,
            center = Offset(x, y),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = gemR * 0.28f,
            center = Offset(x - gemR * 0.32f, y - gemR * 0.32f),
        )
    }

    // Perimeter bezel gems following the contoured silhouette
    val rows = listOf(
        0.05f to 0.24f,
        0.10f to 0.33f,
        0.18f to 0.365f,
        0.27f to 0.365f,
        0.36f to 0.335f,
        0.46f to 0.295f,
        0.56f to 0.295f,
        0.66f to 0.320f,
        0.76f to 0.325f,
        0.85f to 0.285f,
        0.92f to 0.205f,
    )
    rows.forEachIndexed { idx, (yFrac, xSpanFrac) ->
        val y = topPad + usableH * yFrac
        val span = w * xSpanFrac
        val isWhite = diamondCrown && idx <= 3
        drawGem(cx - span, y, isWhite)
        drawGem(cx + span, y, isWhite)
        if (idx == 0) {
            drawGem(cx - span * 0.48f, y - 2.dp.toPx(), isWhite)
            drawGem(cx, y - 3.dp.toPx(), isWhite)
            drawGem(cx + span * 0.48f, y - 2.dp.toPx(), isWhite)
        }
        if (idx >= 8) {
            drawGem(cx - span * 0.46f, y + 1.dp.toPx(), false)
            if (idx == 10) drawGem(cx, y + 3.dp.toPx(), false)
            drawGem(cx + span * 0.46f, y + 1.dp.toPx(), false)
        }
    }
    // Side vertical accent gems framing the lower half
    listOf(0.58f, 0.68f, 0.78f).forEach { yFrac ->
        val y = topPad + usableH * yFrac
        drawGem(cx - w * 0.23f, y, false)
        drawGem(cx + w * 0.23f, y, false)
    }
}
