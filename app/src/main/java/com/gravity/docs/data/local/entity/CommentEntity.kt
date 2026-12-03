 package com.gravity.docs.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "document_comments",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("documentId"), Index("tabId")]
)
data class CommentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val documentId: String,
    val tabId: String,
    val quotedText: String = "",
    val authorName: String = "Me",
    val content: String,
    val repliesJson: String = "[]",
    val isResolved: Boolean = false,
    val isActionItem: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
