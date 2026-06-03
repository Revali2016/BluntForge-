package com.bluntforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bluntforge.app.manager.LocalizationManager
import com.bluntforge.app.ui.theme.fontFamily

/**
 * Dialog for creating a new work session (task name input).
 * Mirrors the iOS NewSessionSheet.swift.
 */
@Composable
fun NewSessionDialog(
    onDismiss: () -> Unit,
    onStart: (String) -> Unit,
    lm: LocalizationManager
) {
    var title by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(lm.backgroundColor)
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = lm.currentLanguage.let {
                    when (it) {
                        "zh" -> "开始"
                        "ja" -> "スタート"
                        "ko" -> "시작"
                        else -> "Start"
                    }
                },
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamily(lm.useSerifFont),
                color = lm.textColor,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Input field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = {
                    val hint = when (lm.currentLanguage) {
                        "zh" -> "在做什么？"
                        "ja" -> "何をしていますか？"
                        "ko" -> "무엇을 하고 계신가요?"
                        else -> "What are you working on?"
                    }
                    Text(hint, fontFamily = fontFamily(lm.useSerifFont))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = lm.cardBackgroundColor,
                    unfocusedContainerColor = lm.cardBackgroundColor,
                    focusedTextColor = lm.textColor,
                    unfocusedTextColor = lm.textColor
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Start button
            Button(
                onClick = {
                    val t = title.trim()
                    if (t.isNotEmpty()) {
                        onStart(t)
                    }
                },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (title.trim().isNotEmpty()) lm.primaryColor else Color.Gray,
                    disabledContainerColor = Color.Gray
                )
            ) {
                Text(
                    text = "开始",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily(lm.useSerifFont),
                    color = lm.buttonTextColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Cancel
            TextButton(onClick = onDismiss) {
                val cancelText = when (lm.currentLanguage) {
                    "zh" -> "取消"
                    "ja" -> "キャンセル"
                    "ko" -> "취소"
                    else -> "Cancel"
                }
                Text(cancelText, color = lm.secondaryTextColor)
            }
        }
    }
}
