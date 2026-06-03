package com.bluntforge.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily

/**
 * Review tab with sub-tabs: Status (DailyReview) | History.
 * Mirrors the iOS ReviewView.swift.
 */
@Composable
fun ReviewScreen(
    database: AppDatabase,
    onSessionResumed: () -> Unit
) {
    val lm = LocalizationManager
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().background(lm.backgroundColor)) {
        // Navigation title
        Text(
            text = when (lm.currentLanguage) {
                "zh" -> "回顾"
                "ja" -> "振り返り"
                "ko" -> "회고"
                else -> "Review"
            },
            style = MaterialTheme.typography.titleMedium,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.textColor,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp, bottom = 4.dp)
        )

        // Sub-tab bar
        SubTabBar(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            lm = lm
        )

        // Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> DailyReviewScreen(database = database)
                1 -> HistoryScreen(database = database, onSessionResumed = onSessionResumed)
            }
        }
    }
}

@Composable
private fun SubTabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    lm: LocalizationManager
) {
    val tabs = listOf(
        when (lm.currentLanguage) {
            "zh" -> "状态"
            "ja" -> "状態"
            "ko" -> "상태"
            else -> "Status"
        },
        when (lm.currentLanguage) {
            "zh" -> "历史"
            "ja" -> "履歴"
            "ko" -> "기록"
            else -> "History"
        }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, label ->
            val isSelected = selectedTab == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .then(
                        if (isSelected) {
                            Modifier.background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                            )
                        } else Modifier
                    )
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun DailyReviewScreen(
    database: AppDatabase
) {
    val lm = LocalizationManager
    val allSessions by database.workSessionDao().getCompletedSessions().collectAsState(initial = emptyList())
    val tags by database.tagDao().getAllTags().collectAsState(initial = emptyList())

    val dayGroups = remember(allSessions, lm.currentLanguage) {
        groupSessionsByDay(allSessions, lm.currentLanguage)
    }

    if (allSessions.isEmpty()) {
        EmptyState(
            icon = Icons.Default.BarChart,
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
            items(dayGroups) { group ->
                DailyReviewCard(
                    group = group,
                    tags = tags,
                    lm = lm
                )
            }
        }
    }
}
