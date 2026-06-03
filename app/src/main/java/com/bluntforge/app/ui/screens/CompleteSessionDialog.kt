package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.TagFolder
import com.bluntforge.app.data.models.WorkSession
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import com.bluntforge.app.ui.theme.parseHexColor

/**
 * Completion dialog: tag selection + note.
 * Mirrors the iOS CompleteSessionSheet.swift.
 */
@Composable
fun CompleteSessionDialog(
    database: AppDatabase,
    session: WorkSession,
    onComplete: (String?, String?) -> Unit,
    onDismiss: () -> Unit,
    lm: LocalizationManager
) {
    val allTags by database.tagDao().getAllTags().collectAsState(initial = emptyList())
    val folders by database.tagFolderDao().getAllFolders().collectAsState(initial = emptyList())

    var selectedTag by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }

    // Group tags by folder
    val groupedTags = remember(allTags, folders) {
        val groups = mutableListOf<Pair<TagFolder?, List<com.bluntforge.app.data.models.Tag>>>()
        folders.forEach { folder ->
            val t = allTags.filter { it.folderId == folder.id }
            if (t.isNotEmpty()) {
                groups.add(folder to t)
            }
        }
        val unassigned = allTags.filter { it.folderId == null }
        if (unassigned.isNotEmpty()) {
            groups.add(null to unassigned)
        }
        groups
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(lm.backgroundColor)
                .systemBarsPadding()
        ) {
            // Title
            val titleText = when (lm.currentLanguage) {
                "zh" -> "这个属于？"
                "ja" -> "カテゴリーは？"
                "ko" -> "어떤 카테고리인가요?"
                else -> "What category?"
            }
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 20.dp, bottom = 12.dp)
            )

            // Tags scrollable area
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                groupedTags.forEach { (folder, tags) ->
                    // Folder header
                    if (folder != null) {
                        item {
                            Text(
                                text = folder.localizedName(lm.currentLanguage),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = fontFamily(lm.useSerifFont),
                                color = lm.secondaryTextColor,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Tag grid rows (4 columns)
                    val rows = tags.chunked(4)
                    rows.forEach { row ->
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                row.forEach { tag ->
                                    TagSelectItem(
                                        tag = tag,
                                        isSelected = selectedTag == tag.name,
                                        onClick = {
                                            selectedTag = if (selectedTag == tag.name) null else tag.name
                                        },
                                        lm = lm,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                // Fill empty slots
                                repeat(4 - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }

                // Note field
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    val noteHint = when (lm.currentLanguage) {
                        "zh" -> "记一句复盘…"
                        "ja" -> "振り返りを記入…"
                        "ko" -> "회고 작성…"
                        else -> "Write a reflection…"
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = {
                            Text(noteHint, fontFamily = fontFamily(lm.useSerifFont))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = lm.cardBackgroundColor,
                            unfocusedContainerColor = lm.cardBackgroundColor,
                            focusedTextColor = lm.textColor,
                            unfocusedTextColor = lm.textColor
                        ),
                        minLines = 2,
                        maxLines = 5
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // Finish button
            val finishLabel = when (lm.currentLanguage) {
                "zh" -> "结束任务"
                "ja" -> "終了"
                "ko" -> "종료"
                else -> "Finish"
            }
            Button(
                onClick = {
                    val trimmedNote = note.trim().ifEmpty { null }
                    onComplete(selectedTag, trimmedNote)
                },
                enabled = selectedTag != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTag != null) lm.primaryColor else Color.Gray,
                    disabledContainerColor = Color.Gray
                )
            ) {
                Text(
                    text = finishLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.buttonTextColor
                )
            }
        }
    }
}

@Composable
private fun TagSelectItem(
    tag: com.bluntforge.app.data.models.Tag,
    isSelected: Boolean,
    onClick: () -> Unit,
    lm: LocalizationManager,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(parseHexColor(tag.color)),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = tag.localizedName(lm.currentLanguage),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.textColor,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
