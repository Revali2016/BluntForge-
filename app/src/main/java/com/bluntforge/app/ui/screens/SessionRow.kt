package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.bluntforge.app.data.models.Tag
import com.bluntforge.app.data.models.WorkSession
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily
import java.text.SimpleDateFormat
import java.util.*

/**
 * A single session row in the today's flow list.
 * Mirrors the iOS SessionRow struct.
 */
@Composable
fun SessionRow(
    session: WorkSession,
    tags: List<Tag>,
    onResume: () -> Unit,
    lm: LocalizationManager
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeText = timeFormat.format(Date(session.startTime))

    val durationText = formatDuration(session.durationMillis, lm)

    val localizedTagName = session.tagName?.let { tagName ->
        tags.firstOrNull { it.name == tagName }?.localizedName(lm.currentLanguage) ?: tagName
    }

    val tagColor = session.tagName?.let { tagName ->
        tags.firstOrNull { it.name == tagName }?.color
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(lm.cardBackgroundColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Time
        Text(
            text = timeText,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.secondaryTextColor,
            modifier = Modifier.width(52.dp)
        )

        // Title
        Text(
            text = session.title,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.textColor,
            maxLines = 1,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
        )

        // Tag pill
        if (localizedTagName != null) {
            Text(
                text = localizedTagName,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.primaryColor,
                modifier = Modifier
                    .background(
                        lm.primaryColor.copy(alpha = 0.1f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Duration
        Text(
            text = durationText,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.primaryColor
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Restart button
        IconButton(
            onClick = onResume,
            modifier = Modifier
                .size(36.dp)
                .background(lm.primaryColor.copy(alpha = 0.1f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Restart",
                tint = lm.primaryColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

fun formatDuration(millis: Long, lm: LocalizationManager): String {
    val mins = (millis / 60000).toInt()
    if (mins < 60) return "$mins ${when (lm.currentLanguage) {
        "zh" -> "分钟"
        "ja" -> "分"
        "ko" -> "분"
        else -> "min"
    }}"
    val h = mins / 60
    val m = mins % 60
    if (m == 0) return "$h ${when (lm.currentLanguage) {
        "zh" -> "小时"
        "ja" -> "時間"
        "ko" -> "시간"
        else -> "hr"
    }}"
    return "$h ${when (lm.currentLanguage) {
        "zh" -> "小时"
        "ja" -> "時間"
        "ko" -> "시간"
        else -> "hr"
    }} $m ${when (lm.currentLanguage) {
        "zh" -> "分钟"
        "ja" -> "分"
        "ko" -> "분"
        else -> "min"
    }}"
}

fun formatDurationShort(millis: Long): String {
    val mins = (millis / 60000).toInt()
    if (mins < 60) return "${mins}m"
    val h = mins / 60
    val m = mins % 60
    if (m == 0) return "${h}h"
    return "${h}h${m}m"
}
