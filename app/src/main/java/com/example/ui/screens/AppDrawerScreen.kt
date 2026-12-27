package com.example.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.NoorScreen
import com.example.launcher.AppFolder
import com.example.launcher.AppFolderStore
import com.example.launcher.AppLongPressMenuSheet
import com.example.launcher.DrawerAppItem
import com.example.launcher.FolderContentsBottomSheet
import com.example.launcher.FolderTile
import com.example.launcher.IconStyleSettings
import com.example.launcher.NeumorphicIconTile
import com.example.launcher.NoorShortcut
import com.example.launcher.NoorShortcutIcon
import com.example.launcher.PinnedAppsRow
import com.example.launcher.iconMonochromeFilter
import com.example.ui.theme.NoorThemeValues
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int = 96): ImageBitmap? = runCatching {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, sizePx, sizePx)
    drawable.draw(canvas)
    bitmap.asImageBitmap()
}.getOrNull()

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    autoFocusSearch: Boolean = false,
    onSearchFocusConsumed: () -> Unit = {},
    onNavigateScreen: (NoorScreen) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = NoorThemeValues.tokens.colors

    val folderStore = remember(context) { AppFolderStore(context) }
    val iconStyle = remember(context) { IconStyleSettings(context) }
    val iconSizeDp = iconStyle.sizeDp.dp.coerceIn(40.dp, 64.dp)
    val iconColorFilter = iconMonochromeFilter(iconStyle.monochrome, colors.accColor)
    var searchQuery by remember { mutableStateOf("") }
    var reloadKey by remember { mutableIntStateOf(0) }
    var selectedMenuApp by remember { mutableStateOf<DrawerAppItem?>(null) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    val searchFocusRequester = remember { FocusRequester() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reloadKey += 1
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            runCatching { searchFocusRequester.requestFocus() }
            onSearchFocusConsumed()
        }
    }

    val appLoadState by produceState(
        initialValue = emptyList<DrawerAppItem>() to false,
        key1 = context.packageName,
        key2 = reloadKey,
    ) {
        val loadedApps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }
            resolved
                .asSequence()
                .map { it.activityInfo }
                .filter { it.packageName != context.packageName }
                .distinctBy { it.packageName }
                .map { info ->
                    val label = runCatching { info.loadLabel(pm).toString() }
                        .getOrDefault(info.packageName)
                    val icon = runCatching { drawableToImageBitmap(info.loadIcon(pm), 96) }
                        .getOrNull()
                    DrawerAppItem(
                        packageName = info.packageName,
                        label = label,
                        icon = icon,
                    )
                }
                .sortedBy { it.label.lowercase() }
                .toList()
        }
        folderStore.pruneUninstalled(loadedApps.map { it.packageName }.toSet())
        value = loadedApps to true
    }

    val (apps, isLoaded) = appLoadState
    val appMap = remember(apps) { apps.associateBy { it.packageName } }
    val pinnedApps = remember(folderStore.pinnedPackages, appMap) {
        folderStore.pinnedPackages.mapNotNull { appMap[it] }.take(AppFolderStore.MAX_PINNED_APPS)
    }

    val query = searchQuery.trim()
    val filteredShortcuts = remember(query) {
        if (query.isEmpty()) {
            NoorShortcut.entries
        } else {
            NoorShortcut.entries.filter { it.label.contains(query, ignoreCase = true) }
        }
    }
    val filteredFolders = remember(folderStore.folders, query) {
        if (query.isEmpty()) {
            folderStore.folders
        } else {
            folderStore.folders.filter { it.name.contains(query, ignoreCase = true) }
        }
    }
    val filteredApps = remember(apps, query) {
        if (query.isEmpty()) {
            apps
        } else {
            apps.filter { it.label.contains(query, ignoreCase = true) }
        }
    }

    fun launchApp(app: DrawerAppItem) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launchIntent) }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Sab Apps",
                color = colors.inkColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            TextButton(
                onClick = onClose,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("app_drawer_back_button"),
            ) {
                Text(
                    text = "‹ Wapas",
                    color = colors.accColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            placeholder = {
                Text(
                    text = "App ya folder search karein…",
                    color = colors.mutColor,
                    fontSize = 14.sp,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search apps",
                    tint = colors.mutColor,
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("app_drawer_search_clear"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = colors.mutColor,
                        )
                    }
                }
            } else {
                null
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.inkColor,
                unfocusedTextColor = colors.inkColor,
                focusedBorderColor = colors.accColor,
                unfocusedBorderColor = colors.dividerColor,
                focusedContainerColor = colors.cardColor,
                unfocusedContainerColor = colors.cardColor,
                cursorColor = colors.accColor,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .focusRequester(searchFocusRequester)
                .testTag("app_drawer_search_input"),
        )

        // Pinned horizontal row (max 8; hidden when empty)
        if (pinnedApps.isNotEmpty() && query.isEmpty()) {
            PinnedAppsRow(
                pinnedApps = pinnedApps,
                onLaunch = ::launchApp,
                onLongPress = { selectedMenuApp = it },
                iconShape = iconStyle.shape,
                iconSizeDp = iconSizeDp,
                monochrome = iconStyle.monochrome,
            )
        }

        if (isLoaded && filteredApps.isEmpty() && filteredFolders.isEmpty() && filteredShortcuts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("app_drawer_empty_state"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Koi app nahi mili",
                    color = colors.mutColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(88.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("app_drawer_grid"),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Noor-e-Islam built-in Canvas vector shortcuts
                items(
                    items = filteredShortcuts,
                    key = { "shortcut_${it.name}" },
                ) { shortcut ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onNavigateScreen(shortcut.screen) },
                            )
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag(shortcut.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        NeumorphicIconTile(
                            shapeOption = iconStyle.shape,
                            sizeDp = iconSizeDp,
                        ) {
                            NoorShortcutIcon(
                                shortcut = shortcut,
                                tint = if (iconStyle.monochrome) colors.accColor else colors.inkColor,
                                accent = colors.accColor,
                                modifier = Modifier.size(iconSizeDp * 0.56f),
                            )
                        }
                        if (showLabels) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = shortcut.label,
                                color = colors.inkColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // Folders appear as tiles and match search queries
                items(
                    items = filteredFolders,
                    key = { "folder_${it.id}" },
                ) { folder ->
                    FolderTile(
                        folder = folder,
                        appMap = appMap,
                        showLabels = showLabels,
                        onClick = { openFolderId = folder.id },
                        iconShape = iconStyle.shape,
                        iconSizeDp = iconSizeDp,
                        monochrome = iconStyle.monochrome,
                    )
                }

                items(
                    items = filteredApps,
                    key = { it.packageName },
                ) { app ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { launchApp(app) },
                                onLongClick = { selectedMenuApp = app },
                            )
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("app_drawer_item_${app.packageName}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        NeumorphicIconTile(
                            shapeOption = iconStyle.shape,
                            sizeDp = iconSizeDp,
                        ) {
                            if (app.icon != null) {
                                Image(
                                    bitmap = app.icon,
                                    contentDescription = app.label,
                                    colorFilter = iconColorFilter,
                                    modifier = Modifier
                                        .size(iconSizeDp * 0.68f)
                                        .clip(iconStyle.shape.toShape()),
                                )
                            } else {
                                Text(
                                    text = app.label.take(1).uppercase(),
                                    color = colors.accColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                )
                            }
                        }
                        if (showLabels) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = app.label,
                                color = colors.inkColor,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }

    // Long-press bottom sheet for pin/unpin, folders, App info, Uninstall
    selectedMenuApp?.let { app ->
        AppLongPressMenuSheet(
            app = app,
            isPinned = folderStore.isPinned(app.packageName),
            canPinMore = folderStore.canPinMore(),
            folders = folderStore.folders,
            onTogglePin = { folderStore.togglePin(app.packageName) },
            onAddToFolder = { folderId -> folderStore.addAppToFolder(folderId, app.packageName) },
            onCreateFolderAndAdd = { name -> folderStore.createFolderAndAdd(name, app.packageName) },
            onDismiss = { selectedMenuApp = null },
        )
    }

    // Folder contents bottom sheet
    val openFolder: AppFolder? = openFolderId?.let { id ->
        folderStore.folders.firstOrNull { it.id == id }
    }
    if (openFolder != null) {
        val folderApps = openFolder.packages.mapNotNull { appMap[it] }
        FolderContentsBottomSheet(
            folder = openFolder,
            apps = folderApps,
            showLabels = showLabels,
            onDismiss = { openFolderId = null },
            onLaunchApp = { app ->
                openFolderId = null
                launchApp(app)
            },
            onRemoveApp = { app ->
                folderStore.removeAppFromFolder(openFolder.id, app.packageName)
            },
            iconShape = iconStyle.shape,
            iconSizeDp = iconSizeDp,
            monochrome = iconStyle.monochrome,
        )
    }
}
