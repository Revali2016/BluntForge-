package com.bluntforge.app.data.dao

import androidx.room.*
import com.bluntforge.app.data.models.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY sortOrder ASC")
    fun getAllTags(): Flow<List<Tag>>

    @Query("SELECT * FROM tags ORDER BY sortOrder ASC")
    suspend fun getAllTagsOnce(): List<Tag>

    @Query("SELECT * FROM tags WHERE folderId = :folderId ORDER BY sortOrder ASC")
    fun getTagsByFolder(folderId: String): Flow<List<Tag>>

    @Query("SELECT MAX(sortOrder) FROM tags WHERE folderId = :folderId")
    suspend fun getMaxSortOrder(folderId: String?): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: Tag)

    @Update
    suspend fun update(tag: Tag)

    @Delete
    suspend fun delete(tag: Tag)
}
