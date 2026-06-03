package com.bluntforge.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Onboarding screen with 4 philosophy cards (horizontal pager).
 * Mirrors the iOS OnboardingView.swift.
 */
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    // Warm paper colors (hardcoded, matching iOS onboarding)
    val bgColor = Color(0xFFF3E9D2)
    val accentColor = Color(0xFF8B7355)
    val textColor = Color(0xFF1A1A1A)
    val secondaryColor = Color(0xFF888888)

    val pages = listOf(
        Triple("🪨", "破局启动", "允许第一版粗糙，先干了再说"),
        Triple("🎯", "最小产出", "完成永远优于完美"),
        Triple("🔍", "暴露问题", "只有行动才能暴露真实问题"),
        Triple("⚔️", "按需磨刀", "缺什么补什么，错什么改什么"),
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })

    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) { pageIndex ->
                val (emoji, title, desc) = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.weight(1f))

                    Text(emoji, fontSize = 80.sp)
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        title,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        desc,
                        fontSize = 17.sp,
                        color = secondaryColor,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            // Bottom section: dots + button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 48.dp)
            ) {
                // Page indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    repeat(pages.size) { i ->
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (i == pagerState.currentPage) accentColor
                                    else accentColor.copy(alpha = 0.25f),
                                    CircleShape
                                )
                        )
                    }
                }

                // Last page button
                AnimatedVisibility(
                    visible = pagerState.currentPage == pages.size - 1,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Button(
                        onClick = onComplete,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 40.dp)
                            .height(54.dp)
                    ) {
                        Text(
                            "开始钝器开工",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
