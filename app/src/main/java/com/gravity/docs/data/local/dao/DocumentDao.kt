package com.gravity.docs.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gravity.docs.data.local.entity.CommentEntity
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.local.entity.DocumentTabEntity
import com.gravity.docs.data.local.entity.VersionSnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    // --- Documents ---
    @Query("SELECT * FROM documents WHERE isTrashed = 0 ORDER BY lastOpenedAt DESC")
    fun observeRecentDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isTrashed = 0 AND isStarred = 1 ORDER BY updatedAt DESC")
    fun observeStarredDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isTrashed = 1 ORDER BY trashedAt DESC")
    fun observeTrashedDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT DISTINCT d.* FROM documents d LEFT JOIN document_tabs t ON d.id = t.documentId WHERE d.isTrashed = 0 AND (d.title LIKE '%' || :query || '%' OR d.previewSnippet LIKE '%' || :query || '%' OR d.folderName LIKE '%' || :query || '%' OR t.contentHtml LIKE '%' || :query || '%') ORDER BY d.lastOpenedAt DESC")
    fun searchDocuments(query: String): Flow<List<DocumentEntity>>


    @Query("SELECT DISTINCT d.* FROM documents d INNER JOIN document_tabs t ON d.id = t.documentId WHERE d.isTrashed = 0 AND d.id != :docId AND t.contentHtml LIKE '%gravity://doc/' || :docId || '%'")
    fun observeBacklinks(docId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: String): DocumentEntity?


    @Query("SELECT DISTINCT d.* FROM documents d INNER JOIN document_tabs t ON d.id = t.documentId WHERE d.isTrashed = 0 AND d.id != :docId AND t.contentHtml LIKE '%gravity://doc/' || :docId || '%'")
    fun observeBacklinks(docId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    fun observeDocumentById(id: String): Flow<DocumentEntity?>

    @Query("SELECT * FROM documents")
    suspend fun getAllDocumentsOnce(): List<DocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity)

    @Update
    suspend fun updateDocument(doc: DocumentEntity)

    @Delete
    suspend fun deleteDocumentPermanently(doc: DocumentEntity)

    @Query("DELETE FROM documents WHERE isTrashed = 1 AND trashedAt IS NOT NULL AND trashedAt < :cutoffTimestamp")
    suspend fun purgeOldTrash(cutoffTimestamp: Long)

    @Query("DELETE FROM documents WHERE isTrashed = 1")
    suspend fun emptyTrash()

    // --- Document Tabs ---
    @Query("SELECT * FROM document_tabs WHERE documentId = :documentId ORDER BY sortOrder ASC")
    fun observeTabsForDocument(documentId: String): Flow<List<DocumentTabEntity>>

    @Query("SELECT * FROM document_tabs WHERE documentId = :documentId ORDER BY sortOrder ASC")
    suspend fun getTabsForDocumentOnce(documentId: String): List<DocumentTabEntity>

    @Query("SELECT * FROM document_tabs")
    suspend fun getAllTabsOnce(): List<DocumentTabEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTab(tab: DocumentTabEntity)

    @Update
    suspend fun updateTab(tab: DocumentTabEntity)

    @Delete
    suspend fun deleteTab(tab: DocumentTabEntity)

    // --- Comments ---
    @Query("SELECT * FROM document_comments WHERE documentId = :documentId ORDER BY createdAt DESC")
    fun observeComments(documentId: String): Flow<List<CommentEntity>>

    @Query("SELECT * FROM document_comments")
    suspend fun getAllCommentsOnce(): List<CommentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Update
    suspend fun updateComment(comment: CommentEntity)

    @Delete
    suspend fun deleteComment(comment: CommentEntity)

    // --- Version Snapshots ---
    @Query("SELECT * FROM version_snapshots WHERE documentId = :documentId ORDER BY createdAt DESC LIMIT 30")
    fun observeSnapshots(documentId: String): Flow<List<VersionSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: VersionSnapshotEntity)

    @Delete
    suspend fun deleteSnapshot(snapshot: VersionSnapshotEntity)
}
