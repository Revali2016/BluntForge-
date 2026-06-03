package com.bluntforge.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

@Entity(tableName = "work_sessions")
data class WorkSession(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,       // null = in progress
    val tagName: String? = null,     // null = uncategorized
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val wasResumed: Boolean = false  // whether started via restart
) {
    /** Computed duration in milliseconds */
    val durationMillis: Long
        get() {
            val end = endTime ?: System.currentTimeMillis()
            return end - startTime
        }
}
