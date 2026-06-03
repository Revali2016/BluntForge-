package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bluntforge.app.data.models.Tag
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import com.bluntforge.app.ui.theme.parseHexColor

/**
 * Daily review card showing tag breakdown and fastest/slowest.
 * Mirrors the iOS DailyReviewView.dayCard.
 */
@Composable
fun DailyReviewCard(
    group: DayGroup,
    tags: List<Tag>,
    lm: LocalizationManager
) {
    // Tag breakdown
    val tagBreakdown = remember(group.sessions, tags) {
        val grouped = group.sessions.groupBy { it.tagName }
        grouped.map { (tagName, sessions) ->
            val tag = tags.firstOrNull { it.name == tagName }
            val color = tag?.color
            val name = if (tagName != null) {
                tag?.localizedName(lm.currentLanguage) ?: tagName
            } else {
                when (lm.currentLanguage) {
                    "zh" -> "未归类"
                    "ja" -> "未分類"
                    "ko" -> "미분류"
                    else -> "Uncategorized"
                }
            }
            val total = sessions.sumOf { it.durationMillis }
            TagBreakdownItem(name, color, sessions.size, total)
        }.sortedByDescending { it.duration }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(lm.cardBackgroundColor, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        // Header: date + count + total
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
                text = "🎯 ${group.sessions.size} 次",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor
            )
            Text(
                text = "·",
                color = lm.secondaryTextColor,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = "⏱ ${formatDurationShort(group.totalDuration)}",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

        // Tag breakdown
        tagBreakdown.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(item.color?.let { parseHexColor(it) } ?: Color.Gray.copy(alpha = 0.4f))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.textColor,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${item.count} 次",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatDurationShort(item.duration),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.primaryColor,
                    modifier = Modifier.width(56.dp)
                )
            }
        }

        // Fastest / Slowest
        if (group.sessions.size > 1 && group.fastest != null && group.slowest != null) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "最快：${formatDurationShort(group.fastest.durationMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor
                )
                Text(
                    text = "·",
                    color = lm.secondaryTextColor.copy(alpha = 0.5f)
                )
                Text(
                    text = "最长：${formatDurationShort(group.slowest.durationMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.secondaryTextColor
                )
            }
        }
    }
}

private data class TagBreakdownItem(
    val name: String,
    val color: String?,
    val count: Int,
    val duration: Long
)
