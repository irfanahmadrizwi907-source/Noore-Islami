package com.example.namaz

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily

/*
 * Namaz screen ke andar styled text + vector-illustration guide:
 * - Language switcher: Urdu (اردو) | Hindi (हिन्दी) | Roman Urdu
 * - Sunnatein (color-coded rakat breakdown cards)
 * - "Namaz Ka Tarika" full poster recreated in pure Compose (no JPG / PDF!)
 *   with hanging lanterns, corner arabesques, Quranic ayah, Niyat banner,
 *   12 prayer posture cards, Arkan, Hidayat, and mosque silhouette footer.
 * - Jumu'ah preparation banners + disclaimer footer.
 */

@Composable
fun NamazGuide(
    modifier: Modifier = Modifier,
    card: Color = NoorThemeValues.tokens.colors.cardColor,
    ink: Color = NoorThemeValues.tokens.colors.inkColor,
    accent: Color = NoorThemeValues.tokens.colors.accColor,
    arabicFont: FontFamily = ArabicQuranFontFamily,
) {
    var lang by rememberSaveable { mutableStateOf(GuideLanguage.URDU) }
    val bodyFont = if (lang == GuideLanguage.URDU) NastaliqFontFamily else NunitoFontFamily
    val direction = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Language selector bar (always LTR so chip order stays consistent)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            GuideLanguageBar(selected = lang, onSelect = { lang = it })
        }

        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                HeaderBanner(lang, bodyFont)

                SectionHeader(NamazCopy.sunnatHeader.get(lang), accent, bodyFont, lang)
                SUNNAT_ROWS.forEach { PrayerSunnatCard(it, lang, bodyFont, card) }

                // Full "Namaz Ka Tarika" Poster matching the reference image (pure Compose!)
                NamazKaTarikaPoster(
                    lang = lang,
                    bodyFont = bodyFont,
                    card = card,
                    ink = ink,
                    accent = accent,
                    arabicFont = arabicFont,
                )

                SectionHeader(NamazCopy.jumuahHeader.get(lang), accent, bodyFont, lang)
                JUMUAH_TIPS.forEachIndexed { i, t -> TipBanner(i + 1, t, lang, bodyFont) }

                FooterNote(lang, bodyFont, ink)
            }
        }
    }
}

@Composable
private fun GuideLanguageBar(selected: GuideLanguage, onSelect: (GuideLanguage) -> Unit) {
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.cardColor)
            .border(1.2.dp, colors.goldColor.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GuideLanguage.entries.forEach { option ->
            val isActive = option == selected
            val bg by animateColorAsState(
                targetValue = if (isActive) colors.accColor else Color.Transparent,
                animationSpec = spring(),
                label = "guide_lang_bg",
            )
            val fg by animateColorAsState(
                targetValue = if (isActive) onAcc else colors.inkColor,
                animationSpec = spring(),
                label = "guide_lang_fg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag(option.testTag)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(
                        width = if (isActive) 1.dp else 0.dp,
                        color = if (isActive) colors.accColor else Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = { onSelect(option) },
                    )
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.label,
                    fontFamily = if (option == GuideLanguage.URDU) NastaliqFontFamily else NunitoFontFamily,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = if (option == GuideLanguage.URDU) 14.sp else 12.5.sp,
                    lineHeight = if (option == GuideLanguage.URDU) 22.sp else 16.sp,
                    color = fg,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun HeaderBanner(lang: GuideLanguage, bodyFont: FontFamily) {
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.verticalGradient(listOf(colors.accColor, lerp(colors.accColor, colors.inkColor, 0.25f))))
            .border(1.5.dp, colors.goldColor, RoundedCornerShape(26.dp))
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🕌", fontSize = 32.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = NamazCopy.headerTitle.get(lang),
            color = onAcc,
            fontFamily = bodyFont,
            fontSize = if (lang == GuideLanguage.URDU) 24.sp else 21.sp,
            lineHeight = if (lang == GuideLanguage.URDU) 42.sp else 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = NamazCopy.headerSub.get(lang),
            color = onAcc.copy(alpha = 0.85f),
            fontFamily = bodyFont,
            fontSize = if (lang == GuideLanguage.URDU) 14.sp else 12.5.sp,
            lineHeight = if (lang == GuideLanguage.URDU) 26.sp else 18.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Pure Jetpack Compose recreation of the user's "Namaz Padhne Ka Tarika" poster.
 */
@Composable
private fun NamazKaTarikaPoster(
    lang: GuideLanguage,
    bodyFont: FontFamily,
    card: Color,
    ink: Color,
    accent: Color,
    arabicFont: FontFamily,
) {
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    val accDeep = lerp(colors.accColor, colors.inkColor, 0.20f)
    val posterShape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(posterShape)
            .background(Brush.verticalGradient(listOf(colors.bgColor, colors.cardColor, colors.bgColor)))
            .border(2.dp, colors.goldColor, posterShape),
    ) {
        // Decorative top-left & top-right arabesque corners + hanging golden lanterns
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CornerArabesque(
                    mirrorX = false,
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.TopStart),
                )
                CornerArabesque(
                    mirrorX = true,
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.TopEnd),
                )
                HangingLantern(
                    modifier = Modifier
                        .padding(start = 26.dp)
                        .size(width = 34.dp, height = 74.dp)
                        .align(Alignment.TopStart),
                )
                HangingLantern(
                    modifier = Modifier
                        .padding(end = 26.dp)
                        .size(width = 34.dp, height = 74.dp)
                        .align(Alignment.TopEnd),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(14.dp))

            // Main Poster Headline
            Text(
                text = NamazCopy.posterTitle.get(lang),
                color = colors.inkColor,
                fontFamily = bodyFont,
                fontSize = if (lang == GuideLanguage.URDU) 27.sp else 22.sp,
                lineHeight = if (lang == GuideLanguage.URDU) 48.sp else 30.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 42.dp),
            )

            // Deep emerald subtitle pill ribbon
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(accDeep, colors.accColor, accDeep)))
                    .border(1.2.dp, colors.goldColor, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = NamazCopy.posterSub.get(lang),
                    color = onAcc,
                    fontFamily = bodyFont,
                    fontSize = if (lang == GuideLanguage.URDU) 13.5.sp else 11.5.sp,
                    lineHeight = if (lang == GuideLanguage.URDU) 24.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }

            // Quranic Ayah (An-Nisa: 103)
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
                    color = ink,
                    fontFamily = arabicFont,
                    fontSize = 19.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                )
                Text(
                    text = NamazCopy.ayahRef.get(lang),
                    color = colors.accColor,
                    fontFamily = bodyFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (lang != GuideLanguage.URDU) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = NamazCopy.ayahMeaning.get(lang),
                        color = ink.copy(alpha = 0.85f),
                        fontFamily = bodyFont,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Niyat ornamental ribbon banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(listOf(lerp(colors.cardColor, colors.goldColor, 0.14f), colors.cardColor)),
                    )
                    .border(1.2.dp, colors.goldColor, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.accColor)
                        .border(1.dp, colors.goldColor, RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = NamazCopy.niyatLabel.get(lang),
                        color = onAcc,
                        fontFamily = bodyFont,
                        fontSize = if (lang == GuideLanguage.URDU) 15.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = NamazCopy.niyatBody.get(lang),
                    color = ink,
                    fontFamily = bodyFont,
                    fontSize = if (lang == GuideLanguage.URDU) 14.5.sp else 12.5.sp,
                    lineHeight = if (lang == GuideLanguage.URDU) 28.sp else 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }

            // 12-Step Namaz Ka Tarika Grid with posture vector illustrations
            NamazTarikaGrid(
                lang = lang,
                bodyFont = bodyFont,
                card = card,
                ink = ink,
                accent = accent,
                arabicFont = arabicFont,
            )

            // Bottom Poster Footer: Arkan & Hidayat side-by-side (or stacked on very narrow widths)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wideFooter = maxWidth >= 340.dp
                if (wideFooter) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ArkanFooterBox(lang, bodyFont, ink, Modifier.weight(1.05f).fillMaxHeight())
                        HidayatFooterBox(lang, bodyFont, ink, Modifier.weight(0.95f).fillMaxHeight())
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ArkanFooterBox(lang, bodyFont, ink, Modifier.fillMaxWidth())
                        HidayatFooterBox(lang, bodyFont, ink, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun NamazTarikaGrid(
    lang: GuideLanguage,
    bodyFont: FontFamily,
    card: Color,
    ink: Color,
    accent: Color,
    arabicFont: FontFamily,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GRID_ROWS.forEach { row ->
            if (row.size == 1 && row[0].wide) {
                PosterStepCard(
                    s = row[0],
                    lang = lang,
                    bodyFont = bodyFont,
                    modifier = Modifier.fillMaxWidth(),
                    card = card,
                    ink = ink,
                    accent = accent,
                    arabicFont = arabicFont,
                    wide = true,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { s ->
                        PosterStepCard(
                            s = s,
                            lang = lang,
                            bodyFont = bodyFont,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            card = card,
                            ink = ink,
                            accent = accent,
                            arabicFont = arabicFont,
                            wide = false,
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PosterStepCard(
    s: NamazStep,
    lang: GuideLanguage,
    bodyFont: FontFamily,
    modifier: Modifier,
    card: Color,
    ink: Color,
    accent: Color,
    arabicFont: FontFamily,
    wide: Boolean,
) {
    val colors = NoorThemeValues.tokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(card)
            .border(1.dp, colors.goldColor.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header Row: Octagonal Number Badge + Step Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OctagonalBadge(no = s.no, size = 30.dp)
            Text(
                text = s.title.get(lang),
                color = accent,
                fontFamily = bodyFont,
                fontSize = if (lang == GuideLanguage.URDU) 13.5.sp else 11.5.sp,
                lineHeight = if (lang == GuideLanguage.URDU) 24.sp else 15.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(6.dp))

        // Crisp Vector Prayer Posture Figure on Emerald & Gold Prayer Mat
        if (wide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PrayerPostureIllustration(
                    posture = s.posture,
                    modifier = Modifier.size(width = 86.dp, height = 90.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (s.arabic.isNotBlank()) {
                        Text(
                            text = s.arabic,
                            color = ink,
                            fontFamily = arabicFont,
                            fontSize = 16.5.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            style = TextStyle(textDirection = TextDirection.Rtl),
                        )
                    }
                    val translit = when (lang) {
                        GuideLanguage.HINDI -> s.translitHi
                        GuideLanguage.ROMAN -> s.translitRo
                        GuideLanguage.URDU -> ""
                    }
                    if (translit.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = translit,
                            color = colors.accColor,
                            fontFamily = NunitoFontFamily,
                            fontSize = 11.5.sp,
                            lineHeight = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            if (s.arabic.isNotBlank()) {
                Text(
                    text = s.arabic,
                    color = ink,
                    fontFamily = arabicFont,
                    fontSize = 14.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                )
            }
            val translit = when (lang) {
                GuideLanguage.HINDI -> s.translitHi
                GuideLanguage.ROMAN -> s.translitRo
                GuideLanguage.URDU -> ""
            }
            if (translit.isNotBlank()) {
                Text(
                    text = translit,
                    color = colors.accColor,
                    fontFamily = NunitoFontFamily,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(4.dp))
            PrayerPostureIllustration(
                posture = s.posture,
                modifier = Modifier.size(width = 96.dp, height = 84.dp),
            )
        }

        Spacer(Modifier.height(6.dp))

        // Concise Step Instruction
        Text(
            text = s.detail.get(lang),
            color = ink,
            fontFamily = bodyFont,
            fontSize = if (lang == GuideLanguage.URDU) 12.sp else 11.sp,
            lineHeight = if (lang == GuideLanguage.URDU) 22.sp else 15.5.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ArkanFooterBox(
    lang: GuideLanguage,
    bodyFont: FontFamily,
    ink: Color,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    val onGold = MaterialTheme.colorScheme.onSecondary
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(listOf(lerp(colors.cardColor, colors.goldColor, 0.14f), colors.cardColor)),
            )
            .border(1.2.dp, colors.goldColor, RoundedCornerShape(16.dp)),
    ) {
        MosqueFooterSilhouette(
            modifier = Modifier
                .size(width = 88.dp, height = 62.dp)
                .align(Alignment.BottomStart),
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.accColor)
                    .padding(horizontal = 14.dp, vertical = 4.dp),
            ) {
                Text(
                    text = NamazCopy.arkanHeader.get(lang),
                    color = onAcc,
                    fontFamily = bodyFont,
                    fontSize = if (lang == GuideLanguage.URDU) 13.sp else 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            ARKAN.forEachIndexed { idx, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.goldColor)
                            .border(1.dp, colors.inkColor.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${idx + 1}", color = onGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        text = item.get(lang),
                        color = ink,
                        fontFamily = bodyFont,
                        fontSize = if (lang == GuideLanguage.URDU) 11.5.sp else 10.5.sp,
                        lineHeight = if (lang == GuideLanguage.URDU) 20.sp else 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HidayatFooterBox(
    lang: GuideLanguage,
    bodyFont: FontFamily,
    ink: Color,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    val onGold = MaterialTheme.colorScheme.onSecondary
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(listOf(lerp(colors.cardColor, colors.goldColor, 0.18f), colors.cardColor)),
            )
            .border(1.2.dp, colors.goldColor, RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.goldColor)
                    .border(1.dp, colors.inkColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
            ) {
                Text(
                    text = NamazCopy.hidayatHeader.get(lang),
                    color = onGold,
                    fontFamily = bodyFont,
                    fontSize = if (lang == GuideLanguage.URDU) 13.sp else 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            HIDAYAT.forEach { tip ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("•", color = colors.accColor, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = tip.get(lang),
                        color = ink,
                        fontFamily = bodyFont,
                        fontSize = if (lang == GuideLanguage.URDU) 11.5.sp else 10.5.sp,
                        lineHeight = if (lang == GuideLanguage.URDU) 21.sp else 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, accent: Color, bodyFont: FontFamily, lang: GuideLanguage) {
    val colors = NoorThemeValues.tokens.colors
    val onGold = MaterialTheme.colorScheme.onSecondary
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(accent))
        Box(
            Modifier
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.goldColor)
                .padding(horizontal = 16.dp, vertical = 7.dp),
        ) {
            Text(
                text = title,
                color = onGold,
                fontFamily = bodyFont,
                fontSize = if (lang == GuideLanguage.URDU) 16.sp else 14.sp,
                lineHeight = if (lang == GuideLanguage.URDU) 28.sp else 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Box(Modifier.weight(1f).height(1.dp).background(accent))
    }
}

@Composable
private fun PrayerSunnatCard(row: SunnatRow, lang: GuideLanguage, bodyFont: FontFamily, card: Color) {
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    val onGold = MaterialTheme.colorScheme.onSecondary
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(card)
            .border(1.dp, colors.goldColor.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .padding(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(colors.accColor, lerp(colors.accColor, colors.inkColor, 0.25f))))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "${row.emoji}  ${row.name.get(lang)}",
                    color = onAcc,
                    fontFamily = bodyFont,
                    fontSize = if (lang == GuideLanguage.URDU) 17.sp else 15.sp,
                    lineHeight = if (lang == GuideLanguage.URDU) 30.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.goldColor)
                    .border(1.5.dp, colors.inkColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "${NamazCopy.totalPrefix.get(lang)} ${row.total}",
                    color = onGold,
                    fontFamily = bodyFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        val indexedParts = row.parts.zip(row.typeKeys)
        indexedParts.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                pair.forEach { (label, type) ->
                    PartChip(label.get(lang), type, bodyFont, lang, Modifier.weight(1f))
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PartChip(
    text: String,
    type: RakatType,
    bodyFont: FontFamily,
    lang: GuideLanguage,
    modifier: Modifier,
) {
    val (bg, fg) = chipColors(type)
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = fg,
            fontFamily = bodyFont,
            fontSize = if (lang == GuideLanguage.URDU) 13.sp else 11.5.sp,
            lineHeight = if (lang == GuideLanguage.URDU) 24.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun chipColors(type: RakatType): Pair<Color, Color> {
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    val onGold = MaterialTheme.colorScheme.onSecondary
    return when (type) {
        RakatType.FARD -> colors.accColor to onAcc
        RakatType.WITR -> Color(0xFF6B3E7A) to Color.White
        RakatType.NAFL -> lerp(colors.cardColor, colors.accColor, 0.20f) to colors.inkColor
        RakatType.SUNNAT_GHAIR -> lerp(colors.cardColor, colors.goldColor, 0.28f) to colors.inkColor
        RakatType.SUNNAT_MUAKKADA -> colors.goldColor to onGold
    }
}

@Composable
private fun TipBanner(number: Int, t: Tip, lang: GuideLanguage, bodyFont: FontFamily) {
    val colors = NoorThemeValues.tokens.colors
    val onAcc = MaterialTheme.colorScheme.onPrimary
    val onGold = MaterialTheme.colorScheme.onSecondary
    val accDeep = lerp(colors.accColor, colors.inkColor, 0.20f)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(accDeep, colors.accColor, accDeep)))
            .border(1.5.dp, colors.goldColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(colors.goldColor)
                .border(2.dp, onAcc.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", color = onGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "${t.emoji}  ${t.title.get(lang)}",
                color = onAcc,
                fontFamily = bodyFont,
                fontSize = if (lang == GuideLanguage.URDU) 16.sp else 14.5.sp,
                lineHeight = if (lang == GuideLanguage.URDU) 28.sp else 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = t.detail.get(lang),
                color = onAcc.copy(alpha = 0.88f),
                fontFamily = bodyFont,
                fontSize = if (lang == GuideLanguage.URDU) 14.sp else 12.5.sp,
                lineHeight = if (lang == GuideLanguage.URDU) 24.sp else 18.sp,
            )
        }
    }
}

@Composable
private fun FooterNote(lang: GuideLanguage, bodyFont: FontFamily, ink: Color) {
    val colors = NoorThemeValues.tokens.colors
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(lerp(colors.cardColor, colors.goldColor, 0.16f))
            .border(1.dp, colors.goldColor, RoundedCornerShape(16.dp))
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = NamazCopy.footerNote.get(lang),
            color = ink,
            fontFamily = bodyFont,
            fontSize = if (lang == GuideLanguage.URDU) 12.5.sp else 11.5.sp,
            lineHeight = if (lang == GuideLanguage.URDU) 22.sp else 17.sp,
            textAlign = TextAlign.Center,
        )
    }
}
