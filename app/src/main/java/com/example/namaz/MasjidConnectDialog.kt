package com.example.namaz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Masjid Connect") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Apni masjid ka board cloud se connect karein. Owner timetable update karega aur connected devices par changes live dikhenge.")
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
                ) { Text("Connect") }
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
                ) { Text("Create Masjid") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) { Text("Close") }
        },
    )
}
