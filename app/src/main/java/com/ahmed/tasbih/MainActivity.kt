package com.ahmed.tasbih

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import com.ahmed.tasbih.ui.CounterScreen
import com.ahmed.tasbih.ui.HomeScreen
import com.ahmed.tasbih.ui.LocalPalette
import com.ahmed.tasbih.ui.TasbihTheme

class MainActivity : ComponentActivity() {
    private lateinit var vm: TasbihViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm = ViewModelProvider(this)[TasbihViewModel::class.java]
        setContent {
            TasbihTheme(theme = vm.theme) {
                val palette = LocalPalette.current
                // Force RTL for the Arabic UI regardless of system language.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = palette.background,
                    ) {
                        // Soft, calm screen transitions — fade + gentle slide.
                        AnimatedContent(
                            targetState = vm.screen,
                            transitionSpec = {
                                (fadeIn() + slideInHorizontally(initialOffsetX = { it / 4 })) togetherWith
                                    (fadeOut() + slideOutHorizontally(targetOffsetX = { -it / 4 }))
                            },
                            label = "screen",
                        ) { screen ->
                            when (screen) {
                                Screen.HOME -> HomeScreen(vm)
                                Screen.COUNTER -> CounterScreen(vm)
                            }
                        }
                    }
                }
            }
        }
    }
}
