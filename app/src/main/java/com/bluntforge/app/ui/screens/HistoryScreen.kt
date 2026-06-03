package com.bluntforge.app.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.Tag
import com.bluntforge.app.data.models.WorkSession
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * History screen: sessions grouped by day with expandable notes.
 * Mirrors the iOS HistoryView.swift.
 */
@Composable
fun HistoryScreen(
    database: AppDatabase,
    onSessionResumed: () -> Unit
) {
    val lm = LocalizationManager
    val scope = rememberCoroutineScope()
    val allSessions by database.workSessionDao().getCompletedSessions().collectAsState(initial = emptyList())
    val tags by database.tagDao().getAllTags().collectAsState(initial = emptyList())

    var expandedNoteId by remember { mutableStateOf<String?>(null) }

    val groups = remember(allSessions, lm.currentLanguage) {
        groupSessionsByDay(allSessions, lm.currentLanguage)
    }

    if (allSessions.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Inbox,
            message = when (lm.currentLanguage) {
                "zh" -> "今天还没有开工"
                "ja" -> "今日はまだ作業していません"
                "ko" -> "오늘 아직 작업하지 않았습니다"
                else -> "No sessions yet today"
            },
            lm = lm
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(groups) { group ->
                HistoryDayCard(
                    group = group,
                    tags = tags,
                    expandedNoteId = expandedNoteId,
                    onToggleNote = { id ->
                        expandedNoteId = if (expandedNoteId == id) null else id
                    },
                    onResume = { session ->
                        scope.launch {
                            val completed = session.durationMillis
                            val updated = session.copy(
                                wasResumed = true,
                                startTime = System.currentTimeMillis() - completed,
                                endTime = null
                            )
                            database.workSessionDao().update(updated)
                            onSessionResumed()
                        }
                    },
                    lm = lm
                )
            }
        }
    }
}

@Composable
fun HistoryDayCard(
    group: DayGroup,
    tags: List<Tag>,
    expandedNoteId: String?,
    onToggleNote: (String) -> Unit,
    onResume: (WorkSession) -> Unit,
    lm: LocalizationManager
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(lm.cardBackgroundColor, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        // Header: date + total
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = when (lm.currentLanguage) {
                    "zh" -> "总计"
                    "ja" -> "合計"
                    "ko" -> "합계"
                    else -> "Total"
                },
                style = MaterialTheme.typography.labelSmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.secondaryTextColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = formatDuration(group.totalDuration, lm),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // Sessions
        group.sessions.forEach { session ->
            HistorySessionRow(
                session = session,
                tags = tags,
                isExpanded = expandedNoteId == session.id,
                onToggleNote = { onToggleNote(session.id) },
                onResume = { onResume(session) },
                lm = lm
            )
            if (session != group.sessions.last()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun HistorySessionRow(
    session: WorkSession,
    tags: List<Tag>,
    isExpanded: Boolean,
    onToggleNote: () -> Unit,
    onResume: () -> Unit,
    lm: LocalizationManager
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val hasNote = !session.note.isNullOrBlank()

    val localizedTagName = session.tagName?.let { tagName ->
        tags.firstOrNull { it.name == tagName }?.localizedName(lm.currentLanguage) ?: tagName
    }

    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.textColor
                )
                Text(
                    text = timeFormat.format(Date(session.startTime)),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor
                )
            }

            // Note toggle
            if (hasNote) {
                IconButton(onClick = onToggleNote) {
                    Text("💬", fontSize = 16.sp)
                }
            }

            // Tag
            if (localizedTagName != null) {
                Text(
                    text = localizedTagName,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.primaryColor,
                    modifier = Modifier
                        .background(lm.primaryColor.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = formatDuration(session.durationMillis, lm),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor,
                modifier = Modifier.width(56.dp)
            )

            // Restart
            IconButton(
                onClick = onResume,
                modifier = Modifier
                    .size(32.dp)
                    .background(lm.primaryColor.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = lm.primaryColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Expanded note
        AnimatedVisibility(visible = isExpanded) {
            Text(
                text = session.note ?: "",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.secondaryTextColor,
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
            )
        }
    }
}

// ── Data structures ──

data class DayGroup(
    val date: Long,
    val title: String,
    val sessions: List<WorkSession>,
    val totalDuration: Long,
    val fastest: WorkSession?,
    val slowest: WorkSession?
)

fun groupSessionsByDay(sessions: List<WorkSession>, language: String = "zh"): List<DayGroup> {
    val calendar = Calendar.getInstance()
    val today = calendar.apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val yesterday = today - 86400000L

    val grouped = sessions.groupBy { session ->
        calendar.timeInMillis = session.startTime
        calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val locale = Locale.getDefault()
    return grouped.map { (dayStart, daySessions) ->
        val title = when (dayStart) {
            today -> when (language) {
                "zh" -> "今天"
                "ja" -> "今日"
                "ko" -> "오늘"
                else -> "Today"
            }
            yesterday -> when (language) {
                "zh" -> "昨天"
                "ja" -> "昨日"
                "ko" -> "어제"
                else -> "Yesterday"
            }
            else -> {
                val df = SimpleDateFormat("MMM dd", locale)
                df.format(Date(dayStart))
            }
        }
        val total = daySessions.sumOf { it.durationMillis }
        val fastest = daySessions.minByOrNull { it.durationMillis }
        val slowest = daySessions.maxByOrNull { it.durationMillis }
        DayGroup(
            date = dayStart,
            title = title,
            sessions = daySessions.sortedByDescending { it.startTime },
            totalDuration = total,
            fastest = fastest,
            slowest = slowest
        )
    }.sortedByDescending { it.date }
}

// ── Empty State Component ──

@Composable
fun EmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    lm: LocalizationManager
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = lm.primaryColor.copy(alpha = 0.35f)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.secondaryTextColor
        )
    }
}
