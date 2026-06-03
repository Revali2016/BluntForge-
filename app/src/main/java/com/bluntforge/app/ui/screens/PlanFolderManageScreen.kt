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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.PlanGroup
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import com.bluntforge.app.ui.theme.contrastingTextForHex
import com.bluntforge.app.ui.theme.parseHexColor
import kotlinx.coroutines.launch

/**
 * Plan folder management screen: list, edit name/color, delete.
 * Mirrors the iOS PlanFolderManageView.swift.
 */
@Composable
fun PlanFolderManageScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val lm = LocalizationManager
    val scope = rememberCoroutineScope()
    val groups by database.planGroupDao().getAllGroups().collectAsState(initial = emptyList())
    val allItems by database.planItemDao().getAllItems().collectAsState(initial = emptyList())

    var showAddFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var showConfig by remember { mutableStateOf<PlanGroup?>(null) }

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
                    "zh" -> "任务夹管理"
                    "ja" -> "フォルダ管理"
                    "ko" -> "폴더 관리"
                    else -> "Folder Management"
                },
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showAddFolder = true }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = lm.primaryColor)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(groups) { group ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showConfig = group }
                        .background(lm.cardBackgroundColor, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(group.color))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.textColor,
                        modifier = Modifier.weight(1f)
                    )
                    val count = allItems.count { it.groupID == group.id && !it.isArchived }
                    Text(
                        text = "$count ${when (lm.currentLanguage) {
                            "zh" -> "项"
                            "ja" -> "件"
                            "ko" -> "개"
                            else -> "items"
                        }}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.secondaryTextColor
                    )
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

    // Add folder dialog
    if (showAddFolder) {
        Dialog(
            onDismissRequest = { showAddFolder = false },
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
                    when (lm.currentLanguage) {
                        "zh" -> "新建任务夹"
                        "ja" -> "新規フォルダ"
                        "ko" -> "새 폴더"
                        else -> "New Folder"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.textColor,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    placeholder = {
                        Text(
                            when (lm.currentLanguage) {
                                "zh" -> "任务夹名称"
                                "ja" -> "フォルダ名"
                                "ko" -> "폴더 이름"
                                else -> "Folder Name"
                            },
                            fontFamily = fontFamily(lm.useSerifFont)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = lm.cardBackgroundColor,
                        unfocusedContainerColor = lm.cardBackgroundColor,
                        focusedTextColor = lm.textColor,
                        unfocusedTextColor = lm.textColor
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val t = newFolderName.trim()
                        if (t.isNotEmpty()) {
                            scope.launch {
                                val g = PlanGroup(name = t, sortOrder = groups.size)
                                database.planGroupDao().insert(g)
                            }
                            newFolderName = ""
                            showAddFolder = false
                        }
                    },
                    enabled = newFolderName.trim().isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = lm.primaryColor)
                ) {
                    Text(
                        when (lm.currentLanguage) {
                            "zh" -> "添加"
                            "ja" -> "追加"
                            "ko" -> "추가"
                            else -> "Add"
                        },
                        fontFamily = fontFamily(lm.useSerifFont)
                    )
                }
                TextButton(onClick = { showAddFolder = false }) {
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

    // Config dialog
    showConfig?.let { group ->
        FolderConfigDialog(
            group = group,
            database = database,
            onDismiss = { showConfig = null },
            lm = lm
        )
    }
}

/**
 * Folder name/color configuration dialog.
 * Mirrors the iOS FolderConfigSheet.swift.
 */
@Composable
fun FolderConfigDialog(
    group: PlanGroup,
    database: AppDatabase,
    onDismiss: () -> Unit,
    lm: LocalizationManager
) {
    val scope = rememberCoroutineScope()

    val colorOptions = listOf(
        "FF6B6B", "FF9F43", "FECA57", "48DBFB",
        "0ABDE3", "54A0FF", "5F27CD", "FF9FF3",
        "CA8A4C", "747D8C", "1DD1A1", "EE5A6F",
    )

    var name by remember { mutableStateOf(group.name) }
    var selectedColor by remember { mutableStateOf(group.color) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(lm.backgroundColor)
                .systemBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            Text(
                text = when (lm.currentLanguage) {
                    "zh" -> "编辑"
                    "ja" -> "編集"
                    "ko" -> "편집"
                    else -> "Edit"
                },
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Name field
            Text(
                text = when (lm.currentLanguage) {
                    "zh" -> "任务夹名称"
                    "ja" -> "フォルダ名"
                    "ko" -> "폴더 이름"
                    else -> "Folder Name"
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
                    row.forEach { hex ->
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
                    scope.launch {
                        database.planGroupDao().update(
                            group.copy(name = trimmedName, color = selectedColor)
                        )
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
