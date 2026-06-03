package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.Tag
import com.bluntforge.app.data.models.TagFolder
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.contrastingTextForHex
import com.bluntforge.app.ui.theme.fontFamily
import com.bluntforge.app.ui.theme.parseHexColor
import kotlinx.coroutines.launch

sealed class TagFormMode {
    data object Create : TagFormMode()
    data class Edit(val tag: Tag) : TagFormMode()
}

/**
 * Tag create/edit form dialog.
 * Mirrors the iOS TagFormSheet.swift.
 */
@Composable
fun TagFormDialog(
    mode: TagFormMode,
    folders: List<TagFolder>,
    database: AppDatabase,
    onDismiss: () -> Unit,
    lm: LocalizationManager,
    context: android.content.Context
) {
    val scope = rememberCoroutineScope()
    val allTags by database.tagDao().getAllTags().collectAsState(initial = emptyList())

    val colorOptions = listOf(
        "FF6B6B" to "红", "FF9F43" to "橙", "FECA57" to "黄", "48DBFB" to "绿",
        "0ABDE3" to "青", "54A0FF" to "蓝", "5F27CD" to "紫", "FF9FF3" to "粉",
        "CA8A4C" to "棕", "747D8C" to "灰", "1DD1A1" to "翠", "EE5A6F" to "玫",
    )

    val (initialName, initialNameEn, initialColor, initialFolderId) = when (mode) {
        is TagFormMode.Create -> listOf("", "", colorOptions.first().first, folders.firstOrNull()?.id)
        is TagFormMode.Edit -> listOf(
            mode.tag.name,
            mode.tag.nameEn,
            mode.tag.color,
            mode.tag.folderId
        )
    }

    var name by remember { mutableStateOf(initialName as String) }
    var nameEn by remember { mutableStateOf(initialNameEn as String) }
    var selectedColor by remember { mutableStateOf(initialColor as String) }
    var selectedFolderId by remember { mutableStateOf(initialFolderId as String?) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(lm.backgroundColor)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Title
            val titleText = when (mode) {
                is TagFormMode.Create -> when (lm.currentLanguage) {
                    "zh" -> "新建标签"
                    "ja" -> "新規タグ"
                    "ko" -> "새 태그"
                    else -> "New Tag"
                }
                is TagFormMode.Edit -> when (lm.currentLanguage) {
                    "zh" -> "编辑标签"
                    "ja" -> "タグを編集"
                    "ko" -> "태그 편집"
                    else -> "Edit Tag"
                }
            }
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Name field
            Text(
                text = when (lm.currentLanguage) {
                    "zh" -> "标签名称"
                    "ja" -> "タグ名"
                    "ko" -> "태그 이름"
                    else -> "Tag Name"
                },
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.secondaryTextColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = lm.cardBackgroundColor,
                    unfocusedContainerColor = lm.cardBackgroundColor,
                    focusedTextColor = lm.textColor,
                    unfocusedTextColor = lm.textColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // English name field
            Text(
                text = when (lm.currentLanguage) {
                    "zh" -> "英文名（可选）"
                    "ja" -> "英語名（任意）"
                    "ko" -> "영문 이름 (선택)"
                    else -> "English Name (optional)"
                },
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.secondaryTextColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = nameEn,
                onValueChange = { nameEn = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = lm.cardBackgroundColor,
                    unfocusedContainerColor = lm.cardBackgroundColor,
                    focusedTextColor = lm.textColor,
                    unfocusedTextColor = lm.textColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Folder selection
            if (folders.isNotEmpty()) {
                Text(
                    text = "标签夹",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(folders) { folder ->
                        FilterChip(
                            selected = selectedFolderId == folder.id,
                            onClick = { selectedFolderId = folder.id },
                            label = {
                                Text(
                                    folder.localizedName(lm.currentLanguage),
                                    fontFamily = fontFamily(lm.useSerifFont)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = lm.primaryColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Color picker
            Text(
                text = when (lm.currentLanguage) {
                    "zh" -> "颜色"
                    "ja" -> "色"
                    "ko" -> "색상"
                    else -> "Color"
                },
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.secondaryTextColor
            )
            Spacer(modifier = Modifier.height(8.dp))

            val colorColumns = 4
            val colorRows = colorOptions.chunked(colorColumns)
            colorRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { (hex, _) ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == hex) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = contrastingTextForHex(hex),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    // Fill empty
                    repeat(colorColumns - row.size) {
                        Spacer(modifier = Modifier.size(44.dp))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save button
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) return@Button
                    val trimmedNameEn = nameEn.trim()

                    scope.launch {
                        when (mode) {
                            is TagFormMode.Create -> {
                                val maxOrder = allTags.filter { it.folderId == selectedFolderId }
                                    .maxOfOrNull { it.sortOrder } ?: -1
                                val tag = Tag(
                                    name = trimmedName,
                                    nameEn = trimmedNameEn.ifEmpty { trimmedName },
                                    color = selectedColor,
                                    sortOrder = maxOrder + 1,
                                    isPreset = false,
                                    folderId = selectedFolderId,
                                    nameJa = null,
                                    nameKo = null
                                )
                                database.tagDao().insert(tag)
                            }
                            is TagFormMode.Edit -> {
                                val updated = mode.tag.copy(
                                    name = trimmedName,
                                    nameEn = trimmedNameEn.ifEmpty { trimmedName },
                                    color = selectedColor,
                                    folderId = selectedFolderId
                                )
                                database.tagDao().update(updated)
                            }
                        }
                    }
                    onDismiss()
                },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (name.trim().isNotEmpty()) lm.primaryColor else Color.Gray,
                    disabledContainerColor = Color.Gray
                )
            ) {
                Text(
                    text = when (lm.currentLanguage) {
                        "zh" -> "保存"
                        "ja" -> "保存"
                        "ko" -> "저장"
                        else -> "Save"
                    },
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.buttonTextColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterHorizontally)) {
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
