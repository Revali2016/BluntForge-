package com.bluntforge.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily

data class TabDef(val icon: ImageVector, val labelKey: String)

private val tabs = listOf(
    TabDef(Icons.Default.Home, "开始"),
    TabDef(Icons.Default.List, "计划"),
    TabDef(Icons.Default.BarChart, "回顾"),
    TabDef(Icons.Default.Settings, "设置")
)

/**
 * Bottom tab bar matching iOS style (glassmorphism).
 * Mirrors the iOS tabBarView.
 */
@Composable
fun TabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    lm: LocalizationManager
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = selectedTab == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .then(
                        if (isSelected) {
                            Modifier.background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            )
                        } else Modifier
                    )
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (isSelected)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    val labelText = when (tab.labelKey) {
                        "开始" -> when (lm.currentLanguage) {
                            "zh" -> "开始"
                            "ja" -> "開始"
                            "ko" -> "시작"
                            else -> "Start"
                        }
                        "计划" -> when (lm.currentLanguage) {
                            "zh" -> "计划"
                            "ja" -> "計画"
                            "ko" -> "계획"
                            else -> "Plan"
                        }
                        "回顾" -> when (lm.currentLanguage) {
                            "zh" -> "回顾"
                            "ja" -> "振り返り"
                            "ko" -> "회고"
                            else -> "Review"
                        }
                        "设置" -> when (lm.currentLanguage) {
                            "zh" -> "设置"
                            "ja" -> "設定"
                            "ko" -> "설정"
                            else -> "Settings"
                        }
                        else -> tab.labelKey
                    }
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
