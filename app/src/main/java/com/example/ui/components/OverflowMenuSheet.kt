package com.example.ui.components

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.webkit.CookieManager
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TabUnselected
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TabItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverflowMenuSheet(
    activeTab: TabItem,
    isBookmarked: Boolean,
    adBlockerEnabled: Boolean = true,
    blockedCount: Int = 0,
    forceWebDarkMode: Boolean = false,
    onToggleAdBlocker: () -> Unit = {},
    onToggleForceWebDarkMode: () -> Unit = {},
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSpeedTest: () -> Unit,
    onOpenRecentTabs: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleDesktopSite: () -> Unit,
    onNewTab: () -> Unit,
    onExitApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(bottom = 28.dp, start = 16.dp, end = 16.dp, top = 8.dp)
        ) {
            // Header with custom branding
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "claude browser",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = Color(0xFFEF4444)
                    )
                    Text(
                        text = "v1.0 30-07-2026 by claudemods",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // --- SECTION 1: SHIELD & DISPLAY CONTROLS ---
            SectionHeader("Privacy & Viewing Mode")

            // 1. Ad & Tracker Shield Toggle
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Ad & Tracker Shield",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (blockedCount > 0) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text("$blockedCount blocked", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(
                                text = if (adBlockerEnabled) "Blocking ads & trackers" else "Shield disabled",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = adBlockerEnabled,
                        onCheckedChange = {
                            onToggleAdBlocker()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("ad_blocker_switch")
                    )
                }
            }

            // 2. Desktop Site Toggle
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Computer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Desktop Site",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (activeTab.isDesktopSite) "Full desktop web view active" else "Mobile view",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = activeTab.isDesktopSite,
                        onCheckedChange = {
                            onToggleDesktopSite()
                            onDismiss()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("desktop_site_switch")
                    )
                }
            }

            // 3. Force Web Dark Mode Toggle (Unique Feature)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Web Page Dark View",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (forceWebDarkMode) "Inverting web colors for night reading" else "Standard web colors",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = forceWebDarkMode,
                        onCheckedChange = {
                            onToggleForceWebDarkMode()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("web_dark_mode_switch")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 10.dp))

            // --- SECTION 2: TOOLS & UTILITIES ---
            SectionHeader("Tools & Utilities")

            MenuItemRow(
                icon = Icons.Filled.Add,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Open New Tab",
                testTag = "menu_new_tab_item",
                onClick = {
                    onDismiss()
                    onNewTab()
                }
            )

            MenuItemRow(
                icon = Icons.Filled.TabUnselected,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Recent Tabs",
                testTag = "menu_recent_tabs_item",
                onClick = {
                    onDismiss()
                    onOpenRecentTabs()
                }
            )

            MenuItemRow(
                icon = Icons.Filled.Speed,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Network Speed Test",
                testTag = "menu_speed_test_item",
                onClick = {
                    onDismiss()
                    onOpenSpeedTest()
                }
            )

            // Unique Feature: Clear Web Data & Cache
            MenuItemRow(
                icon = Icons.Filled.CleaningServices,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Clear Web Data & Cookies",
                testTag = "menu_clear_cache_item",
                onClick = {
                    try {
                        WebView(context).clearCache(true)
                        CookieManager.getInstance().removeAllCookies(null)
                        Toast.makeText(context, "Web cache and cookies cleared!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Cleared web cache", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                }
            )

            MenuItemRow(
                icon = Icons.Filled.Share,
                iconTint = MaterialTheme.colorScheme.onSurface,
                label = "Share Page Link",
                testTag = "menu_share_item",
                onClick = {
                    onDismiss()
                    shareUrl(context, activeTab.url, activeTab.title)
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 10.dp))

            // --- SECTION 3: LIBRARY & SAVED ---
            SectionHeader("Saved & History")

            MenuItemRow(
                icon = if (isBookmarked) Icons.Filled.Star else Icons.Outlined.StarOutline,
                iconTint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                label = if (isBookmarked) "Remove Bookmark" else "Add Bookmark",
                testTag = "menu_bookmark_item",
                onClick = {
                    onToggleBookmark()
                    onDismiss()
                }
            )

            MenuItemRow(
                icon = Icons.Filled.History,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Browsing History",
                testTag = "menu_history_item",
                onClick = {
                    onDismiss()
                    onOpenHistory()
                }
            )

            MenuItemRow(
                icon = Icons.Filled.Download,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Downloads",
                testTag = "menu_downloads_item",
                onClick = {
                    onDismiss()
                    onOpenDownloads()
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 10.dp))

            // --- SECTION 4: PREFERENCES & EXIT ---
            SectionHeader("Preferences & Application")

            MenuItemRow(
                icon = Icons.Filled.Language,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Set as Default Browser",
                testTag = "menu_default_browser_item",
                onClick = {
                    onDismiss()
                    makeDefaultBrowser(context)
                }
            )

            // SETTINGS BUTTON (positioned directly above Exit Browser)
            MenuItemRow(
                icon = Icons.Filled.Settings,
                iconTint = MaterialTheme.colorScheme.primary,
                label = "Settings (Theme & Start Page)",
                testTag = "menu_settings_item",
                onClick = {
                    onDismiss()
                    onOpenSettings()
                }
            )

            // EXIT BROWSER BUTTON
            MenuItemRow(
                icon = Icons.Filled.ExitToApp,
                iconTint = MaterialTheme.colorScheme.error,
                label = "Exit Browser",
                testTag = "menu_exit_item",
                onClick = {
                    onDismiss()
                    onExitApp()
                }
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp, top = 2.dp)
    )
}

private fun makeDefaultBrowser(context: Context) {
    Toast.makeText(context, "Opening Android Default Apps settings... Select claude browser as default.", Toast.LENGTH_LONG).show()
    try {
        var launched = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
                if (!roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
                    if (context !is Activity) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    launched = true
                } else {
                    Toast.makeText(context, "claude browser is already set as default browser!", Toast.LENGTH_SHORT).show()
                    return
                }
            }
        }
        if (!launched) {
            val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    } catch (e: Exception) {
        try {
            val intent = Intent("android.settings.MANAGE_DEFAULT_APPS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (ex1: Exception) {
            try {
                val intent = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (ex2: Exception) {
                Toast.makeText(context, "Please open Android Settings > Apps > Default apps", Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
private fun MenuItemRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun shareUrl(context: Context, url: String, title: String) {
    try {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, url)
            putExtra(Intent.EXTRA_TITLE, title)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share link via")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open share menu", Toast.LENGTH_SHORT).show()
    }
}
