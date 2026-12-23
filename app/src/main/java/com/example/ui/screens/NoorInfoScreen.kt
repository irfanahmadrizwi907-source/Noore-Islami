package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalizedLabels
import com.example.ui.components.NoorBackButton
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorDivider
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NoorThemeValues
import com.example.ui.theme.NunitoFontFamily

private const val INSTAGRAM_PROFILE_URL = "https://www.instagram.com/_irfanrazaalqadri/"
private const val INSTAGRAM_HANDLE = "@_IRFANRAZAALQADRI"

@Composable
fun NoorInfoScreen(
    labels: LocalizedLabels,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val colors = NoorThemeValues.colors
    val context = LocalContext.current

    fun openInstagram() {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(INSTAGRAM_PROFILE_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, INSTAGRAM_HANDLE, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("noor_info_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NoorBackButton(label = labels.back, onClick = onBack)

        Text(
            text = "NOOR-E-ISLAM Info",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = colors.inkColor,
        )

        // Hero About Card
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.5.dp, colors.accColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = "NOOR-E-ISLAM Launcher icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "NOOR-E-ISLAM Launcher",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = colors.inkColor,
                        textAlign = TextAlign.Center,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "نورِ اسلام",
                            fontFamily = NastaliqFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 38.sp,
                            color = colors.accColor,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text(
                        text = "A Beautiful Islamic Digital Experience",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.goldColor,
                        textAlign = TextAlign.Center,
                    )
                }

                NoorDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "NOOR-E-ISLAM Launcher is designed to bring Islamic beauty, simplicity and spirituality into your everyday digital experience.",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = colors.inkColor,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Our goal is to create a peaceful and elegant Islamic environment with a thoughtfully designed interface, useful Islamic features and a premium user experience.",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // App Information Card
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                InfoSectionHeader(
                    icon = Icons.Rounded.Info,
                    title = "App Information",
                    tint = colors.accColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
                InfoDetailRow(label = "App Name", value = "NOOR-E-ISLAM Launcher")
                NoorDivider()
                InfoDetailRow(label = "Developer", value = "Irfan Raza Al-Qadri")
                NoorDivider()
                InfoDetailRow(label = "Launch Date", value = "09/02/2027")
                NoorDivider()
                InfoDetailRow(label = "Version", value = "V.1.0")
                NoorDivider()
                InfoDetailRow(label = "Category", value = "Islamic Personalization")
            }
        }

        // Our Vision Card
        NoorCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoSectionHeader(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Our Vision",
                    tint = colors.goldColor,
                )
                Text(
                    text = "To make everyday digital life more beautiful, meaningful and connected with Islam.",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = colors.inkColor,
                )
            }
        }

        // Instagram QR Code Card
        NoorCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("noor_info_instagram_qr_card")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = ::openInstagram,
                ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InfoSectionHeader(
                        icon = Icons.Rounded.QrCode2,
                        title = "Instagram",
                        tint = colors.accColor,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open Instagram profile",
                        tint = colors.mutColor,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Pure white rounded card ensures reliable QR scanning in both light & dark themes
                Box(
                    modifier = Modifier
                        .widthIn(max = 228.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .border(1.5.dp, colors.accColor.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.instagram_qr_irfan),
                        contentDescription = "Instagram QR code for $INSTAGRAM_HANDLE",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp)),
                    )
                }

                Text(
                    text = "Scan or tap to connect on Instagram\n$INSTAGRAM_HANDLE",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = colors.mutColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Footer Copyright Notice
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Developed with dedication and care.",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = colors.inkColor,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "© 2026 NOOR-E-ISLAM Launcher. All Rights Reserved.",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = colors.mutColor,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun InfoSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = title,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = NoorThemeValues.colors.inkColor,
        )
    }
}

@Composable
private fun InfoDetailRow(
    label: String,
    value: String,
) {
    val colors = NoorThemeValues.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = colors.mutColor,
        )
        Text(
            text = value,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = colors.inkColor,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}
