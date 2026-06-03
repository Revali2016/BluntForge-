package com.bluntforge.app.data.dao

import androidx.room.*
import com.bluntforge.app.data.models.PlanGroup
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanGroupDao {
    @Query("SELECT * FROM plan_groups ORDER BY sortOrder ASC")
    fun getAllGroups(): Flow<List<PlanGroup>>

    @Query("SELECT * FROM plan_groups ORDER BY sortOrder ASC")
    suspend fun getAllGroupsOnce(): List<PlanGroup>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(group: PlanGroup)

    @Update
    suspend fun update(group: PlanGroup)

    @Delete
    suspend fun delete(group: PlanGroup)
}
