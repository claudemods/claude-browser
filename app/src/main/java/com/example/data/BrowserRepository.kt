package com.example.data

import kotlinx.coroutines.flow.Flow

class BrowserRepository(private val dao: BrowserDao) {
    val bookmarks: Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    val history: Flow<List<HistoryEntity>> = dao.getAllHistory()
    val downloads: Flow<List<DownloadEntity>> = dao.getAllDownloads()

    fun isBookmarked(url: String): Flow<Boolean> = dao.isBookmarked(url)

    suspend fun addBookmark(url: String, title: String, faviconUrl: String? = null) {
        dao.insertBookmark(BookmarkEntity(url = url, title = title.ifBlank { url }, faviconUrl = faviconUrl))
    }

    suspend fun deleteBookmark(url: String) {
        dao.deleteBookmarkByUrl(url)
    }

    suspend fun deleteBookmarkById(id: Long) {
        dao.deleteBookmarkById(id)
    }

    suspend fun recordHistory(url: String, title: String) {
        if (url.isNotBlank() && !url.startsWith("about:") && url != "https://www.startpage.com/") {
            dao.insertHistory(HistoryEntity(url = url, title = title.ifBlank { url }))
        }
    }

    suspend fun deleteHistoryById(id: Long) {
        dao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        dao.clearAllHistory()
    }

    fun searchHistory(query: String): Flow<List<HistoryEntity>> = dao.searchHistory(query)

    suspend fun addDownload(fileName: String, url: String, fileSize: Long, mimeType: String?) {
        dao.insertDownload(
            DownloadEntity(
                fileName = fileName,
                url = url,
                fileSize = fileSize,
                mimeType = mimeType
            )
        )
    }

    suspend fun deleteDownloadById(id: Long) {
        dao.deleteDownloadById(id)
    }

    suspend fun clearDownloads() {
        dao.clearAllDownloads()
    }
}
