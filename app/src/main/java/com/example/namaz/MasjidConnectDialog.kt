package com.example.namaz

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun MasjidConnectDialog(
    currentConfig: MasjidBoardConfig,
    onDismiss: () -> Unit,
    onConnected: (String, MasjidBoardConfig, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val repository = remember(context) { MasjidConnectRepository(context) }
    val scope = rememberCoroutineScope()
    var masjidId by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var createdId by remember { mutableStateOf("") }
    var selectedProfile by remember { mutableStateOf(BoardCompatibilityCatalog.profiles.first()) }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Masjid Connect") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text("UNIVERSAL DIGITAL BOARD SETUP")
                Text("Apne board ki company/model select karein. Har company ka connection system alag ho sakta hai.")

                BoardCompatibilityCatalog.profiles.forEach { profile ->
                    OutlinedButton(
                        onClick = { selectedProfile = profile },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (selectedProfile.id == profile.id) "✓  ${profile.manufacturer} — ${profile.modelFamily}"
                            else "${profile.manufacturer} — ${profile.modelFamily}"
                        )
                    }
                }

                Text("Connection: ${selectedProfile.transport}")
                Text(selectedProfile.setupSummary)
                Text("Compatibility status: ${selectedProfile.protocolStatus}")

                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                        }.onSuccess {
                            message = "Wi-Fi settings khul gayi. Board ka hotspot select karke password enter karein, phir Noor-e-Islam mein wapas aayein."
                        }.onFailure {
                            message = "Wi-Fi settings nahi khul saki: ${it.localizedMessage.orEmpty()}"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Open Android Wi-Fi Settings")
                }
                Text("Note: Wi-Fi se phone ka board ke network par aana sirf pehla step hai. Board ko app se control/sync karne ke liye us manufacturer ka verified protocol/API driver bhi zaroori hai. Abhi yahan fake connection success nahi dikhaya jayega.")

                Text("CLOUD SYNC — MASJID ID")
                Text("Masjid ID se Noor-e-Islam ke multiple devices par timetable cloud ke zariye sync hota hai.")
                OutlinedTextField(
                    value = masjidId,
                    onValueChange = { masjidId = it.filter { ch -> ch.isLetterOrDigit() }.take(20) },
                    label = { Text("Masjid ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (createdId.isNotBlank()) {
                    Text("Aapki Masjid ID: $createdId")
                    Text("Is ID ko doosre device par share karein.")
                }
                if (message.isNotBlank()) Text(message)
                if (busy) CircularProgressIndicator()
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    enabled = !busy && masjidId.length == 20,
                    onClick = {
                        busy = true
                        message = ""
                        scope.launch {
                            runCatching { repository.connect(masjidId) }
                                .onSuccess { onConnected(masjidId, it, false); onDismiss() }
                                .onFailure { message = it.localizedMessage ?: "Connect nahi ho saka." }
                            busy = false
                        }
                    },
                ) { Text("Connect ID") }
                TextButton(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        message = ""
                        scope.launch {
                            runCatching { repository.create(currentConfig) }
                                .onSuccess {
                                    createdId = it
                                    onConnected(it, currentConfig, true)
                                }
                                .onFailure { message = it.localizedMessage ?: "Masjid create nahi ho saki." }
                            busy = false
                        }
                    },
                ) { Text("Create ID") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) { Text("Close") }
        },
    )
}
