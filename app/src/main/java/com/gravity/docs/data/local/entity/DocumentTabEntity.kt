package com.gravity.docs.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "document_tabs",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("documentId")]
)
data class DocumentTabEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val documentId: String,
    val parentTabId: String? = null, // Non-null for subtabs
    val title: String = "Tab 1",
    val contentHtml: String = "<p><br></p>",
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
