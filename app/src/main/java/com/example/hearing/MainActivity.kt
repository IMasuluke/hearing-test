package com.example.hearing

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hearing.navigation.domain.AppNavigator
import com.example.hearing.navigation.domain.NavCommand
import com.example.hearing.navigation.domain.Routes
import com.example.hearing.screens.details.DetailScreen
import com.example.hearing.screens.details.DetailViewModel
import com.example.hearing.screens.start.StartScreen
import com.example.hearing.screens.start.StartViewModel
import com.example.hearing.screens.test.TestScreen
import com.example.hearing.screens.test.TestViewModel
import com.example.hearing.ui.theme.HearingTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MainActivity : AppCompatActivity(), KoinComponent {
    private var navController: NavHostController? = null
    private val appNavigator: AppNavigator by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HearingTheme {
                val nc = rememberNavController()

                LaunchedEffect(nc) {
                    appNavigator.events.collect { cmd ->
                        when (cmd) {
                            is NavCommand.Navigate -> nc.navigate(cmd.route)
                            is NavCommand.Back -> nc.navigateUp()
                        }
                    }
                }

                DisposableEffect(nc) {
                    navController = nc
                    onDispose { navController = null }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars)
                ) {
                    NavHost(navController = nc, startDestination = Routes.Main.route) {
                        composable(Routes.Main.route) {
                            val startVm: StartViewModel = koinViewModel()

                            StartScreen(viewModel = startVm)
                        }

                        composable(Routes.Detail.route) {
                            val detailVm: DetailViewModel = koinViewModel()

                            DetailScreen(viewModel = detailVm)
                        }

                        composable(
                            route = Routes.Test.route,
                        ) {
                            val testVm: TestViewModel = koinViewModel()
                            TestScreen(viewModel = testVm)
                        }
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController?.navigateUp() ?: super.onSupportNavigateUp()
    }
}
