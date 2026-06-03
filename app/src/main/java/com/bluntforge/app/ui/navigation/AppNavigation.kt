package com.bluntforge.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.bluntforge.app.data.AppDatabase
import com.bluntforge.app.data.models.WorkSession
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.screens.*
import kotlinx.coroutines.launch

/**
 * Root navigation for the app.
 * Manages global state: onboarding ↔ main app, active session overlay, sub-screen routes.
 */
@Composable
fun AppNavigation(
    hasSeenOnboarding: Boolean,
    onOnboardingComplete: () -> Unit,
    database: AppDatabase,
    modifier: Modifier = Modifier
) {
    val lm = LocalizationManager

    if (!hasSeenOnboarding) {
        OnboardingScreen(onComplete = onOnboardingComplete)
        return
    }

    var activeSession by remember { mutableStateOf<WorkSession?>(null) }
    var pendingNewSession by remember { mutableStateOf(false) }

    // Track which tab the user is on (lifted so it persists when subRoute hides HomeScreen)
    var selectedTab by remember { mutableIntStateOf(0) }

    // Sub-screen routing
    var subRoute by remember { mutableStateOf<SubRoute?>(null) }

    // Check for active session on launch
    LaunchedEffect(Unit) {
        activeSession = database.workSessionDao().getActiveSessionOnce()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .background(lm.backgroundColor)
    ) {
        when {
            activeSession != null -> {
                ActiveSessionScreen(
                    session = activeSession!!,
                    database = database,
                    pendingNewSession = pendingNewSession,
                    onComplete = { activeSession = null },
                    modifier = Modifier.fillMaxSize()
                )
            }
            subRoute != null -> {
                // Wrap sub-screens in a Box that fills the entire area
                Box(modifier = Modifier.fillMaxSize()) {
                    when (subRoute!!) {
                        is SubRoute.TagManage -> TagManageScreen(
                            database = database,
                            onBack = { subRoute = null }
                        )
                        is SubRoute.PlanFolderManage -> PlanFolderManageScreen(
                            database = database,
                            onBack = { subRoute = null }
                        )
                    }
                }
            }
            else -> {
                HomeScreen(
                    database = database,
                    pendingNewSession = pendingNewSession,
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onSessionCreated = {
                        kotlinx.coroutines.MainScope().launch {
                            activeSession = database.workSessionDao().getActiveSessionOnce()
                        }
                    },
                    onNavigateTo = { subRoute = it },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Sub-routes that overlay the tab bar (settings sub-pages).
 */
sealed class SubRoute {
    data object TagManage : SubRoute()
    data object PlanFolderManage : SubRoute()
}
