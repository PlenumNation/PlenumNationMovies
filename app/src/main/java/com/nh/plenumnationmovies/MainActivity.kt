package com.nh.plenumnationmovies

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nh.plenumnationmovies.navigation.PlenumApp
import com.nh.plenumnationmovies.ui.theme.PlenumNationMoviesTheme
import com.nh.plenumnationmovies.ui.theme.shouldUseDarkTheme
import com.nh.plenumnationmovies.viewmodel.MovieViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val vm: MovieViewModel = viewModel()
            val state by vm.state.collectAsState()
            val darkTheme = shouldUseDarkTheme(state.prefs.themeMode)

            SideEffect {
                val barColor = if (darkTheme) {
                    android.graphics.Color.parseColor("#171311")
                } else {
                    android.graphics.Color.parseColor("#FCF8F2")
                }
                window.statusBarColor = barColor
                window.navigationBarColor = barColor
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = if (darkTheme) {
                    0
                } else {
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                        android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                }
            }

            PlenumNationMoviesTheme(
                darkTheme = darkTheme,
                accentIndex = state.prefs.accentIndex
            ) {
                PlenumApp(vm = vm, state = state)
            }
        }
    }
}
