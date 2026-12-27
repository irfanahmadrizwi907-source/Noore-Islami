package com.example.launcher

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NoorThemeValues

/** System ki settings screen kholta hai. Android 10+ par app Wi-Fi/Bluetooth ko seedha on/off nahi kar sakti. */
fun openSystemSettings(context: Context, action: String) {
    val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }.onFailure {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

/** Android 10+ par Wi-Fi internet panel, purane phones par Wi-Fi settings. */
fun internetPanelAction(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        "android.settings.panel.action.INTERNET_CONNECTIVITY"
    } else {
        Settings.ACTION_WIFI_SETTINGS
    }

/** Home screen ki 4 quick tiles. Har tile system ki sahi settings screen khol deti hai. */
@Composable
fun QuickAccessRow(modifier: Modifier = Modifier) {
    val colors = NoorThemeValues.tokens.colors
    val context = LocalContext.current
    val tiles = listOf(
        Triple("◉", "Wi-Fi", internetPanelAction()),
        Triple("✈", "Airplane", Settings.ACTION_AIRPLANE_MODE_SETTINGS),
        Triple("ᛒ", "Bluetooth", Settings.ACTION_BLUETOOTH_SETTINGS),
        Triple("⌁", "Location", Settings.ACTION_LOCATION_SOURCE_SETTINGS),
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        tiles.forEach { (icon, label, action) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.cardColor)
                    .clickable { openSystemSettings(context, action) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(icon, color = colors.accColor, fontSize = 20.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    label,
                    color = colors.inkColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Home par Islamic greeting card. Settings se band ho sakta hai. */
@Composable
fun IslamicGreetingCard(modifier: Modifier = Modifier) {
    val colors = NoorThemeValues.tokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.cardColor)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "السلام عليكم",
            color = colors.accColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "May your day be filled with barakah",
            color = colors.mutColor,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/** Durood/zikr counter card. Har tap par count badhta hai, aur count phone mein save rehta hai. */
@Composable
fun ZikrCounterCard(
    count: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.cardColor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text("Durood Shareef", color = colors.inkColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Roz ka zikr ginen", color = colors.mutColor, fontSize = 12.sp)
        }
        Text(
            "Reset",
            color = colors.mutColor,
            fontSize = 12.sp,
            modifier = Modifier
                .clickable { onReset() }
                .padding(8.dp),
        )
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(colors.accColor)
                .clickable { onIncrement() },
            contentAlignment = Alignment.Center,
        ) {
            Text("$count", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
