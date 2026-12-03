package com.gravity.docs.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled document",
    val previewSnippet: String = "",
    val folderName: String = "My Gravity",
    val fileType: String = "GDOC", // GDOC or DOCX
    val isStarred: Boolean = false,
    val isTrashed: Boolean = false,
    val trashedAt: Long? = null,
    val isPageless: Boolean = false,
    val printLayoutEnabled: Boolean = true,
    val pageOrientation: String = "PORTRAIT", // PORTRAIT or LANDSCAPE
    val paperSize: String = "A4", // A4, LETTER, LEGAL
    val pageColorHex: String = "#FFFFFF",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastOpenedAt: Long = System.currentTimeMillis()
)
