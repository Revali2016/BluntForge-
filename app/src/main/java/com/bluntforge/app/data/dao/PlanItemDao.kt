package com.bluntforge.app.data.dao

import androidx.room.*
import com.bluntforge.app.data.models.PlanItem
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanItemDao {
    @Query("SELECT * FROM plan_items ORDER BY sortOrder ASC")
    fun getAllItems(): Flow<List<PlanItem>>

    @Query("SELECT * FROM plan_items WHERE groupID = :groupId AND isArchived = 0 ORDER BY sortOrder ASC")
    fun getItemsByGroup(groupId: String): Flow<List<PlanItem>>

    @Query("SELECT * FROM plan_items WHERE groupID = :groupId AND isArchived = 0 ORDER BY sortOrder ASC")
    suspend fun getItemsByGroupOnce(groupId: String): List<PlanItem>

    @Query("SELECT COUNT(*) FROM plan_items WHERE groupID = :groupId AND isArchived = 0")
    suspend fun getActiveCountByGroup(groupId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PlanItem)

    @Update
    suspend fun update(item: PlanItem)

    @Delete
    suspend fun delete(item: PlanItem)
}
