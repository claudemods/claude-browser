package com.example.ui

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.BookmarksSheet
import com.example.ui.components.BottomIsland
import com.example.ui.components.DownloadsSheet
import com.example.ui.components.HistorySheet
import com.example.ui.components.OverflowMenuSheet
import com.example.ui.components.RecentTabsSheet
import com.example.ui.components.SearchOverlayDialog
import com.example.ui.components.SettingsSheet
import com.example.ui.components.SpeedTestSheet
import com.example.ui.components.TabSwitcherSheet
import com.example.ui.components.TopUrlBar
import com.example.ui.components.WebViewContainer

@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeTab by viewModel.activeTab.collectAsState()
    val isBookmarked by viewModel.isCurrentPageBookmarked.collectAsState()
    val currentTheme by viewModel.appThemeMode.collectAsState()
    val currentStartPage by viewModel.defaultStartPage.collectAsState()
    val adBlockerEnabled by viewModel.adBlockerEnabled.collectAsState()
    val blockedCount by viewModel.blockedTrackersCount.collectAsState()
    val forceWebDarkMode by viewModel.forceWebDarkMode.collectAsState()

    val normalTabs by viewModel.normalTabs.collectAsState()

    val showTabsSheet by viewModel.showTabsSheet.collectAsState()
    val showBookmarksSheet by viewModel.showBookmarksSheet.collectAsState()
    val showHistorySheet by viewModel.showHistorySheet.collectAsState()
    val showDownloadsSheet by viewModel.showDownloadsSheet.collectAsState()
    val showOverflowMenu by viewModel.showOverflowMenu.collectAsState()
    val showSearchOverlay by viewModel.showSearchOverlay.collectAsState()
    val showSpeedTestSheet by viewModel.showSpeedTestSheet.collectAsState()
    val showRecentTabsSheet by viewModel.showRecentTabsSheet.collectAsState()
    val showSettingsSheet by viewModel.showSettingsSheet.collectAsState()

    val bookmarks by viewModel.bookmarks.collectAsState()
    val history by viewModel.history.collectAsState()
    val downloads by viewModel.downloads.collectAsState()
    val recentTabs by viewModel.recentTabs.collectAsState()

    val tabCount = normalTabs.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Search / URL Bar
                TopUrlBar(
                    tab = activeTab,
                    isBookmarked = isBookmarked,
                    onUrlSubmit = { url -> viewModel.openUrl(url) },
                    onToggleBookmark = { viewModel.toggleBookmarkCurrentPage() },
                    onReload = { viewModel.openUrl(activeTab.url) },
                    onOpenSearch = { viewModel.setShowSearchOverlay(true) }
                )

                // Web View Content Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    WebViewContainer(
                        tab = activeTab,
                        adBlockerEnabled = adBlockerEnabled,
                        forceWebDarkMode = forceWebDarkMode,
                        onPageStarted = { url -> viewModel.onPageStarted(url) },
                        onPageFinished = { url, title, canBack, canForward ->
                            viewModel.onPageFinished(url, title, canBack, canForward)
                        },
                        onProgressChanged = { progress -> viewModel.onProgressChanged(progress) },
                        onDownloadTriggered = { fileName, url, size, mime ->
                            viewModel.recordDownload(fileName, url, size, mime)
                        },
                        onTrackerBlocked = { viewModel.incrementBlockedTracker() }
                    )
                }
            }

            // Floating Bottom Island Navigation
            BottomIsland(
                tabCount = tabCount,
                onHomeClick = { viewModel.goHome() },
                onBookmarksClick = { viewModel.setShowBookmarksSheet(true) },
                onSearchClick = { viewModel.setShowSearchOverlay(true) },
                onTabsClick = { viewModel.setShowTabsSheet(true) },
                onMenuClick = { viewModel.setShowOverflowMenu(true) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Search Overlay Dialog
            if (showSearchOverlay) {
                SearchOverlayDialog(
                    initialUrl = activeTab.url,
                    onDismiss = { viewModel.setShowSearchOverlay(false) },
                    onSubmitUrl = { url -> viewModel.openUrl(url) }
                )
            }
        }
    }

    // Modal Bottom Sheets
    if (showTabsSheet) {
        TabSwitcherSheet(
            tabs = normalTabs,
            activeTab = activeTab,
            onSelectTab = { id -> viewModel.selectTab(id) },
            onCloseTab = { id -> viewModel.closeTab(id) },
            onNewTab = { viewModel.addNewTab() },
            onDismiss = { viewModel.setShowTabsSheet(false) }
        )
    }

    if (showBookmarksSheet) {
        BookmarksSheet(
            bookmarks = bookmarks,
            onSelectBookmark = { url ->
                viewModel.openUrl(url)
                viewModel.setShowBookmarksSheet(false)
            },
            onDeleteBookmark = { id -> viewModel.deleteBookmark(id) },
            onDismiss = { viewModel.setShowBookmarksSheet(false) }
        )
    }

    if (showHistorySheet) {
        HistorySheet(
            historyList = history,
            onSelectHistoryUrl = { url ->
                viewModel.openUrl(url)
                viewModel.setShowHistorySheet(false)
            },
            onDeleteHistoryItem = { id -> viewModel.deleteHistoryItem(id) },
            onClearAllHistory = { viewModel.clearHistory() },
            onDismiss = { viewModel.setShowHistorySheet(false) }
        )
    }

    if (showDownloadsSheet) {
        DownloadsSheet(
            downloads = downloads,
            onDeleteDownload = { id -> viewModel.deleteDownload(id) },
            onClearAllDownloads = { viewModel.clearDownloads() },
            onDismiss = { viewModel.setShowDownloadsSheet(false) }
        )
    }

    if (showSpeedTestSheet) {
        SpeedTestSheet(
            onDismiss = { viewModel.setShowSpeedTestSheet(false) }
        )
    }

    if (showRecentTabsSheet) {
        RecentTabsSheet(
            recentTabs = recentTabs,
            onSelectRecentTab = { url ->
                viewModel.openUrl(url)
                viewModel.setShowRecentTabsSheet(false)
            },
            onClearRecentTabs = { viewModel.clearRecentTabs() },
            onDismiss = { viewModel.setShowRecentTabsSheet(false) }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            currentTheme = currentTheme,
            currentStartPage = currentStartPage,
            onSelectTheme = { theme -> viewModel.setAppThemeMode(theme) },
            onSelectStartPage = { url -> viewModel.setDefaultStartPage(url) },
            onDismiss = { viewModel.setShowSettingsSheet(false) }
        )
    }

    if (showOverflowMenu) {
        OverflowMenuSheet(
            activeTab = activeTab,
            isBookmarked = isBookmarked,
            adBlockerEnabled = adBlockerEnabled,
            blockedCount = blockedCount,
            forceWebDarkMode = forceWebDarkMode,
            onToggleAdBlocker = { viewModel.toggleAdBlocker() },
            onToggleForceWebDarkMode = { viewModel.toggleForceWebDarkMode() },
            onOpenHistory = { viewModel.setShowHistorySheet(true) },
            onOpenDownloads = { viewModel.setShowDownloadsSheet(true) },
            onOpenSpeedTest = { viewModel.setShowSpeedTestSheet(true) },
            onOpenRecentTabs = { viewModel.setShowRecentTabsSheet(true) },
            onOpenSettings = { viewModel.setShowSettingsSheet(true) },
            onToggleBookmark = { viewModel.toggleBookmarkCurrentPage() },
            onToggleDesktopSite = { viewModel.toggleDesktopSite() },
            onNewTab = { viewModel.addNewTab() },
            onExitApp = {
                (context as? Activity)?.finishAndRemoveTask()
            },
            onDismiss = { viewModel.setShowOverflowMenu(false) }
        )
    }
}
