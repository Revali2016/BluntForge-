package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.Tag
import com.bluntforge.app.data.models.WorkSession
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import com.bluntforge.app.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*

/**
 * Full-screen timer view with pause/resume/complete.
 * Mirrors the iOS ActiveSessionView.swift.
 */
@Composable
fun ActiveSessionScreen(
    session: WorkSession,
    database: AppDatabase,
    pendingNewSession: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lm = LocalizationManager
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val tags by database.tagDao().getAllTags().collectAsState(initial = emptyList())

    var isPaused by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var pauseStartTime by remember { mutableStateOf<Long?>(null) }
    var totalPausedDuration by remember { mutableLongStateOf(0L) }
    var showCompleteSheet by remember { mutableStateOf(false) }
    var showTagPicker by remember { mutableStateOf(false) }

    // Timer tick
    LaunchedEffect(isPaused) {
        while (true) {
            if (!isPaused) {
                elapsedSeconds =
                    (System.currentTimeMillis() - session.startTime) / 1000 - totalPausedDuration / 1000
            }
            delay(1000L)
        }
    }

    // Initialize elapsed on appear
    LaunchedEffect(Unit) {
        elapsedSeconds = (System.currentTimeMillis() - session.startTime) / 1000
    }

    // Prefs for streak
    val prefs = context.getSharedPreferences("blunt_forge_prefs", 0)

    Box(modifier = modifier.background(lm.backgroundColor)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Task title
            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 40.dp)
            )

            // Restored tag bar (only for resumed sessions)
            if (session.wasResumed) {
                Spacer(modifier = Modifier.height(8.dp))
                TagBar(
                    session = session,
                    tags = tags,
                    showTagPicker = showTagPicker,
                    onShowTagPicker = { showTagPicker = true },
                    lm = lm
                )
            }

            Spacer(modifier = Modifier.weight(0.3f))

            // Timer display
            Text(
                text = formatTimer(elapsedSeconds),
                fontSize = 72.sp,
                fontWeight = FontWeight.Thin,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(0.2f))

            // Pause indicator
            if (isPaused) {
                Icon(
                    imageVector = Icons.Default.PauseCircle,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = lm.primaryColor
                )
                Spacer(modifier = Modifier.weight(0.1f))
            }

            Spacer(modifier = Modifier.weight(0.3f))

            // Control buttons
            Row(
                modifier = Modifier.padding(bottom = 60.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Pause / Resume
                Button(
                    onClick = {
                        if (isPaused) {
                            // Resume
                            pauseStartTime?.let { start ->
                                totalPausedDuration += System.currentTimeMillis() - start
                            }
                            pauseStartTime = null
                            isPaused = false
                        } else {
                            // Pause
                            pauseStartTime = System.currentTimeMillis()
                            isPaused = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = lm.cardBackgroundColor),
                    modifier = Modifier.width(140.dp).height(50.dp)
                ) {
                    val pauseLabel = when (lm.currentLanguage) {
                        "zh" -> if (isPaused) "继续" else "暂停"
                        "ja" -> if (isPaused) "再開" else "一時停止"
                        "ko" -> if (isPaused) "재개" else "일시정지"
                        else -> if (isPaused) "Resume" else "Pause"
                    }
                    Text(
                        text = pauseLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.primaryColor
                    )
                }

                // Done
                Button(
                    onClick = {
                        if (session.wasResumed) {
                            // Resumed session: skip tag selection, finish directly
                            scope.launch {
                                val updated = session.copy(endTime = System.currentTimeMillis())
                                database.workSessionDao().update(updated)
                                updateStreak(prefs)
                                onComplete()
                            }
                        } else {
                            showCompleteSheet = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = lm.primaryColor),
                    modifier = Modifier.width(140.dp).height(50.dp)
                ) {
                    val doneLabel = when (lm.currentLanguage) {
                        "zh" -> "完成"
                        "ja" -> "完了"
                        "ko" -> "완료"
                        else -> "Done"
                    }
                    Text(
                        text = doneLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.buttonTextColor
                    )
                }
            }
        }

        // Complete sheet dialog
        if (showCompleteSheet) {
            CompleteSessionDialog(
                database = database,
                session = session,
                onComplete = { tagName, note ->
                    scope.launch {
                        val updated = session.copy(
                            endTime = System.currentTimeMillis(),
                            tagName = tagName,
                            note = note
                        )
                        database.workSessionDao().update(updated)
                        updateStreak(prefs)
                        showCompleteSheet = false
                        onComplete()
                    }
                },
                onDismiss = { showCompleteSheet = false },
                lm = lm
            )
        }

        // Tag picker for resumed sessions
        if (showTagPicker) {
            TagPickerDialog(
                tags = tags,
                currentTagName = session.tagName,
                onSelectTag = { tagName ->
                    scope.launch {
                        val updated = session.copy(tagName = tagName)
                        database.workSessionDao().update(updated)
                    }
                    showTagPicker = false
                },
                onDismiss = { showTagPicker = false },
                lm = lm
            )
        }
    }
}

@Composable
private fun TagBar(
    session: WorkSession,
    tags: List<Tag>,
    showTagPicker: Boolean,
    onShowTagPicker: () -> Unit,
    lm: LocalizationManager
) {
    val currentTag = session.tagName?.let { name ->
        tags.firstOrNull { it.name == name }
    }
    val displayName = currentTag?.localizedName(lm.currentLanguage) ?: session.tagName

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(lm.primaryColor.copy(alpha = 0.1f))
            .clickable { onShowTagPicker() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (displayName != null) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(currentTag?.color?.let { parseHexColor(it) } ?: lm.primaryColor)
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor
            )
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = lm.primaryColor
            )
        } else {
            Icon(
                imageVector = Icons.Default.Tag,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = lm.primaryColor
            )
            val addTagLabel = when (lm.currentLanguage) {
                "zh" -> "添加标签"
                "ja" -> "タグを追加"
                "ko" -> "태그 추가"
                else -> "Add Tag"
            }
            Text(
                text = addTagLabel,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor
            )
        }
    }
}

@Composable
private fun TagPickerDialog(
    tags: List<Tag>,
    currentTagName: String?,
    onSelectTag: (String?) -> Unit,
    onDismiss: () -> Unit,
    lm: LocalizationManager
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(lm.backgroundColor, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            val selectLabel = when (lm.currentLanguage) {
                "zh" -> "选择标签"
                "ja" -> "タグを選択"
                "ko" -> "태그 선택"
                else -> "Select Tag"
            }
            Text(
                text = selectLabel,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Clear tag button
            TagGridItem(
                name = when (lm.currentLanguage) {
                    "zh" -> "无标签"
                    "ja" -> "タグなし"
                    "ko" -> "태그 없음"
                    else -> "No Tag"
                },
                color = null,
                isSelected = currentTagName == null,
                onClick = { onSelectTag(null) },
                lm = lm
            )

            // Tag grid
            val columns = 4
            val rows = tags.chunked(columns)
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { tag ->
                        TagGridItem(
                            name = tag.localizedName(lm.currentLanguage),
                            color = tag.color,
                            isSelected = currentTagName == tag.name,
                            onClick = { onSelectTag(tag.name) },
                            lm = lm,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill remaining space
                    repeat(columns - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
            val cancelLabel = when (lm.currentLanguage) {
                "zh" -> "取消"
                "ja" -> "キャンセル"
                "ko" -> "취소"
                else -> "Cancel"
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(cancelLabel, color = lm.secondaryTextColor)
            }
        }
    }
}

@Composable
private fun TagGridItem(
    name: String,
    color: String?,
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
                .background(
                    if (color != null) parseHexColor(color)
                    else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            if (color == null) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = lm.secondaryTextColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.textColor,
            maxLines = 1,
            modifier = Modifier.width(60.dp),
            textAlign = TextAlign.Center
        )
    }
}

private fun formatTimer(seconds: Long): String {
    val total = maxOf(0, seconds)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%02d:%02d", m, s)
}

private fun updateStreak(prefs: android.content.SharedPreferences) {
    val calendar = Calendar.getInstance()
    val todayStart = calendar.apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val lastCompletionDate = prefs.getLong("lastCompletionDate", 0L)
    val lastDay = lastCompletionDate.let {
        val c = Calendar.getInstance()
        c.timeInMillis = it
        c.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    if (lastDay == todayStart) return // Already completed today

    val yesterdayStart = todayStart - 86400000L
    var currentStreak = prefs.getInt("bluntStreak", 0)

    if (lastDay == yesterdayStart) {
        currentStreak++
    } else {
        currentStreak = 1
    }

    prefs.edit()
        .putInt("bluntStreak", currentStreak)
        .putLong("lastCompletionDate", todayStart)
        .apply()
}
