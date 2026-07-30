package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BookmarkEntity
import com.example.data.DownloadEntity
import com.example.data.HistoryEntity
import com.example.data.BrowserRepository
import com.example.model.TabItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.ui.theme.AppThemeMode

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BrowserRepository

    init {
        val dao = AppDatabase.getDatabase(application).browserDao()
        repository = BrowserRepository(dao)
    }

    // App Settings State
    private val _appThemeMode = MutableStateFlow(AppThemeMode.SLATE_DARK)
    val appThemeMode: StateFlow<AppThemeMode> = _appThemeMode.asStateFlow()

    private val _defaultStartPage = MutableStateFlow(TabItem.STARTPAGE_URL)
    val defaultStartPage: StateFlow<String> = _defaultStartPage.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    // Privacy Shield State
    private val _adBlockerEnabled = MutableStateFlow(true)
    val adBlockerEnabled: StateFlow<Boolean> = _adBlockerEnabled.asStateFlow()

    private val _blockedTrackersCount = MutableStateFlow(0)
    val blockedTrackersCount: StateFlow<Int> = _blockedTrackersCount.asStateFlow()

    // Tabs management
    private val _normalTabs = MutableStateFlow<List<TabItem>>(listOf(TabItem()))
    val normalTabs: StateFlow<List<TabItem>> = _normalTabs.asStateFlow()

    private val _activeNormalTabId = MutableStateFlow<String?>(_normalTabs.value.first().id)

    // Force Web Dark Mode feature
    private val _forceWebDarkMode = MutableStateFlow(false)
    val forceWebDarkMode: StateFlow<Boolean> = _forceWebDarkMode.asStateFlow()

    val activeTab: StateFlow<TabItem> = MutableStateFlow(_normalTabs.value.first()).apply {
        viewModelScope.launch {
            combine(_normalTabs, _activeNormalTabId) { tabs, activeId ->
                if (tabs.isEmpty()) {
                    val newTab = TabItem(url = _defaultStartPage.value)
                    _normalTabs.value = listOf(newTab)
                    _activeNormalTabId.value = newTab.id
                    newTab
                } else {
                    tabs.firstOrNull { it.id == activeId } ?: tabs.first().also { _activeNormalTabId.value = it.id }
                }
            }.collect { tab ->
                value = tab
            }
        }
    }

    // UI overlays & sheets
    private val _showTabsSheet = MutableStateFlow(false)
    val showTabsSheet = _showTabsSheet.asStateFlow()

    private val _showBookmarksSheet = MutableStateFlow(false)
    val showBookmarksSheet = _showBookmarksSheet.asStateFlow()

    private val _showHistorySheet = MutableStateFlow(false)
    val showHistorySheet = _showHistorySheet.asStateFlow()

    private val _showDownloadsSheet = MutableStateFlow(false)
    val showDownloadsSheet = _showDownloadsSheet.asStateFlow()

    private val _showOverflowMenu = MutableStateFlow(false)
    val showOverflowMenu = _showOverflowMenu.asStateFlow()

    private val _showSearchOverlay = MutableStateFlow(false)
    val showSearchOverlay = _showSearchOverlay.asStateFlow()

    private val _showSpeedTestSheet = MutableStateFlow(false)
    val showSpeedTestSheet = _showSpeedTestSheet.asStateFlow()

    private val _showRecentTabsSheet = MutableStateFlow(false)
    val showRecentTabsSheet = _showRecentTabsSheet.asStateFlow()

    private val _recentTabs = MutableStateFlow<List<TabItem>>(emptyList())
    val recentTabs: StateFlow<List<TabItem>> = _recentTabs.asStateFlow()

    // Database flows
    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadEntity>> = repository.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val isCurrentPageBookmarked: StateFlow<Boolean> = activeTab
        .flatMapLatest { tab -> repository.isBookmarked(tab.url) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Navigation and Tab Actions

    fun openUrl(urlInput: String) {
        val targetUrl = TabItem.buildSearchUrl(urlInput, _defaultStartPage.value)
        updateActiveTab { it.copy(url = targetUrl, isLoading = true) }
        _showSearchOverlay.value = false
    }

    fun goHome() {
        openUrl(_defaultStartPage.value)
    }

    fun updateActiveTab(transform: (TabItem) -> TabItem) {
        _normalTabs.update { tabs ->
            val activeId = _activeNormalTabId.value ?: tabs.firstOrNull()?.id
            if (activeId == null || tabs.isEmpty()) {
                val newTab = transform(TabItem())
                _activeNormalTabId.value = newTab.id
                listOf(newTab)
            } else {
                tabs.map { if (it.id == activeId) transform(it) else it }
            }
        }
    }

    fun onPageStarted(url: String) {
        updateActiveTab { it.copy(url = url, isLoading = true, progress = 0.1f) }
    }

    fun onPageFinished(url: String, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        val displayTitle = title?.takeIf { it.isNotBlank() } ?: url
        updateActiveTab {
            it.copy(
                url = url,
                title = displayTitle,
                isLoading = false,
                progress = 1.0f,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }

        viewModelScope.launch {
            repository.recordHistory(url = url, title = displayTitle)
        }
    }

    fun onProgressChanged(progress: Float) {
        updateActiveTab { it.copy(progress = progress, isLoading = progress < 1.0f) }
    }

    // Tab switcher actions
    fun addNewTab(initialUrl: String = _defaultStartPage.value) {
        val newTab = TabItem(
            url = initialUrl,
            title = if (initialUrl == _defaultStartPage.value) "Startpage Search" else initialUrl
        )

        _normalTabs.update { it + newTab }
        _activeNormalTabId.value = newTab.id
        _showTabsSheet.value = false
    }

    fun closeTab(tabId: String) {
        _normalTabs.update { tabs ->
            val closing = tabs.find { it.id == tabId }
            if (closing != null) {
                _recentTabs.update { current -> (listOf(closing) + current.filter { it.url != closing.url }).take(20) }
            }
            val remaining = tabs.filter { it.id != tabId }
            if (remaining.isEmpty()) {
                val defaultTab = TabItem()
                _activeNormalTabId.value = defaultTab.id
                listOf(defaultTab)
            } else {
                if (_activeNormalTabId.value == tabId) {
                    _activeNormalTabId.value = remaining.lastOrNull()?.id
                }
                remaining
            }
        }
    }

    fun selectTab(tabId: String) {
        _activeNormalTabId.value = tabId
        _showTabsSheet.value = false
    }

    fun toggleForceWebDarkMode() {
        _forceWebDarkMode.value = !_forceWebDarkMode.value
    }

    // Bookmark actions
    fun toggleBookmarkCurrentPage() {
        val current = activeTab.value
        viewModelScope.launch {
            if (isCurrentPageBookmarked.value) {
                repository.deleteBookmark(current.url)
            } else {
                repository.addBookmark(url = current.url, title = current.title)
            }
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { repository.deleteBookmarkById(id) }
    }

    // History actions
    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryById(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    // Downloads actions
    fun recordDownload(fileName: String, url: String, fileSize: Long, mimeType: String?) {
        viewModelScope.launch {
            repository.addDownload(fileName, url, fileSize, mimeType)
        }
    }

    fun deleteDownload(id: Long) {
        viewModelScope.launch { repository.deleteDownloadById(id) }
    }

    fun clearDownloads() {
        viewModelScope.launch { repository.clearDownloads() }
    }

    fun toggleDesktopSite() {
        updateActiveTab { it.copy(isDesktopSite = !it.isDesktopSite) }
        _showOverflowMenu.value = false
    }

    // Sheet visibility setters
    fun setShowTabsSheet(show: Boolean) { _showTabsSheet.value = show }
    fun setShowBookmarksSheet(show: Boolean) { _showBookmarksSheet.value = show }
    fun setShowHistorySheet(show: Boolean) { _showHistorySheet.value = show }
    fun setShowDownloadsSheet(show: Boolean) { _showDownloadsSheet.value = show }
    fun setShowOverflowMenu(show: Boolean) { _showOverflowMenu.value = show }
    fun setShowSearchOverlay(show: Boolean) { _showSearchOverlay.value = show }
    fun setShowSpeedTestSheet(show: Boolean) { _showSpeedTestSheet.value = show }
    fun setShowRecentTabsSheet(show: Boolean) { _showRecentTabsSheet.value = show }
    fun setShowSettingsSheet(show: Boolean) { _showSettingsSheet.value = show }

    fun setAppThemeMode(mode: AppThemeMode) {
        _appThemeMode.value = mode
    }

    fun setDefaultStartPage(url: String) {
        _defaultStartPage.value = url
    }

    fun toggleAdBlocker() {
        _adBlockerEnabled.value = !_adBlockerEnabled.value
    }

    fun incrementBlockedTracker() {
        _blockedTrackersCount.update { it + 1 }
    }

    fun clearRecentTabs() {
        _recentTabs.value = emptyList()
    }
}
