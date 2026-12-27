package com.example.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NoorThemeValues

/**
 * Bottom sheet displayed when long-pressing an app in the Apps drawer:
 * - Pin / Unpin (max 8)
 * - Add to existing folder or create a new folder
 * - App info (Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
 * - Uninstall (Intent.ACTION_DELETE)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLongPressMenuSheet(
    app: DrawerAppItem,
    isPinned: Boolean,
    canPinMore: Boolean,
    folders: List<AppFolder>,
    onTogglePin: () -> Unit,
    onAddToFolder: (String) -> Unit,
    onCreateFolderAndAdd: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = NoorThemeValues.tokens.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showFolderPicker by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardColor,
        contentColor = colors.inkColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("app_long_press_sheet"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // App header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        modifier = Modifier.size(44.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        color = colors.inkColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = app.packageName,
                        color = colors.mutColor,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(color = colors.dividerColor)

            if (!showFolderPicker) {
                val pinLabel = when {
                    isPinned -> "Pin hatao"
                    canPinMore -> "Home par pin karo"
                    else -> "Home par pin karo (Max 8)"
                }
                MenuActionRow(
                    icon = Icons.Rounded.PushPin,
                    label = pinLabel,
                    enabled = isPinned || canPinMore,
                    testTag = "menu_action_pin",
                    onClick = {
                        onTogglePin()
                        onDismiss()
                    },
                )

                MenuActionRow(
                    icon = Icons.Rounded.CreateNewFolder,
                    label = "Folder mein dalo",
                    testTag = "menu_action_folder",
                    onClick = { showFolderPicker = true },
                )

                MenuActionRow(
                    icon = Icons.Rounded.Info,
                    label = "App info",
                    testTag = "menu_action_info",
                    onClick = {
                        openAppInfo(context, app.packageName)
                        onDismiss()
                    },
                )

                MenuActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Uninstall",
                    testTag = "menu_action_uninstall",
                    onClick = {
                        uninstallApp(context, app.packageName)
                        onDismiss()
                    },
                )
            } else {
                Text(
                    text = "Folder chunein ya naya banayein",
                    color = colors.inkColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )

                if (folders.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        folders.forEach { folder ->
                            MenuActionRow(
                                icon = Icons.Rounded.Folder,
                                label = "${folder.name} (${folder.packages.size})",
                                testTag = "menu_pick_folder_${folder.id}",
                                onClick = {
                                    onAddToFolder(folder.id)
                                    onDismiss()
                                },
                            )
                        }
                    }
                    HorizontalDivider(color = colors.dividerColor)
                }

                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Naya folder naam…",
                            color = colors.mutColor,
                            fontSize = 14.sp,
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.inkColor,
                        unfocusedTextColor = colors.inkColor,
                        focusedBorderColor = colors.accColor,
                        unfocusedBorderColor = colors.dividerColor,
                        focusedContainerColor = colors.bgColor,
                        unfocusedContainerColor = colors.bgColor,
                        cursorColor = colors.accColor,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_new_folder_input"),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, colors.dividerColor, RoundedCornerShape(12.dp))
                            .clickable { showFolderPicker = false }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "‹ Wapas",
                            color = colors.mutColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Button(
                        onClick = {
                            if (newFolderName.trim().isNotEmpty()) {
                                onCreateFolderAndAdd(newFolderName.trim())
                                onDismiss()
                            }
                        },
                        enabled = newFolderName.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accColor,
                            contentColor = colors.cardColor,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("menu_create_folder_button"),
                    ) {
                        Text(
                            text = "Banao aur dalo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colors = NoorThemeValues.tokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.bgColor.copy(alpha = if (enabled) 0.7f else 0.35f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) colors.accColor else colors.mutColor,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            color = if (enabled) colors.inkColor else colors.mutColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun openAppInfo(context: Context, packageName: String) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:$packageName")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun uninstallApp(context: Context, packageName: String) {
    val intent = Intent(Intent.ACTION_DELETE).apply {
        data = Uri.parse("package:$packageName")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
