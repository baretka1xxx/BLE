package com.example.ble.features_main.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.ble.presentation.theme.BLETheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        installSplashScreen().apply {
            setKeepOnScreenCondition { viewModel.isUserLoggedIn.value == null }
        }

        setContent {
            BLETheme {
                val isLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
                val navController = rememberNavController()

                isLoggedIn?.let { loggedIn ->
                    MainNavHost(
                        navController = navController,
                        isUserLoggedIn = loggedIn
                    )
                }
            }
        }
    }
}
