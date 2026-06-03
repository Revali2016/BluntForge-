package com.bluntforge.app.data

import com.bluntforge.app.data.models.Tag
import com.bluntforge.app.data.models.TagFolder

/**
 * Preset tag folders and tags seeded on first launch.
 * Mirrors the iOS SeedData.swift exactly.
 */
object SeedData {
    data class FolderDef(
        val name: String, val nameEn: String, val sortOrder: Int,
        val nameJa: String?, val nameKo: String?
    )
    data class TagDef(
        val name: String, val nameEn: String, val color: String,
        val sortOrder: Int, val folderIndex: Int,
        val nameJa: String?, val nameKo: String?
    )

    private val presetFolders = listOf(
        FolderDef("学习力", "Learning", 0, "学習", "학습"),
        FolderDef("创作力", "Creation", 1, "創作", "창작"),
        FolderDef("行动力", "Action", 2, "行動", "행동"),
        FolderDef("生活力", "Lifestyle", 3, "生活", "생활"),
        FolderDef("工作力", "Work", 4, "仕事", "업무"),
        FolderDef("通用", "General", 5, "一般", "일반"),
    )

    private val presetTags = listOf(
        // Learning (0)
        TagDef("学习", "Study", "4A90D9", 0, 0, "勉強", "공부"),
        TagDef("阅读", "Reading", "8E44AD", 1, 0, "読書", "독서"),
        TagDef("语言", "Language", "F39C12", 2, 0, "言語", "언어"),
        // Creation (1)
        TagDef("写作", "Writing", "E67E22", 0, 1, "執筆", "작문"),
        TagDef("编程", "Coding", "2C3E50", 1, 1, "プログラミング", "코딩"),
        TagDef("设计", "Design", "1ABC9C", 2, 1, "デザイン", "디자인"),
        TagDef("绘画", "Drawing", "E91E63", 3, 1, "絵画", "그림"),
        // Action (2)
        TagDef("运动", "Sports", "27AE60", 0, 2, "運動", "운동"),
        TagDef("专注", "Focus", "3498DB", 1, 2, "集中", "집중"),
        TagDef("冥想", "Meditation", "9B59B6", 2, 2, "瞑想", "명상"),
        // Lifestyle (3)
        TagDef("练字", "Calligraphy", "D35400", 0, 3, "習字", "서예"),
        TagDef("音乐", "Music", "FF5722", 1, 3, "音楽", "음악"),
        TagDef("家务", "Chores", "607D8B", 2, 3, "家事", "집안일"),
        TagDef("社交", "Social", "00BCD4", 3, 3, "交流", "사교"),
        // Work (4)
        TagDef("工作", "Work", "54A0FF", 0, 4, "仕事", "업무"),
        TagDef("会议", "Meeting", "FF9F43", 1, 4, "会議", "회의"),
        TagDef("复盘", "Review", "1DD1A1", 2, 4, "振り返り", "회고"),
        TagDef("理财", "Finance", "CA8A4C", 3, 4, "資産管理", "재테크"),
        // General (5)
        TagDef("其他", "Other", "95A5A6", 0, 5, "その他", "기타"),
    )

    suspend fun seedIfNeeded(database: AppDatabase) {
        val folderDao = database.tagFolderDao()
        val tagDao = database.tagDao()

        val existingFolders = folderDao.getAllFoldersOnce()
        if (existingFolders.isNotEmpty()) return

        // Insert folders
        val folderIds = presetFolders.map { folder ->
            val f = TagFolder(
                name = folder.name,
                nameEn = folder.nameEn,
                sortOrder = folder.sortOrder,
                isPreset = true,
                nameJa = folder.nameJa,
                nameKo = folder.nameKo
            )
            folderDao.insert(f)
            f.id
        }

        // Insert tags
        presetTags.forEach { tag ->
            val t = Tag(
                name = tag.name,
                nameEn = tag.nameEn,
                color = tag.color,
                sortOrder = tag.sortOrder,
                isPreset = true,
                folderId = folderIds[tag.folderIndex],
                nameJa = tag.nameJa,
                nameKo = tag.nameKo
            )
            tagDao.insert(t)
        }
    }
}
