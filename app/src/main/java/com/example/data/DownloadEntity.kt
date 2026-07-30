package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val url: String,
    val filePath: String? = null,
    val fileSize: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val mimeType: String? = null
)
