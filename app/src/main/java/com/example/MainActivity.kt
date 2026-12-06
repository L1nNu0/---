package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AndroidEra
import com.example.model.ThemePreference
import com.example.ui.NianLunApp
import com.example.ui.theme.NianLunTheme
import com.example.viewmodel.NianLunViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NianLunViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (preferences.themePreference) {
                ThemePreference.SYSTEM -> systemDark
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }
            // M1 & Classic always have dark top app bars, so keep status bar icons light on them
            val useDarkStatusBar = isDark ||
                preferences.era == AndroidEra.M1 ||
                preferences.era == AndroidEra.CLASSIC

            LaunchedEffect(isDark, useDarkStatusBar) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkStatusBar) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            NianLunTheme(
                era = preferences.era,
                themePreference = preferences.themePreference,
                useDynamicColor = preferences.useDynamicColor
            ) {
                NianLunApp(viewModel = viewModel)
            }
        }
    }
}
