package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily
import kotlinx.coroutines.delay

@Composable
fun DuroodReminderCard(
    modifier: Modifier = Modifier,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var copiedIdx by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(copiedIdx) {
        if (copiedIdx != null) {
            delay(1500L)
            copiedIdx = null
        }
    }

    NoorCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("durood_reminder_card"),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header Row + Expand Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.accColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f))
                        .border(1.2.dp, colors.goldColor.copy(alpha = 0.72f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = colors.goldColor,
                        modifier = Modifier.size(19.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Durood Reminder · درود ریمائنڈر",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        color = colors.inkColor,
                    )
                    Text(
                        text = "درود پاک کی فضیلت، مسنون ادعیہ اور برکات",
                        fontFamily = NastaliqFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.mutColor,
                    )
                }

                Row(
                    modifier = Modifier
                        .testTag("durood_reminder_toggle")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.bgColor.copy(alpha = 0.65f))
                        .border(
                            width = 1.dp,
                            color = colors.goldColor.copy(alpha = if (expanded) 0.75f else 0.35f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = { expanded = !expanded },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (expanded) "بند کریں" + " ✕" else "پڑھیں 📖",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.accColor,
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = colors.accColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Always visible quick highlight quote
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.cardColor.copy(alpha = 0.7f))
                    .border(1.dp, colors.goldColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "إِنَّ اللّٰهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ ۚ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا",
                            fontFamily = ArabicQuranFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 25.sp,
                            color = colors.accColor,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text(
                        text = "“بے شک اللہ اور اس کے فرشتے نبی پر درود بھیجتے ہیں۔ اے ایمان والو! تم بھی ان پر درود اور خوب سلام بھیجو۔” (الاحزاب: 56)",
                        fontFamily = NastaliqFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = colors.mutColor,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Expandable full content matching Durood_Reminder.html reference
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    HorizontalDivider(color = colors.dividerColor, thickness = 1.dp)

                    // 1. Durood Ibrahim
                    DuroodReminderSectionBlock(
                        title = "درودِ ابراہیمی",
                        arabicLines = listOf(
                            "اللّٰهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَىٰ إِبْرَاهِيمَ وَعَلَىٰ آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
                            "اللّٰهُمَّ بَارِكْ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَىٰ إِبْرَاهِيمَ وَعَلَىٰ آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ"
                        ),
                        index = 1,
                        copiedIdx = copiedIdx,
                        onCopy = { text, idx ->
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Durood Shareef", text))
                            copiedIdx = idx
                        },
                    )

                    // 2. Anxiety relief & sin forgiveness (Tirmidhi 2457)
                    DuroodReminderInfoBlock(
                        title = "پریشانیاں دور اور گناہ معاف",
                        text = "حضرت اُبی بن کعب رضی اللہ عنہ نے عرض کیا: یا رسول اللہ ﷺ! کیا میں اپنا سارا وقت درود پڑھنے کے لیے مقرر کر دوں؟ آپ ﷺ نے فرمایا: تب تمہاری فکریں دور کر دی جائیں گی اور تمہارے گناہ معاف کر دیے جائیں گے۔",
                        arabicHighlight = "إِذًا تُكْفَى هَمَّكَ وَيُغْفَرُ لَكَ ذَنْبُكَ",
                        reference = "(جامع ترمذی: 2457)",
                        index = 2,
                        copiedIdx = copiedIdx,
                        onCopy = { text, idx ->
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Durood Reminder", text))
                            copiedIdx = idx
                        },
                    )

                    // 3. Proximity on Day of Judgment (Tirmidhi 484)
                    DuroodReminderInfoBlock(
                        title = "قیامت کے دن قربِ مصطفیٰ ﷺ",
                        text = "نبی کریم ﷺ نے فرمایا: قیامت کے دن لوگوں میں مجھ سے سب سے زیادہ قریب وہ ہوگا جو مجھ پر سب سے زیادہ درود بھیجتا ہوگا۔",
                        reference = "(جامع ترمذی: 484)",
                        index = 3,
                        copiedIdx = copiedIdx,
                        onCopy = { text, idx ->
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Durood Reminder", text))
                            copiedIdx = idx
                        },
                    )

                    // 4. Acceptance of Dua (Tirmidhi 3477)
                    DuroodReminderInfoBlock(
                        title = "درود پڑھنے سے دعا کی قبولیت",
                        text = "نبی کریم ﷺ نے فرمایا کہ دعا سے پہلے اللہ کی حمد اور نبی ﷺ پر درود پڑھو، پھر دعا کرو۔ جو بھی درودِ پاک آپ کو آسان لگے، محبت اور ادب کے ساتھ پڑھتے رہیں۔",
                        reference = "(جامع ترمذی: 3477)",
                        index = 4,
                        copiedIdx = copiedIdx,
                        onCopy = { text, idx ->
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Durood Reminder", text))
                            copiedIdx = idx
                        },
                    )

                    // Closing Note
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accColor)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "درودِ پاک محبتِ مصطفیٰ ﷺ کا خوبصورت اظہار ہے • نورِ اسلام لائبریری",
                            fontFamily = NastaliqFontFamily,
                            fontSize = 12.5.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DuroodReminderSectionBlock(
    title: String,
    arabicLines: List<String>,
    index: Int,
    copiedIdx: Int?,
    onCopy: (String, Int) -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val isCopied = copiedIdx == index

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.bgColor.copy(alpha = 0.5f))
            .border(1.dp, colors.dividerColor, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.accColor,
                )

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCopied) colors.accColor else colors.cardColor)
                        .border(1.dp, if (isCopied) colors.accColor else colors.goldColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable {
                            val fullText = "$title:\n" + arabicLines.joinToString("\n")
                            onCopy(fullText, index)
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (isCopied) Color.White else colors.accColor,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = if (isCopied) "کاپی ہوگیا ✓" else "کاپی",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isCopied) Color.White else colors.accColor,
                    )
                }
            }

            arabicLines.forEach { line ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = line,
                        fontFamily = ArabicQuranFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = colors.inkColor,
                        textAlign = TextAlign.Right,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.cardColor, RoundedCornerShape(10.dp))
                            .border(1.dp, colors.dividerColor, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DuroodReminderInfoBlock(
    title: String,
    text: String,
    arabicHighlight: String? = null,
    reference: String,
    index: Int,
    copiedIdx: Int?,
    onCopy: (String, Int) -> Unit,
) {
    val tokens = NoorThemeValues.tokens
    val colors = tokens.colors
    val isCopied = copiedIdx == index

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.bgColor.copy(alpha = 0.5f))
            .border(1.dp, colors.dividerColor, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontFamily = NastaliqFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.accColor,
                )

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCopied) colors.accColor else colors.cardColor)
                        .border(1.dp, if (isCopied) colors.accColor else colors.goldColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable {
                            val fullText = buildString {
                                appendLine("$title:")
                                appendLine(text)
                                arabicHighlight?.let { appendLine(it) }
                                appendLine(reference)
                            }
                            onCopy(fullText.trim(), index)
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (isCopied) Color.White else colors.accColor,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = if (isCopied) "کاپی ہوگیا ✓" else "کاپی",
                        fontFamily = NastaliqFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isCopied) Color.White else colors.accColor,
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = text,
                    fontFamily = NastaliqFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            arabicHighlight?.let { arabic ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = arabic,
                        fontFamily = ArabicQuranFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 27.sp,
                        color = colors.accColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.cardColor, RoundedCornerShape(10.dp))
                            .border(1.dp, colors.goldColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                    )
                }
            }

            Text(
                text = reference,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = colors.mutColor,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
