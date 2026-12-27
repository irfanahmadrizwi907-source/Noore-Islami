package com.example.reminder

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.NoorThemeValues
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Daily Reminder card. Everyone sees the newest post live from Firestore.
 * Only the verified owner account can post: long-press "DAILY REMINDER" and sign in with Google.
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
    var googleSignInBusy by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(ctx) { CredentialManager.create(ctx) }
    // Firebase generates this resource only when a valid google-services.json is present.
    // Resolve it optionally so builds without Firebase configuration still compile safely.
    val webClientId = remember(ctx) {
        val resourceId = ctx.resources.getIdentifier("default_web_client_id", "string", ctx.packageName)
        if (resourceId != 0) ctx.getString(resourceId) else ""
    }
    val colors = NoorThemeValues.tokens.colors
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
            .background(Brush.verticalGradient(listOf(colors.cardColor, lerp(colors.cardColor, colors.bgColor, 0.45f))))
            .border(1.dp, colors.accColor.copy(alpha = 0.28f), shape)
            .padding(24.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { if (vm.isAdmin) showEditor = true else showLogin = true },
                    )
                    .padding(end = 12.dp)
                    .testTag("daily_reminder_header"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    "DAILY REMINDER",
                    color = colors.accColor,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            if (vm.isAdmin) {
                TextButton(
                    onClick = { showEditor = true },
                    modifier = Modifier.testTag("daily_reminder_edit_button"),
                ) {
                    Text("Edit", color = colors.accColor)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        val p = post
        if (p == null) {
            Text("No reminder yet.", color = colors.mutColor, fontSize = 16.sp)
        } else {
            Text(
                p.arabic,
                color = colors.inkColor,
                fontSize = 30.sp,
                lineHeight = 50.sp,
                fontFamily = arabicFont,
                style = TextStyle(textDirection = TextDirection.Rtl),
                textAlign = TextAlign.Left,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
            val line = if (p.translation.isBlank()) p.reference else "“${p.translation}” — ${p.reference}"
            Text(line, color = colors.mutColor, fontSize = 17.sp, lineHeight = 24.sp)
        }
    }

    if (showLogin) {
        AlertDialog(
            onDismissRequest = { if (!googleSignInBusy && !vm.busy) showLogin = false },
            title = { Text("Admin Access") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Sign in with your Google account (${DailyReminderRepo.ADMIN_EMAIL}) to publish or edit today's live reminder for all users.",
                        fontSize = 14.sp,
                    )
                    Button(
                        onClick = {
                            val activity = ctx.findActivity()
                            if (activity == null) {
                                vm.reportError("Unable to launch Google Sign-In without an Activity.")
                                return@Button
                            }
                            if (webClientId.isBlank()) {
                                vm.reportError("Google Sign-In client ID not found in configuration.")
                                return@Button
                            }
                            googleSignInBusy = true
                            scope.launch {
                                try {
                                    val signInOption = GetSignInWithGoogleOption.Builder(
                                        serverClientId = webClientId,
                                    ).build()
                                    val request = GetCredentialRequest.Builder()
                                        .addCredentialOption(signInOption)
                                        .build()
                                    val cred = credentialManager.getCredential(activity, request).credential
                                    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                                        vm.completeGoogleSignIn(token, credentialManager) {
                                            showLogin = false
                                            showEditor = true
                                        }
                                    } else {
                                        vm.reportError("Unexpected credential type.")
                                    }
                                } catch (e: GetCredentialCancellationException) {
                                    Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
                                    vm.reportError("Sign-in cancelled or blocked. If this APK was built on GitHub/Release, add its SHA-1 in Firebase Console.")
                                } catch (e: NoCredentialException) {
                                    Log.w("Auth", "No Google credential available: ${e.message}", e)
                                    vm.reportError("No Google account found on this device, or APK SHA-1 does not match Firebase.")
                                } catch (e: GetCredentialException) {
                                    Log.e("Auth", "Credential Manager error: ${e.type} - ${e.message}", e)
                                    vm.reportError(e.errorMessage?.toString() ?: e.localizedMessage ?: "Google Sign-In failed (${e.type}).")
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.e("Auth", "Google Sign-In failed", e)
                                    vm.reportError(e.localizedMessage ?: "Google Sign-In failed.")
                                } finally {
                                    googleSignInBusy = false
                                }
                            }
                        },
                        enabled = !googleSignInBusy && !vm.busy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_google_signin_button"),
                    ) {
                        if (googleSignInBusy || vm.busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text("Sign in with Google")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showLogin = false },
                    enabled = !googleSignInBusy && !vm.busy,
                ) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showEditor && vm.isAdmin) {
        var arabic by remember(post?.date, post?.arabic) { mutableStateOf(post?.arabic.orEmpty()) }
        var translation by remember(post?.date, post?.translation) { mutableStateOf(post?.translation.orEmpty()) }
        var reference by remember(post?.date, post?.reference) { mutableStateOf(post?.reference.orEmpty()) }
        AlertDialog(
            onDismissRequest = { if (!vm.busy) showEditor = false },
            title = { Text("Post for ${DailyReminderRepo.today()}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (vm.adminEmail.isNotBlank()) {
                        Text(
                            "Signed in: ${vm.adminEmail}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    OutlinedTextField(
                        value = arabic,
                        onValueChange = { arabic = it },
                        label = { Text("Arabic text") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("daily_reminder_arabic_input"),
                    )
                    OutlinedTextField(
                        value = translation,
                        onValueChange = { translation = it },
                        label = { Text("Translation") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("daily_reminder_translation_input"),
                    )
                    OutlinedTextField(
                        value = reference,
                        onValueChange = { reference = it },
                        label = { Text("Reference (e.g. Quran 2:152)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("daily_reminder_reference_input"),
                    )
                    Text(
                        "Verify the text against a trusted source before posting. Posting again today updates today's live post.",
                        fontSize = 12.sp,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !vm.busy,
                    onClick = { vm.publish(arabic, translation, reference) { showEditor = false } },
                    modifier = Modifier.testTag("daily_reminder_post_button"),
                ) {
                    Text("Post")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        enabled = !vm.busy,
                        onClick = {
                            vm.logout(credentialManager)
                            showEditor = false
                        },
                        modifier = Modifier.testTag("daily_reminder_logout_button"),
                    ) {
                        Text("Logout")
                    }
                    TextButton(
                        enabled = !vm.busy,
                        onClick = { showEditor = false },
                    ) {
                        Text("Cancel")
                    }
                }
            },
        )
    }
}
