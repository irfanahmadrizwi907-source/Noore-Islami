package com.example.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.azaan.AzaanScheduler
import com.example.domain.IslamicCalculations
import com.example.domain.NextPrayerInfo
import com.example.domain.PrayerTimeEntry
import com.example.ui.theme.NoorThemeValues
import java.util.TimeZone

/**
 * Alerts: agli namaz, aaj ke waqt, azaan aur sehri/iftar ke alerts.
 * Android ki notification shade system ka hissa hai, isay app replace nahi kar sakti.
 */
@Composable
fun AlertsScreen(
    onBack: () -> Unit,
    prayers: List<PrayerTimeEntry>?,
    nextPrayer: NextPrayerInfo?,
    timeZone: TimeZone,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var azaanOn by remember { mutableStateOf(AzaanScheduler.isEnabled(context)) }
    var sehriIftarOn by remember { mutableStateOf(AzaanScheduler.isSehriIftarEnabled(context)) }
    var exactOk by remember { mutableStateOf(AzaanScheduler.canScheduleExactAlarms(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exactOk = AzaanScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Alerts & Azaan", color = colors.inkColor, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "‹ Wapas",
                color = colors.accColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onBack() }.padding(8.dp),
            )
        }

        // Agli namaz
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardColor)
                .padding(16.dp),
        ) {
            Text("Agli namaz", color = colors.mutColor, fontSize = 12.sp)
            Text(
                nextPrayer?.entry?.nameEn ?: "—",
                color = colors.accColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                nextPrayer?.targetMillis?.let { IslamicCalculations.formatTimeHM(it, timeZone) }
                    ?: "Location set karein",
                color = colors.inkColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        // Aaj ke waqt
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardColor)
                .padding(16.dp),
        ) {
            Text("Aaj ke waqt", color = colors.mutColor, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            if (prayers == null) {
                Text("Prayer times ke liye location set karein.", color = colors.mutColor, fontSize = 13.sp)
            } else {
                prayers.forEachIndexed { index, p ->
                    val isNext = nextPrayer?.index == index
                    val tint = if (isNext) colors.accColor else colors.inkColor
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            p.nameEn,
                            color = tint,
                            fontSize = 15.sp,
                            fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                        )
                        Text(
                            IslamicCalculations.formatTimeHM(p.timeMillis, timeZone),
                            color = tint,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        AlertSwitchRow(
            title = "Azaan alerts",
            subtitle = "Har namaz ke waqt azaan ka alert",
            checked = azaanOn,
            onChange = { v ->
                azaanOn = v
                AzaanScheduler.setEnabled(context, v)
            },
        )

        AlertSwitchRow(
            title = "Sehri / Iftar alerts",
            subtitle = "Ramadan mein sehri aur iftar ke alerts",
            checked = sehriIftarOn,
            onChange = { v ->
                sehriIftarOn = v
                AzaanScheduler.setSehriIftarEnabled(context, v)
            },
        )

        if (!exactOk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.accColor.copy(alpha = 0.18f))
                    .padding(16.dp),
            ) {
                Text(
                    "Azaan theek waqt par bajne ke liye 'Alarms & reminders' ki permission chahiye.",
                    color = colors.inkColor,
                    fontSize = 13.sp,
                )
                Text(
                    "Permission kholein",
                    color = colors.accColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { openExactAlarmSettings(context) },
                )
            }
        }

        Text(
            "Phone ki notification shade Android ka system hissa hai, isay koi app replace nahi kar sakti. Yahan Noor-e-Islam ke azaan aur namaz alerts control hote hain.",
            color = colors.mutColor,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun AlertSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val colors = NoorThemeValues.tokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.cardColor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = colors.inkColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = colors.mutColor, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = colors.accColor,
                checkedThumbColor = Color.White,
            ),
        )
    }
}

private fun openExactAlarmSettings(context: Context) {
    val intent = Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM")
        .setData(Uri.parse("package:${context.packageName}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}
