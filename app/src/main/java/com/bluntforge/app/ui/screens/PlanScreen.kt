package com.bluntforge.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.PlanGroup
import com.bluntforge.app.data.models.PlanItem
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import com.bluntforge.app.ui.theme.parseHexColor
import kotlinx.coroutines.launch

/**
 * Plan tab: folder list → task list (two-level navigation).
 * Mirrors the iOS PlanView.swift.
 */
@Composable
fun PlanScreen(
    database: AppDatabase
) {
    val lm = LocalizationManager
    val scope = rememberCoroutineScope()
    val groups by database.planGroupDao().getAllGroups().collectAsState(initial = emptyList())
    val allItems by database.planItemDao().getAllItems().collectAsState(initial = emptyList())

    var selectedGroupId by remember { mutableStateOf<String?>(null) }
    var showAddFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var configGroup by remember { mutableStateOf<PlanGroup?>(null) }

    // Navigate into first folder on entry; create default only if DB is truly empty
    LaunchedEffect(Unit) {
        val existing = database.planGroupDao().getAllGroupsOnce()
        if (existing.isEmpty()) {
            val defaultGroup = PlanGroup(
                name = when (lm.currentLanguage) {
                    "zh" -> "默认"
                    "ja" -> "デフォルト"
                    "ko" -> "기본"
                    else -> "Default"
                }
            )
            database.planGroupDao().insert(defaultGroup)
            // The Flow will update, but we know the ID immediately
            selectedGroupId = defaultGroup.id
        } else {
            selectedGroupId = existing.first().id
        }
    }

    // Folder list view
    Box(modifier = Modifier.fillMaxSize().background(lm.backgroundColor)) {
        if (selectedGroupId == null) {
            // Folder selection mode
            FolderListContent(
                groups = groups,
                allItems = allItems,
                onSelectGroup = { selectedGroupId = it.id },
                onConfigGroup = { configGroup = it },
                onAddFolder = { showAddFolder = true },
                onDeleteGroup = { group ->
                    if (groups.size > 1) {
                        scope.launch { database.planGroupDao().delete(group) }
                    }
                },
                lm = lm
            )
        } else {
            // Task list mode
            val group = groups.firstOrNull { it.id == selectedGroupId }
            if (group != null) {
                PlanTaskListContent(
                    group = group,
                    database = database,
                    onBack = { selectedGroupId = null },
                    lm = lm
                )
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

    // Config sheet for folder
    configGroup?.let { group ->
        FolderConfigDialog(
            group = group,
            database = database,
            onDismiss = { configGroup = null },
            lm = lm
        )
    }
}

@Composable
private fun FolderListContent(
    groups: List<PlanGroup>,
    allItems: List<PlanItem>,
    onSelectGroup: (PlanGroup) -> Unit,
    onConfigGroup: (PlanGroup) -> Unit,
    onAddFolder: () -> Unit,
    onDeleteGroup: (PlanGroup) -> Unit,
    lm: LocalizationManager
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = when (lm.currentLanguage) {
                "zh" -> "计划"
                "ja" -> "計画"
                "ko" -> "계획"
                else -> "Plan"
            },
            style = MaterialTheme.typography.titleMedium,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.textColor,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp, bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(groups) { group ->
                FolderRow(
                    group = group,
                    allItems = allItems,
                    onSelectGroup = { onSelectGroup(group) },
                    onConfigGroup = { onConfigGroup(group) },
                    onDeleteGroup = { onDeleteGroup(group) },
                    canDelete = groups.size > 1,
                    lm = lm
                )
            }

            // Add folder button
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAddFolder() }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = lm.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (lm.currentLanguage) {
                            "zh" -> "新建任务夹"
                            "ja" -> "新規フォルダ"
                            "ko" -> "새 폴더"
                            else -> "New Folder"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.primaryColor
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderRow(
    group: PlanGroup,
    allItems: List<PlanItem>,
    onSelectGroup: () -> Unit,
    onConfigGroup: () -> Unit,
    onDeleteGroup: () -> Unit,
    canDelete: Boolean,
    lm: LocalizationManager
) {
    var showMenu by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onSelectGroup,
                    onLongClick = { showMenu = true }
                )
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
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            offset = DpOffset(16.dp, 0.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        when (lm.currentLanguage) {
                            "zh" -> "编辑"
                            "ja" -> "編集"
                            "ko" -> "편집"
                            else -> "Edit"
                        },
                        fontFamily = fontFamily(lm.useSerifFont)
                    )
                },
                onClick = {
                    showMenu = false
                    onConfigGroup()
                },
                leadingIcon = {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            )
            if (canDelete) {
                DropdownMenuItem(
                    text = {
                        Text(
                            when (lm.currentLanguage) {
                                "zh" -> "删除"
                                "ja" -> "削除"
                                "ko" -> "삭제"
                                else -> "Delete"
                            },
                            color = MaterialTheme.colorScheme.error,
                            fontFamily = fontFamily(lm.useSerifFont)
                        )
                    },
                    onClick = {
                        showMenu = false
                        onDeleteGroup()
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun PlanTaskListContent(
    group: PlanGroup,
    database: AppDatabase,
    onBack: () -> Unit,
    lm: LocalizationManager
) {
    val scope = rememberCoroutineScope()
    val items by database.planItemDao().getItemsByGroup(group.id).collectAsState(initial = emptyList())
    val groups by database.planGroupDao().getAllGroups().collectAsState(initial = emptyList())

    var showAddSheet by remember { mutableStateOf(false) }
    var showConfig by remember { mutableStateOf(false) }
    var showMovePicker by remember { mutableStateOf(false) }
    var itemToMove by remember { mutableStateOf<PlanItem?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(lm.backgroundColor)) {
        // Header with back button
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
                text = group.name,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showConfig = true }) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = lm.primaryColor)
            }
            IconButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = lm.primaryColor)
            }
        }

        // Task list or empty state
        if (items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = lm.primaryColor.copy(alpha = 0.35f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = when (lm.currentLanguage) {
                        "zh" -> "还没有计划"
                        "ja" -> "計画はまだありません"
                        "ko" -> "아직 계획이 없습니다"
                        else -> "No plans yet"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor
                )
                Text(
                    text = when (lm.currentLanguage) {
                        "zh" -> "提前规划任务，开工前查看清单"
                        "ja" -> "事前に計画し、開始前にリストを確認"
                        "ko" -> "미리 계획하고, 시작 전에 목록을 확인하세요"
                        else -> "Plan ahead, check your list before starting"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor.copy(alpha = 0.7f)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items) { item ->
                    PlanTaskRow(
                        item = item,
                        onToggleCompleted = {
                            scope.launch {
                                database.planItemDao().update(item.copy(isCompleted = !item.isCompleted))
                            }
                        },
                        onPin = {
                            scope.launch {
                                database.planItemDao().update(
                                    item.copy(isPinned = !item.isPinned)
                                )
                            }
                        },
                        onDelete = {
                            scope.launch { database.planItemDao().delete(item) }
                        },
                        onMoveTo = {
                            itemToMove = item
                            showMovePicker = true
                        },
                        lm = lm
                    )
                }
            }
        }
    }

    // Add task dialog
    if (showAddSheet) {
        AddTaskDialog(
            onAdd = { title ->
                val t = title.trim()
                if (t.isNotEmpty()) {
                    scope.launch {
                        val newItem = PlanItem(title = t, groupID = group.id, sortOrder = items.size)
                        database.planItemDao().insert(newItem)
                    }
                }
                showAddSheet = false
            },
            onDismiss = { showAddSheet = false },
            lm = lm
        )
    }

    // Move to folder picker
    if (showMovePicker && itemToMove != null) {
        MoveToFolderDialog(
            item = itemToMove!!,
            groups = groups,
            onMove = { targetGroupId ->
                scope.launch {
                    database.planItemDao().update(itemToMove!!.copy(groupID = targetGroupId))
                }
                showMovePicker = false
                itemToMove = null
            },
            onDismiss = {
                showMovePicker = false
                itemToMove = null
            },
            lm = lm
        )
    }

    // Config dialog
    if (showConfig) {
        FolderConfigDialog(
            group = group,
            database = database,
            onDismiss = { showConfig = false },
            lm = lm
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlanTaskRow(
    item: PlanItem,
    onToggleCompleted: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
    onMoveTo: () -> Unit,
    lm: LocalizationManager
) {
    var showMenu by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onToggleCompleted,
                    onLongClick = { showMenu = true }
                )
                .background(lm.cardBackgroundColor, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pin indicator
            if (item.isPinned) {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = lm.primaryColor
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            // Checkbox
            if (item.isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = lm.primaryColor,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(2.dp, lm.secondaryTextColor, CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = if (item.isCompleted) lm.secondaryTextColor else lm.textColor,
                textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.weight(1f)
            )
        }

        // Context menu on long-press
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            offset = DpOffset(16.dp, 0.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        if (item.isCompleted)
                            (when (lm.currentLanguage) {
                                "zh" -> "标记未完成"
                                "ja" -> "未完了に戻す"
                                "ko" -> "미완료로 표시"
                                else -> "Mark Incomplete"
                            })
                        else
                            (when (lm.currentLanguage) {
                                "zh" -> "标记完成"
                                "ja" -> "完了"
                                "ko" -> "완료"
                                else -> "Mark Complete"
                            }),
                        fontFamily = fontFamily(lm.useSerifFont)
                    )
                },
                onClick = {
                    showMenu = false
                    onToggleCompleted()
                },
                leadingIcon = {
                    Icon(
                        if (item.isCompleted) Icons.Default.Undo else Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            DropdownMenuItem(
                text = {
                    Text(
                        if (item.isPinned)
                            (when (lm.currentLanguage) {
                                "zh" -> "取消置顶"
                                "ja" -> "ピン解除"
                                "ko" -> "고정 해제"
                                else -> "Unpin"
                            })
                        else
                            (when (lm.currentLanguage) {
                                "zh" -> "置顶"
                                "ja" -> "ピン留め"
                                "ko" -> "고정"
                                else -> "Pin"
                            }),
                        fontFamily = fontFamily(lm.useSerifFont)
                    )
                },
                onClick = {
                    showMenu = false
                    onPin()
                },
                leadingIcon = {
                    Icon(
                        if (item.isPinned) Icons.Default.PushPin else Icons.Default.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
            DropdownMenuItem(
                text = {
                    Text(
                        when (lm.currentLanguage) {
                            "zh" -> "移动到"
                            "ja" -> "移動"
                            "ko" -> "이동"
                            else -> "Move to"
                        },
                        fontFamily = fontFamily(lm.useSerifFont)
                    )
                },
                onClick = {
                    showMenu = false
                    onMoveTo()
                },
                leadingIcon = {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = {
                    Text(
                        when (lm.currentLanguage) {
                            "zh" -> "删除"
                            "ja" -> "削除"
                            "ko" -> "삭제"
                            else -> "Delete"
                        },
                        color = MaterialTheme.colorScheme.error,
                        fontFamily = fontFamily(lm.useSerifFont)
                    )
                },
                onClick = {
                    showMenu = false
                    onDelete()
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun AddTaskDialog(
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit,
    lm: LocalizationManager
) {
    var title by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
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
                    "zh" -> "添加计划"
                    "ja" -> "計画を追加"
                    "ko" -> "계획 추가"
                    else -> "Add Plan"
                },
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = {
                    Text(
                        when (lm.currentLanguage) {
                            "zh" -> "输入任务…"
                            "ja" -> "タスクを入力…"
                            "ko" -> "작업 입력…"
                            else -> "Enter a task…"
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
                minLines = 2,
                maxLines = 5
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { onAdd(title) },
                enabled = title.trim().isNotEmpty(),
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
            TextButton(onClick = onDismiss) {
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

@Composable
private fun MoveToFolderDialog(
    item: PlanItem,
    groups: List<PlanGroup>,
    onMove: (String?) -> Unit,
    onDismiss: () -> Unit,
    lm: LocalizationManager
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(lm.backgroundColor)
                .systemBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                when (lm.currentLanguage) {
                    "zh" -> "移动到任务夹"
                    "ja" -> "フォルダに移動"
                    "ko" -> "폴더로 이동"
                    else -> "Move to Folder"
                },
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Remove from folder option
            TextButton(
                onClick = { onMove(null) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when (lm.currentLanguage) {
                        "zh" -> "移出文件夹"
                        "ja" -> "フォルダから外す"
                        "ko" -> "폴더에서 제거"
                        else -> "Remove from Folder"
                    },
                    color = lm.textColor,
                    fontFamily = fontFamily(lm.useSerifFont)
                )
            }
            // Existing folders
            groups.forEach { group ->
                TextButton(
                    onClick = { onMove(group.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(group.name, color = lm.textColor, fontFamily = fontFamily(lm.useSerifFont))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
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
