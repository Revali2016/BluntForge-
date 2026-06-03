package com.bluntforge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.navigation.AppNavigation
import com.bluntforge.app.ui.theme.BluntForgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var hasSeenOnboarding by remember {
                mutableStateOf(
                    getSharedPreferences("blunt_forge_prefs", MODE_PRIVATE)
                        .getBoolean("hasSeenOnboarding", false)
                )
            }

            // Force recomposition when language/theme changes
            val lm = LocalizationManager

            BluntForgeTheme {
                AppNavigation(
                    hasSeenOnboarding = hasSeenOnboarding,
                    onOnboardingComplete = {
                        hasSeenOnboarding = true
                        getSharedPreferences("blunt_forge_prefs", MODE_PRIVATE)
                            .edit()
                            .putBoolean("hasSeenOnboarding", true)
                            .apply()
                    },
                    database = (application as BluntForgeApp).database,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
