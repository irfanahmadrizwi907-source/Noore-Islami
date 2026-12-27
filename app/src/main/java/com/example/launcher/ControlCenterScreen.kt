package com.example.launcher

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.Settings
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NoorThemeValues
import kotlin.math.roundToInt

private data class ControlItem(
    val icon: String,
    val label: String,
    val active: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun torchCameraId(context: Context): String? = runCatching {
    val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    cm.cameraIdList.firstOrNull { id ->
        cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    }
}.getOrNull()

private fun setTorch(context: Context, on: Boolean): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = torchCameraId(context) ?: return@runCatching false
        cm.setTorchMode(id, on)
        true
    }.getOrDefault(false)
}

/**
 * Control Center: flashlight, volume aur brightness asli kaam karte hain.
 * Wi-Fi, Bluetooth, Airplane waghera system panel khol dete hain (Android 10+ par app inhe seedha nahi badal sakti).
 */
@Composable
fun ControlCenterScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NoorThemeValues.tokens.colors
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    var torchOn by remember { mutableStateOf(false) }
    val hasTorch = remember { torchCameraId(context) != null }

    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember { audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volume by remember { mutableStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }

    val initialBrightness = activity?.window?.attributes?.screenBrightness
    var brightness by remember {
        mutableStateOf(if (initialBrightness == null || initialBrightness < 0f) 0.7f else initialBrightness)
    }

    DisposableEffect(Unit) {
        onDispose {
            if (torchOn) setTorch(context, false)
            activity?.window?.let { w ->
                w.attributes = w.attributes.apply { screenBrightness = -1f }
            }
        }
    }

    val tiles = listOf(
        ControlItem("🔦", "Flashlight", active = torchOn, enabled = hasTorch) {
            val next = !torchOn
            if (setTorch(context, next)) torchOn = next
        },
        ControlItem("☾", "DND") { openSystemSettings(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) },
        ControlItem("▣", "Battery saver") { openSystemSettings(context, Settings.ACTION_BATTERY_SAVER_SETTINGS) },
        ControlItem("↻", "Auto rotate") { openSystemSettings(context, Settings.ACTION_DISPLAY_SETTINGS) },
        ControlItem("◉", "Wi-Fi") { openSystemSettings(context, internetPanelAction()) },
        ControlItem("ᛒ", "Bluetooth") { openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS) },
        ControlItem("✈", "Airplane") { openSystemSettings(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS) },
        ControlItem("⌁", "Location") { openSystemSettings(context, Settings.ACTION_LOCATION_SOURCE_SETTINGS) },
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Control Center", color = colors.inkColor, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "‹ Wapas",
                color = colors.accColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onBack() }.padding(8.dp),
            )
        }

        tiles.chunked(4).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowItems.forEach { item ->
                    ControlTile(item, Modifier.weight(1f))
                }
                repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.cardColor)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("☼ Brightness", color = colors.inkColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                "Sirf Noor-e-Islam ki screen ki roshni (system brightness nahi).",
                color = colors.mutColor,
                fontSize = 11.sp,
            )
            Slider(
                value = brightness,
                onValueChange = { v ->
                    brightness = v
                    activity?.window?.let { w ->
                        w.attributes = w.attributes.apply { screenBrightness = v }
                    }
                },
                valueRange = 0.05f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.accColor,
                    activeTrackColor = colors.accColor,
                ),
            )
            Spacer(Modifier.height(8.dp))
            Text("◖ Volume (media)", color = colors.inkColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Slider(
                value = volume,
                onValueChange = { v ->
                    volume = v
                    runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, v.roundToInt(), 0) }
                },
                valueRange = 0f..maxVol.toFloat(),
                steps = (maxVol - 1).coerceAtLeast(0),
                colors = SliderDefaults.colors(
                    thumbColor = colors.accColor,
                    activeTrackColor = colors.accColor,
                ),
            )
        }

        Text(
            "Wi-Fi, Bluetooth aur Airplane mode Android 10+ par app se nahi badle ja sakte. Ye buttons system ki settings khol dete hain.",
            color = colors.mutColor,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ControlTile(item: ControlItem, modifier: Modifier) {
    val colors = NoorThemeValues.tokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (item.active) colors.accColor.copy(alpha = 0.22f) else colors.cardColor)
            .clickable(enabled = item.enabled, onClick = item.onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            item.icon,
            color = if (item.enabled) colors.accColor else colors.mutColor,
            fontSize = 20.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            item.label,
            color = if (item.enabled) colors.inkColor else colors.mutColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}
