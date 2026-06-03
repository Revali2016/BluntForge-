package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.Tag
import com.bluntforge.app.data.models.TagFolder
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import com.bluntforge.app.ui.theme.parseHexColor
import kotlinx.coroutines.launch

/**
 * Tag management screen: grouped by folder, with CRUD operations.
 * Mirrors the iOS TagManageView.swift.
 */
@Composable
fun TagManageScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val lm = LocalizationManager
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val tags by database.tagDao().getAllTags().collectAsState(initial = emptyList())
    val folders by database.tagFolderDao().getAllFolders().collectAsState(initial = emptyList())

    var showForm by remember { mutableStateOf(false) }
    var formMode by remember { mutableStateOf<TagFormMode>(TagFormMode.Create) }
    var tagToDelete by remember { mutableStateOf<Tag?>(null) }
    var showDeleteAlert by remember { mutableStateOf(false) }

    // Group tags by folder
    val groupedTags = remember(tags, folders) {
        val groups = mutableListOf<Pair<TagFolder?, List<Tag>>>()
        folders.forEach { folder ->
            val t = tags.filter { it.folderId == folder.id }
            if (t.isNotEmpty()) groups.add(folder to t)
        }
        val unassigned = tags.filter { it.folderId == null }
        if (unassigned.isNotEmpty()) groups.add(null to unassigned)
        groups
    }

    Column(modifier = Modifier.fillMaxSize().background(lm.backgroundColor)) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = lm.primaryColor)
            }
            Text(
                text = when (lm.currentLanguage) {
                    "zh" -> "标签管理"
                    "ja" -> "タグ管理"
                    "ko" -> "태그 관리"
                    else -> "Tag Management"
                },
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                formMode = TagFormMode.Create
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = lm.primaryColor)
            }
        }

        // Tag list
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            groupedTags.forEach { (folder, tagList) ->
                // Section header
                item {
                    Text(
                        text = folder?.localizedName(lm.currentLanguage) ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.primaryColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                items(tagList) { tag ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                formMode = TagFormMode.Edit(tag)
                                showForm = true
                            }
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(tag.color))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = tag.localizedName(lm.currentLanguage),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = fontFamily(lm.useSerifFont),
                            color = lm.textColor,
                            modifier = Modifier.weight(1f)
                        )
                        if (tag.isPreset) {
                            Text(
                                text = when (lm.currentLanguage) {
                                    "zh" -> "预设"
                                    "ja" -> "プリセット"
                                    "ko" -> "프리셋"
                                    else -> "Preset"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = fontFamily(lm.useSerifFont),
                                color = lm.secondaryTextColor,
                                modifier = Modifier
                                    .background(
                                        lm.secondaryTextColor.copy(alpha = 0.12f),
                                        RoundedCornerShape(20.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = lm.secondaryTextColor.copy(alpha = 0.4f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    // Tag form dialog
    if (showForm) {
        TagFormDialog(
            mode = formMode,
            folders = folders,
            database = database,
            onDismiss = { showForm = false },
            lm = lm,
            context = context
        )
    }

    // Delete confirmation
    if (showDeleteAlert && tagToDelete != null) {
        Dialog(
            onDismissRequest = {
                showDeleteAlert = false
                tagToDelete = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(lm.backgroundColor)
                    .systemBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "${when (lm.currentLanguage) {
                        "zh" -> "确定删除标签"
                        "ja" -> "タグを削除しますか？"
                        "ko" -> "태그를 삭제하시겠습니까?"
                        else -> "Delete tag"
                    }}「${tagToDelete!!.localizedName(lm.currentLanguage)}」？",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.textColor,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    when (lm.currentLanguage) {
                        "zh" -> "关联的已完成会话不受影响"
                        "ja" -> "完了済みセッションには影響しません"
                        "ko" -> "완료된 세션에는 영향이 없습니다"
                        else -> "Completed sessions are unaffected"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
                Button(
                    onClick = {
                        scope.launch {
                            database.tagDao().delete(tagToDelete!!)
                        }
                        showDeleteAlert = false
                        tagToDelete = null
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        when (lm.currentLanguage) {
                            "zh" -> "删除"
                            "ja" -> "削除"
                            "ko" -> "삭제"
                            else -> "Delete"
                        },
                        fontFamily = fontFamily(lm.useSerifFont)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = {
                    showDeleteAlert = false
                    tagToDelete = null
                }) {
                    Text(
                        when (lm.currentLanguage) {
                            "zh" -> "取消"
                            "ja" -> "キャンセル"
                            "ko" -> "취소"
                            else -> "Cancel"
                        },
                        color = lm.secondaryTextColor
                    )
                }
            }
        }
    }
}
