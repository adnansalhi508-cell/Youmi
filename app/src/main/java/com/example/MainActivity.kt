package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdMobManager
import com.example.data.AppPreferences
import com.example.ui.YawmiApp
import com.example.ui.YawmiViewModel
import com.example.ui.theme.YawmiTheme

val LocalYawmiActivity = staticCompositionLocalOf<Activity?> { null }

private class LocalizedActivityContextWrapper(
    base: Context,
    private val localizedContext: Context
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedContext.resources
    override fun getAssets(): AssetManager = localizedContext.assets
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AdMobManager.initialize(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: YawmiViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = uiState.darkThemeOverride ?: systemDark
            val view = LocalView.current
            val baseContext = LocalContext.current
            val language = uiState.prefs.language
            val localizedContext = remember(baseContext, language) {
                AppPreferences.createLocalizedContext(baseContext, language)
            }
            val localizedActivityContext = remember(this@MainActivity, localizedContext) {
                LocalizedActivityContextWrapper(this@MainActivity, localizedContext)
            }

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            CompositionLocalProvider(
                LocalContext provides localizedActivityContext,
                LocalConfiguration provides localizedContext.resources.configuration,
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalOnBackPressedDispatcherOwner provides this@MainActivity,
                LocalLifecycleOwner provides this@MainActivity,
                LocalYawmiActivity provides this@MainActivity
            ) {
                YawmiTheme(darkTheme = isDark, isRtl = language.isRtl) {
                    YawmiApp(
                        uiState = uiState,
                        isDark = isDark,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
