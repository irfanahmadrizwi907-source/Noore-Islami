package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.azaan.AzaanScheduler
import com.example.ui.NoorApp
import com.example.ui.NoorViewModel
import com.example.ui.theme.NoorEIslamTheme

class MainActivity : ComponentActivity() {
    private val viewModel: NoorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AzaanScheduler.rescheduleFromSaved(this)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = state.colors.isDark
            val bgArgb = state.colors.bgColor.toArgb()

            LaunchedEffect(isDark, bgArgb) {
                val style = if (isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            NoorEIslamTheme(
                colors = state.colors,
                shadowDepth = state.shadowDepth,
                cornerRadiusDp = state.cornerRadiusDp,
                isRtl = state.language.isRtl,
            ) {
                NoorApp(state = state, viewModel = viewModel)
            }
        }
    }
}
