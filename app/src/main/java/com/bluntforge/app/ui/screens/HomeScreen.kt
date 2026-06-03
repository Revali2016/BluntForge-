package com.bluntforge.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.WorkSession
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.navigation.SubRoute
import com.bluntforge.app.ui.theme.fontFamily
import kotlinx.coroutines.launch
import java.util.*

/**
 * Main home screen: big start button + today's flow + bottom tab bar.
 */
@Composable
fun HomeScreen(
    database: AppDatabase,
    pendingNewSession: Boolean,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onSessionCreated: () -> Unit,
    onNavigateTo: (SubRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val lm = LocalizationManager
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val allSessions by database.workSessionDao().getAllSessions().collectAsState(initial = emptyList())
    val tags by database.tagDao().getAllTags().collectAsState(initial = emptyList())

    var showNewSession by remember { mutableStateOf(false) }

    // Handle pendingNewSession from outside
    LaunchedEffect(pendingNewSession) {
        if (pendingNewSession) {
            showNewSession = true
        }
    }

    // Today's completed sessions
    val todaySessions = remember(allSessions) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis
        val todayEnd = todayStart + 86400000L
        allSessions.filter {
            it.endTime != null && it.startTime >= todayStart && it.startTime < todayEnd
        }.sortedByDescending { it.startTime }
    }

    // Prefs for streak
    val prefs = context.getSharedPreferences("blunt_forge_prefs", 0)
    var bluntStreak by remember { mutableIntStateOf(prefs.getInt("bluntStreak", 0)) }

    val streakEmoji = when {
        bluntStreak >= 100 -> "💎"
        bluntStreak >= 30 -> "⚔️"
        bluntStreak >= 21 -> "🛡️"
        else -> "🔥"
    }

    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Content area based on tab
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> StartTab(
                        todaySessions = todaySessions,
                        tags = tags,
                        bluntStreak = bluntStreak,
                        streakEmoji = streakEmoji,
                        onStartClick = { showNewSession = true },
                        onResume = { session ->
                            scope.launch {
                                val completed = session.durationMillis
                                val updated = session.copy(
                                    wasResumed = true,
                                    startTime = System.currentTimeMillis() - completed,
                                    endTime = null
                                )
                                database.workSessionDao().update(updated)
                                onSessionCreated()
                            }
                        },
                        database = database
                    )
                    1 -> PlanScreen(database = database)
                    2 -> ReviewScreen(database = database, onSessionResumed = onSessionCreated)
                    3 -> SettingsScreen(
                        database = database,
                        onNavigateToTagManage = { onNavigateTo(SubRoute.TagManage) },
                        onNavigateToFolderManage = { onNavigateTo(SubRoute.PlanFolderManage) }
                    )
                }
            }

            // Bottom tab bar
            TabBar(
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
                lm = lm
            )
        }

        // New session dialog
        if (showNewSession) {
            NewSessionDialog(
                onDismiss = { showNewSession = false },
                onStart = { title ->
                    scope.launch {
                        val session = WorkSession(title = title)
                        database.workSessionDao().insert(session)
                        showNewSession = false
                        onSessionCreated()
                    }
                },
                lm = lm
            )
        }
    }
}

@Composable
private fun StartTab(
    todaySessions: List<WorkSession>,
    tags: List<com.bluntforge.app.data.models.Tag>,
    bluntStreak: Int,
    streakEmoji: String,
    onStartClick: () -> Unit,
    onResume: (WorkSession) -> Unit,
    database: AppDatabase
) {
    val lm = LocalizationManager

    Column(modifier = Modifier.fillMaxSize()) {
        // Title
        Text(
            text = "钝器开工",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.textColor,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp, bottom = 8.dp)
        )

        // Big start button
        Button(
            onClick = onStartClick,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = lm.primaryColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .fillMaxHeight(0.39f)
        ) {
            Text(
                text = localizedString(lm.currentLanguage, mapOf(
                    "zh" to "开始", "ja" to "スタート", "ko" to "시작"
                ), "Start"),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.buttonTextColor
            )
        }

        // Today's flow title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 12.dp)
        ) {
            Text(
                text = localizedString(lm.currentLanguage, mapOf(
                    "zh" to "今日流水", "ja" to "今日の流れ", "ko" to "오늘의 작업"
                ), "Today's Flow"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor
            )
        }

        // Today's sessions or empty state
        Box(modifier = Modifier.fillMaxSize()) {
            if (todaySessions.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FreeBreakfast,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = lm.primaryColor.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = localizedString(lm.currentLanguage, mapOf(
                            "zh" to "今天还没有开工",
                            "ja" to "今日はまだ作業していません",
                            "ko" to "오늘 아직 작업하지 않았습니다"
                        ), "No sessions yet today"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.secondaryTextColor
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(todaySessions) { session ->
                        SessionRow(
                            session = session,
                            tags = tags,
                            onResume = { onResume(session) },
                            lm = lm
                        )
                    }
                }
            }

            // Streak badge (bottom-right floating)
            if (bluntStreak > 0) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(streakEmoji, fontSize = 28.sp)
                    Text(
                        text = "${localizedString(lm.currentLanguage, mapOf(
                            "zh" to "坚持", "ja" to "連続記録", "ko" to "연속"
                        ), "Streak")} $bluntStreak",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.primaryColor
                    )
                }
            }
        }
    }
}

/** Helper for inline localized strings */
internal fun localizedString(lang: String, map: Map<String, String>, fallback: String): String {
    return map[lang] ?: fallback
}
