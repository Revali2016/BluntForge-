package com.bluntforge.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,                   // Chinese name
    val nameEn: String,                 // English name
    val nameJa: String? = null,         // Japanese name (fallback to nameEn)
    val nameKo: String? = null,         // Korean name (fallback to nameEn)
    val color: String,                  // hex color, no #
    val sortOrder: Int = 0,             // sort weight
    val isPreset: Boolean = false,      // preset tags cannot be deleted
    val folderId: String? = null        // TagFolder id, null = uncategorized
) {
    /** Returns localized display name for the given language */
    fun localizedName(language: String): String = when (language) {
        "zh" -> name
        "ja" -> nameJa ?: nameEn
        "ko" -> nameKo ?: nameEn
        else -> nameEn
    }
}
