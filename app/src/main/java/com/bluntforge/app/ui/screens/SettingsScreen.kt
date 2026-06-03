package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily

/**
 * Settings screen: language, font, theme, tag management.
 * Mirrors the iOS SettingsView.swift.
 */
@Composable
fun SettingsScreen(
    database: AppDatabase,
    onNavigateToTagManage: () -> Unit = {},
    onNavigateToFolderManage: () -> Unit = {}
) {
    val lm = LocalizationManager
    val context = LocalContext.current

    var selectedThemeKey by remember { mutableStateOf(lm.themeKey) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(lm.backgroundColor),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section: Language
        item {
            SettingsCard(lm = lm) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (lm.currentLanguage) {
                            "zh" -> "语言"
                            "ja" -> "言語"
                            "ko" -> "언어"
                            else -> "Language"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.textColor
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    LanguageSelector(lm = lm, context = context)
                }
            }
        }

        // Section: Font
        item {
            SettingsCard(lm = lm) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (lm.currentLanguage) {
                            "zh" -> "字体"
                            "ja" -> "フォント"
                            "ko" -> "글꼴"
                            else -> "Font"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.textColor
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    FontSelector(lm = lm, context = context)
                }
            }
        }

        // Section: Background Theme
        item {
            SettingsCard(lm = lm) {
                Column {
                    Text(
                        text = when (lm.currentLanguage) {
                            "zh" -> "背景主题"
                            "ja" -> "背景テーマ"
                            "ko" -> "배경 테마"
                            else -> "Background Theme"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = fontFamily(lm.useSerifFont),
                        color = lm.textColor,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val themeColumns = 3
                    val rows = lm.allThemes.chunked(themeColumns)
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { theme ->
                                ThemeItem(
                                    theme = theme,
                                    isSelected = selectedThemeKey == theme.key,
                                    onClick = {
                                        selectedThemeKey = theme.key
                                        lm.switchTheme(theme.key, context)
                                    },
                                    lm = lm,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // Fill empty
                            repeat(themeColumns - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }

        // Section: Tag Management
        item {
            SettingsCard(lm = lm) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToTagManage() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lm.currentLanguage) {
                                "zh" -> "标签管理"
                                "ja" -> "タグ管理"
                                "ko" -> "태그 관리"
                                else -> "Tag Management"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = fontFamily(lm.useSerifFont),
                            color = lm.textColor
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = lm.secondaryTextColor.copy(alpha = 0.4f)
                    )
                }
            }
        }

        // Section: Folder Management
        item {
            SettingsCard(lm = lm) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToFolderManage() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lm.currentLanguage) {
                                "zh" -> "任务夹管理"
                                "ja" -> "フォルダ管理"
                                "ko" -> "폴더 관리"
                                else -> "Folder Management"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = fontFamily(lm.useSerifFont),
                            color = lm.textColor
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = lm.secondaryTextColor.copy(alpha = 0.4f)
                    )
                }
            }
        }

        // Bottom spacer for tab bar
        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}

@Composable
private fun SettingsCard(
    lm: LocalizationManager,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = lm.cardBackgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageSelector(
    lm: LocalizationManager,
    context: android.content.Context
) {
    val languages = listOf(
        "zh" to when (lm.currentLanguage) {
            "zh" -> "中文"
            "ja" -> "中国語"
            "ko" -> "중국어"
            else -> "Chinese"
        },
        "en" to "English",
        "ja" to when (lm.currentLanguage) {
            "zh" -> "日本語"
            "ja" -> "日本語"
            "ko" -> "일본어"
            else -> "Japanese"
        },
        "ko" to when (lm.currentLanguage) {
            "zh" -> "한국어"
            "ja" -> "韓国語"
            "ko" -> "한국어"
            else -> "Korean"
        }
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
        modifier = Modifier.fillMaxWidth()
    ) {
        languages.forEach { (code, label) ->
            FilterChip(
                selected = lm.currentLanguage == code,
                onClick = { lm.setLanguage(code, context) },
                label = { Text(label, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = lm.primaryColor,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun FontSelector(
    lm: LocalizationManager,
    context: android.content.Context
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End)
    ) {
        FilterChip(
            selected = lm.useSerifFont,
            onClick = { lm.setUseSerifFont(true, context) },
            label = {
                Text(
                    when (lm.currentLanguage) {
                        "zh" -> "衬线体"
                        "ja" -> "セリフ体"
                        "ko" -> "세리프"
                        else -> "Serif"
                    },
                    fontSize = 12.sp
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = lm.primaryColor,
                selectedLabelColor = Color.White
            )
        )
        FilterChip(
            selected = !lm.useSerifFont,
            onClick = { lm.setUseSerifFont(false, context) },
            label = {
                Text(
                    when (lm.currentLanguage) {
                        "zh" -> "系统体"
                        "ja" -> "システム体"
                        "ko" -> "시스템"
                        else -> "System"
                    },
                    fontSize = 12.sp
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = lm.primaryColor,
                selectedLabelColor = Color.White
            )
        )
    }
}

@Composable
private fun ThemeItem(
    theme: LocalizationManager.AppThemePreset,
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
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(theme.colors.backgroundColor),
            contentAlignment = Alignment.BottomStart
        ) {
            // Decorative bar
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(4.dp)
                    .padding(start = 6.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(theme.colors.primaryColor)
                    .align(Alignment.BottomStart)
                    .offset(y = (-4).dp)
            )
            // Checkmark
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = lm.primaryColor,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = lm.displayName(theme.key, lm.currentLanguage),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = fontFamily(lm.useSerifFont),
            color = lm.textColor,
            maxLines = 1
        )
    }
}
