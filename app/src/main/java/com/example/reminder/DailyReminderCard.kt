package com.example.reminder

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Daily Reminder card. Everyone sees the newest post.
 * Only you can post: long-press the "DAILY REMINDER" label, log in with your admin account.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DailyReminderCard(
    modifier: Modifier = Modifier,
    arabicFont: FontFamily = FontFamily.Default,
    vm: DailyReminderViewModel = viewModel(),
) {
    val post by vm.post.collectAsStateWithLifecycle()
    var showLogin by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val shape = RoundedCornerShape(28.dp)

    LaunchedEffect(vm.message) {
        vm.message?.let {
            Toast.makeText(ctx, it, Toast.LENGTH_LONG).show()
            vm.clearMessage()
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF16251F), Color(0xFF0C1512))))
            .border(1.dp, Color(0x3337A07A), shape)
            .padding(24.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "DAILY REMINDER",
                color = Color(0xFF6FA88A),
                fontSize = 13.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.combinedClickable(
                    onClick = {},
                    onLongClick = { if (vm.isAdmin) showEditor = true else showLogin = true },
                ),
            )
            if (vm.isAdmin) {
                TextButton(onClick = { showEditor = true }) { Text("Edit", color = Color(0xFF6FA88A)) }
            }
        }
        Spacer(Modifier.height(24.dp))
        val p = post
        if (p == null) {
            Text("No reminder yet.", color = Color(0xFFB9C4BF), fontSize = 16.sp)
        } else {
            Text(
                p.arabic,
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 50.sp,
                fontFamily = arabicFont,
                style = TextStyle(textDirection = TextDirection.Rtl),
                textAlign = TextAlign.Left,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
            val line = if (p.translation.isBlank()) p.reference else "“${p.translation}” — ${p.reference}"
            Text(line, color = Color(0xFFB9C4BF), fontSize = 17.sp, lineHeight = 24.sp)
        }
    }

    if (showLogin) {
        var email by remember { mutableStateOf("") }
        var pass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLogin = false },
            title = { Text("Admin login") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(
                        pass, { pass = it }, label = { Text("Password") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !vm.busy,
                    onClick = { vm.login(email, pass) { showLogin = false; showEditor = true } },
                ) { Text("Login") }
            },
            dismissButton = { TextButton(onClick = { showLogin = false }) { Text("Cancel") } },
        )
    }

    if (showEditor && vm.isAdmin) {
        var arabic by remember { mutableStateOf(post?.arabic.orEmpty()) }
        var translation by remember { mutableStateOf(post?.translation.orEmpty()) }
        var reference by remember { mutableStateOf(post?.reference.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text("Post for ${DailyReminderRepo.today()}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(arabic, { arabic = it }, label = { Text("Arabic text") }, minLines = 2)
                    OutlinedTextField(translation, { translation = it }, label = { Text("Translation") }, minLines = 2)
                    OutlinedTextField(reference, { reference = it }, label = { Text("Reference (e.g. Quran 2:152)") }, singleLine = true)
                    Text("Verify the text against a trusted source before posting. Posting again today replaces today's post.", fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !vm.busy,
                    onClick = { vm.publish(arabic, translation, reference) { showEditor = false } },
                ) { Text("Post") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { vm.logout(); showEditor = false }) { Text("Logout") }
                    TextButton(onClick = { showEditor = false }) { Text("Cancel") }
                }
            },
        )
    }
}
