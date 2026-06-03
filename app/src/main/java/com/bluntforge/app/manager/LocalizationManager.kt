package com.bluntforge.app.manager

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Single manager that controls: language, serif font preference, and background theme.
 * Mirrors the iOS LocalizationManager.swift exactly.
 *
 * All color values are derived from the current themeKey — no duplication.
 */
object LocalizationManager {
    // ── Persisted state ──
    var currentLanguage by mutableStateOf("zh")
        private set
    var useSerifFont by mutableStateOf(true)
        private set
    var themeKey by mutableStateOf("warm_paper")
        private set

    // ── Color computed properties ──
    val backgroundColor: Color get() = themeFor(themeKey).backgroundColor
    val primaryColor: Color get() = themeFor(themeKey).primaryColor
    val textColor: Color get() = themeFor(themeKey).textColor
    val cardBackgroundColor: Color get() = themeFor(themeKey).cardBackgroundColor
    val secondaryTextColor: Color get() = themeFor(themeKey).secondaryTextColor

    // Button text is always white for contrast
    val buttonTextColor: Color get() = Color.White

    /** Dark themes that use light text */
    private val darkThemeKeys = setOf("slate_blue", "midnight", "teal_mist")
    val isDarkTheme: Boolean get() = themeKey in darkThemeKeys

    // ── Theme definitions ──
    data class AppThemeColors(
        val backgroundColor: Color,
        val primaryColor: Color,
        val textColor: Color,
        val cardBackgroundColor: Color,
        val secondaryTextColor: Color
    )

    data class AppThemePreset(
        val key: String,
        val nameZh: String,
        val nameEn: String,
        val descriptionZh: String,
        val descriptionEn: String,
        val colors: AppThemeColors
    )

    // ── Individual themes ──

    private val warmPaper = AppThemePreset(
        key = "warm_paper", nameZh = "温暖纸色", nameEn = "Warm Paper",
        descriptionZh = "阅读舒适", descriptionEn = "Comfortable reading",
        colors = AppThemeColors(
            backgroundColor = Color(0xFFF3E9D2),
            primaryColor = Color(0xFF8B7355),
            textColor = Color(0xFF1A1A1A),
            cardBackgroundColor = Color(0xFFF8F3E6),
            secondaryTextColor = Color(0xFF888888)
        )
    )

    private val sageGreen = AppThemePreset(
        key = "sage_green", nameZh = "鼠尾草绿", nameEn = "Sage Green",
        descriptionZh = "抗疲劳", descriptionEn = "Anti-fatigue",
        colors = AppThemeColors(
            backgroundColor = Color(0xFFA3B18A),
            primaryColor = Color(0xFF5C7A4A),
            textColor = Color(0xFF1A1A1A),
            cardBackgroundColor = Color(0xFFF0F3EB),
            secondaryTextColor = Color(0xFF888888)
        )
    )

    private val mistBlue = AppThemePreset(
        key = "mist_blue", nameZh = "雾蓝", nameEn = "Mist Blue",
        descriptionZh = "创作输出", descriptionEn = "Creative output",
        colors = AppThemeColors(
            backgroundColor = Color(0xFFB7C9D6),
            primaryColor = Color(0xFF5A7A9A),
            textColor = Color(0xFF1A1A1A),
            cardBackgroundColor = Color(0xFFEDF2F5),
            secondaryTextColor = Color(0xFF888888)
        )
    )

    private val slateBlue = AppThemePreset(
        key = "slate_blue", nameZh = "深蓝灰", nameEn = "Slate Blue",
        descriptionZh = "理性分析", descriptionEn = "Analytical focus",
        colors = AppThemeColors(
            backgroundColor = Color(0xFF34495E),
            primaryColor = Color(0xFF6B8FA3),
            textColor = Color(0xFFFFFFFF),
            cardBackgroundColor = Color(0xFF3D566E),
            secondaryTextColor = Color(0xFFBCC8D4)
        )
    )

    private val midnight = AppThemePreset(
        key = "midnight", nameZh = "午夜蓝", nameEn = "Midnight Blue",
        descriptionZh = "夜间沉浸", descriptionEn = "Night immersion",
        colors = AppThemeColors(
            backgroundColor = Color(0xFF1E2A38),
            primaryColor = Color(0xFF6B8FA3),
            textColor = Color(0xFFFFFFFF),
            cardBackgroundColor = Color(0xFF2A3A4A),
            secondaryTextColor = Color(0xFFBCC8D4)
        )
    )

    private val tealMist = AppThemePreset(
        key = "teal_mist", nameZh = "低饱和蓝绿", nameEn = "Teal Mist",
        descriptionZh = "万能心流", descriptionEn = "Universal flow",
        colors = AppThemeColors(
            backgroundColor = Color(0xFF52796F),
            primaryColor = Color(0xFF7BAF9E),
            textColor = Color(0xFFFFFFFF),
            cardBackgroundColor = Color(0xFF5F8A7D),
            secondaryTextColor = Color(0xFFC4D4CC)
        )
    )

    // ── All 6 themes (must be after individual theme definitions) ──
    val allThemes = listOf(
        warmPaper, sageGreen, mistBlue, slateBlue, midnight, tealMist
    )

    private fun themeFor(key: String): AppThemeColors =
        allThemes.firstOrNull { it.key == key }?.colors ?: warmPaper.colors

    fun displayName(key: String, lang: String): String {
        val t = allThemes.firstOrNull { it.key == key } ?: return key
        return if (lang == "zh") t.nameZh else t.nameEn
    }

    // ── Persistence ──

    private const val PREFS_NAME = "blunt_forge_prefs"
    private const val KEY_LANGUAGE = "appLanguage"
    private const val KEY_SERIF = "useSerifFont"
    private const val KEY_THEME = "themeKey"

    fun loadPrefs(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // themeKey must be loaded first (mirrors iOS init order)
        themeKey = prefs.getString(KEY_THEME, "warm_paper") ?: "warm_paper"
        currentLanguage = prefs.getString(KEY_LANGUAGE, "zh") ?: "zh"
        useSerifFont = prefs.getBoolean(KEY_SERIF, true)
    }

    fun setLanguage(lang: String, context: Context) {
        currentLanguage = lang
        savePref(context)
    }

    fun setUseSerifFont(use: Boolean, context: Context) {
        useSerifFont = use
        savePref(context)
    }

    fun switchTheme(key: String, context: Context) {
        if (key != themeKey) {
            themeKey = key
            savePref(context)
        }
    }

    private fun savePref(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, currentLanguage)
            .putBoolean(KEY_SERIF, useSerifFont)
            .putString(KEY_THEME, themeKey)
            .apply()
    }
}
