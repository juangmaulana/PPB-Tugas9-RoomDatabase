package com.example.register.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.register.ui.IntroScreen
import com.example.register.ui.MainScreen
import com.example.register.viewmodel.StudentViewModel

sealed class Layar(val route: String) {
    object Intro : Layar("intro")
    object Utama : Layar("utama")
}

@Composable
fun NavigasiApp(
    sudahLihatIntro: Boolean,
    onTandaiIntroSelesai: () -> Unit,
    viewModel: StudentViewModel
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = if (sudahLihatIntro) Layar.Utama.route else Layar.Intro.route
    ) {
        composable(Layar.Intro.route) {
            IntroScreen(
                onMulai = {
                    onTandaiIntroSelesai()
                    navController.navigate(Layar.Utama.route) {
                        popUpTo(Layar.Intro.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Layar.Utama.route) {
            MainScreen(viewModel = viewModel)
        }
    }
}
