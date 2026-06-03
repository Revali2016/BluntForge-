package com.bluntforge.app.data.dao

import androidx.room.*
import com.bluntforge.app.data.models.TagFolder
import kotlinx.coroutines.flow.Flow

@Dao
interface TagFolderDao {
    @Query("SELECT * FROM tag_folders ORDER BY sortOrder ASC")
    fun getAllFolders(): Flow<List<TagFolder>>

    @Query("SELECT * FROM tag_folders ORDER BY sortOrder ASC")
    suspend fun getAllFoldersOnce(): List<TagFolder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: TagFolder)

    @Update
    suspend fun update(folder: TagFolder)

    @Delete
    suspend fun delete(folder: TagFolder)
}
