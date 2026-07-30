package com.example.model

import java.util.UUID

data class TabItem(
    val id: String = UUID.randomUUID().toString(),
    val url: String = STARTPAGE_URL,
    val title: String = "Startpage Search",
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isDesktopSite: Boolean = false,
    val faviconUrl: String? = null
) {
    companion object {
        const val STARTPAGE_URL = "https://www.startpage.com"
        
        fun buildSearchUrl(query: String, defaultStartPage: String = STARTPAGE_URL): String {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return defaultStartPage
            
            // If it looks like a URL with scheme or host/domain
            return if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("about:")) {
                trimmed
            } else if (trimmed.contains(".") && !trimmed.contains(" ") && trimmed.indexOf(".") > 0 && trimmed.indexOf(".") < trimmed.length - 1) {
                "https://$trimmed"
            } else {
                val encoded = java.net.URLEncoder.encode(trimmed, "UTF-8")
                when {
                    defaultStartPage.contains("google") -> "https://www.google.com/search?q=$encoded"
                    defaultStartPage.contains("duckduckgo") -> "https://duckduckgo.com/?q=$encoded"
                    defaultStartPage.contains("bing") -> "https://www.bing.com/search?q=$encoded"
                    else -> "https://www.startpage.com/sp/search?query=$encoded"
                }
            }
        }
    }
}
