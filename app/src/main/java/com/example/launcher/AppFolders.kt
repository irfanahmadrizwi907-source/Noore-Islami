package com.example.launcher

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NoorThemeValues
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class DrawerAppItem(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
)

data class AppFolder(
    val id: String,
    val name: String,
    val packages: List<String>,
)

/**
 * SharedPreferences JSON storage (org.json) for pinned apps (max 8) and custom folders.
 */
class AppFolderStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var _pinnedPackages by mutableStateOf(loadPinned())
    val pinnedPackages: List<String> get() = _pinnedPackages

    private var _folders by mutableStateOf(loadFolders())
    val folders: List<AppFolder> get() = _folders

    fun isPinned(packageName: String): Boolean = _pinnedPackages.contains(packageName)

    fun canPinMore(): Boolean = _pinnedPackages.size < MAX_PINNED_APPS

    fun togglePin(packageName: String): Boolean {
        val current = _pinnedPackages.toMutableList()
        return if (current.contains(packageName)) {
            current.remove(packageName)
            savePinned(current)
            false
        } else if (current.size < MAX_PINNED_APPS) {
            current.add(packageName)
            savePinned(current)
            true
        } else {
            false
        }
    }

    fun addAppToFolder(folderId: String, packageName: String) {
        val updated = _folders.map { folder ->
            if (folder.id == folderId && !folder.packages.contains(packageName)) {
                folder.copy(packages = folder.packages + packageName)
            } else {
                folder
            }
        }
        saveFolders(updated)
    }

    fun createFolderAndAdd(rawName: String, packageName: String): AppFolder? {
        val name = rawName.trim()
        if (name.isEmpty()) return null
        val existing = _folders.firstOrNull { it.name.equals(name, ignoreCase = true) }
        if (existing != null) {
            addAppToFolder(existing.id, packageName)
            return existing
        }
        val folder = AppFolder(
            id = UUID.randomUUID().toString(),
            name = name,
            packages = listOf(packageName),
        )
        saveFolders(_folders + folder)
        return folder
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        val updated = _folders.mapNotNull { folder ->
            if (folder.id == folderId) {
                val remaining = folder.packages.filterNot { it == packageName }
                if (remaining.isEmpty()) null else folder.copy(packages = remaining)
            } else {
                folder
            }
        }
        saveFolders(updated)
    }

    /**
     * Removes uninstalled package names from pinned apps and all folders.
     */
    fun pruneUninstalled(installedPackages: Set<String>) {
        if (installedPackages.isEmpty()) return
        val prunedPinned = _pinnedPackages.filter { it in installedPackages }
        if (prunedPinned.size != _pinnedPackages.size) {
            savePinned(prunedPinned)
        }
        var foldersChanged = false
        val prunedFolders = _folders.mapNotNull { folder ->
            val validPkgs = folder.packages.filter { it in installedPackages }
            if (validPkgs.size != folder.packages.size) {
                foldersChanged = true
            }
            if (validPkgs.isEmpty()) {
                foldersChanged = true
                null
            } else {
                folder.copy(packages = validPkgs)
            }
        }
        if (foldersChanged) {
            saveFolders(prunedFolders)
        }
    }

    private fun loadPinned(): List<String> = runCatching {
        val raw = prefs.getString(KEY_PINNED, null) ?: return@runCatching emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val pkg = arr.optString(i)
                if (pkg.isNotBlank() && pkg !in this && size < MAX_PINNED_APPS) {
                    add(pkg)
                }
            }
        }
    }.getOrDefault(emptyList())

    private fun savePinned(list: List<String>) {
        val capped = list.distinct().take(MAX_PINNED_APPS)
        val arr = JSONArray()
        capped.forEach { arr.put(it) }
        _pinnedPackages = capped
        prefs.edit().putString(KEY_PINNED, arr.toString()).apply()
    }

    private fun loadFolders(): List<AppFolder> = runCatching {
        val raw = prefs.getString(KEY_FOLDERS, null) ?: return@runCatching emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue
                val pkgsJson = obj.optJSONArray("packages") ?: JSONArray()
                val pkgs = buildList {
                    for (j in 0 until pkgsJson.length()) {
                        val pkg = pkgsJson.optString(j)
                        if (pkg.isNotBlank() && pkg !in this) add(pkg)
                    }
                }
                if (pkgs.isNotEmpty()) {
                    add(AppFolder(id = id, name = name, packages = pkgs))
                }
            }
        }
    }.getOrDefault(emptyList())

    private fun saveFolders(list: List<AppFolder>) {
        val arr = JSONArray()
        list.forEach { folder ->
            val pkgsArr = JSONArray()
            folder.packages.distinct().forEach { pkgsArr.put(it) }
            val obj = JSONObject().apply {
                put("id", folder.id)
                put("name", folder.name)
                put("packages", pkgsArr)
            }
            arr.put(obj)
        }
        _folders = list
        prefs.edit().putString(KEY_FOLDERS, arr.toString()).apply()
    }

    companion object {
        const val MAX_PINNED_APPS = 8
        private const val PREFS_NAME = "noor_launcher_prefs"
        private const val KEY_PINNED = "pinned_packages_json"
        private const val KEY_FOLDERS = "app_folders_json"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PinnedAppsRow(
    pinnedApps: List<DrawerAppItem>,
    onLaunch: (DrawerAppItem) -> Unit,
    onLongPress: (DrawerAppItem) -> Unit,
    modifier: Modifier = Modifier,
    iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    iconSizeDp: Dp = IconStyleSettings.DEFAULT_SIZE_DP.dp,
    monochrome: Boolean = false,
) {
    if (pinnedApps.isEmpty()) return
    val colors = NoorThemeValues.tokens.colors
    val colorFilter = iconMonochromeFilter(monochrome, colors.accColor)
    val tileSize = iconSizeDp.coerceIn(40.dp, 56.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.cardColor)
            .border(1.dp, colors.dividerColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("app_drawer_pinned_row"),
    ) {
        Text(
            text = "Pinned",
            color = colors.mutColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
        ) {
            items(
                items = pinnedApps.take(AppFolderStore.MAX_PINNED_APPS),
                key = { it.packageName },
            ) { app ->
                NeumorphicIconTile(
                    shapeOption = iconShape,
                    sizeDp = tileSize,
                    modifier = Modifier
                        .combinedClickable(
                            onClick = { onLaunch(app) },
                            onLongClick = { onLongPress(app) },
                        )
                        .testTag("pinned_app_${app.packageName}"),
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            colorFilter = colorFilter,
                            modifier = Modifier
                                .size(tileSize * 0.68f)
                                .clip(iconShape.toShape()),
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
            }
        }
    }
}

@Composable
fun FolderTile(
    folder: AppFolder,
    appMap: Map<String, DrawerAppItem>,
    showLabels: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    iconSizeDp: Dp = IconStyleSettings.DEFAULT_SIZE_DP.dp,
    monochrome: Boolean = false,
) {
    val colors = NoorThemeValues.tokens.colors
    val previewApps = folder.packages.mapNotNull { appMap[it] }.take(4)
    val colorFilter = iconMonochromeFilter(monochrome, colors.accColor)
    val clampedSize = iconSizeDp.coerceIn(40.dp, 64.dp)
    val miniSize = (clampedSize - 18.dp) / 2f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("app_drawer_folder_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NeumorphicIconTile(
            shapeOption = iconShape,
            sizeDp = clampedSize,
            borderColor = colors.accColor.copy(alpha = 0.35f),
        ) {
            if (previewApps.isEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = folder.name,
                    tint = colors.accColor,
                    modifier = Modifier.size(clampedSize * 0.50f),
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        MiniPreviewIcon(previewApps.getOrNull(0), miniSize, colorFilter)
                        MiniPreviewIcon(previewApps.getOrNull(1), miniSize, colorFilter)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        MiniPreviewIcon(previewApps.getOrNull(2), miniSize, colorFilter)
                        MiniPreviewIcon(previewApps.getOrNull(3), miniSize, colorFilter)
                    }
                }
            }
        }
        if (showLabels) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.name,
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

@Composable
private fun MiniPreviewIcon(
    app: DrawerAppItem?,
    sizeDp: Dp,
    colorFilter: ColorFilter?,
) {
    if (app?.icon != null) {
        Image(
            bitmap = app.icon,
            contentDescription = null,
            colorFilter = colorFilter,
            modifier = Modifier
                .size(sizeDp)
                .clip(RoundedCornerShape(4.dp)),
        )
    } else {
        Spacer(modifier = Modifier.size(sizeDp))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FolderContentsBottomSheet(
    folder: AppFolder,
    apps: List<DrawerAppItem>,
    showLabels: Boolean,
    onDismiss: () -> Unit,
    onLaunchApp: (DrawerAppItem) -> Unit,
    onRemoveApp: (DrawerAppItem) -> Unit,
    iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    iconSizeDp: Dp = IconStyleSettings.DEFAULT_SIZE_DP.dp,
    monochrome: Boolean = false,
) {
    val colors = NoorThemeValues.tokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorFilter = iconMonochromeFilter(monochrome, colors.accColor)
    val clampedSize = iconSizeDp.coerceIn(40.dp, 64.dp)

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
                .testTag("folder_contents_sheet"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = colors.accColor,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = folder.name,
                    color = colors.inkColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "App kholne ke liye tap karein · Folder se hatane ke liye lamba dabayein",
                color = colors.mutColor,
                fontSize = 11.5.sp,
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (apps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Folder khaali hai",
                        color = colors.mutColor,
                        fontSize = 14.sp,
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(80.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(items = apps, key = { it.packageName }) { app ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onRemoveApp(app) },
                                )
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                .testTag("folder_app_${app.packageName}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            NeumorphicIconTile(
                                shapeOption = iconShape,
                                sizeDp = clampedSize,
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.label,
                                        colorFilter = colorFilter,
                                        modifier = Modifier
                                            .size(clampedSize * 0.68f)
                                            .clip(iconShape.toShape()),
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
    }
}
