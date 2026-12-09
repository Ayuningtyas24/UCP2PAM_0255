package com.example.ucp2pam.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.repositori.TokenManager
import com.example.ucp2pam.apiservice.RetrofitClient
import com.example.ucp2pam.repositori.AuthRepository
import com.example.ucp2pam.repositori.JaringanHewanRepository
import com.example.ucp2pam.uicontroller.route.DestinasiDetail
import com.example.ucp2pam.uicontroller.route.DestinasiEdit
import com.example.ucp2pam.uicontroller.route.DestinasiEntry
import com.example.ucp2pam.uicontroller.route.DestinasiKatalog
import com.example.ucp2pam.uicontroller.route.DestinasiLogin
import com.example.ucp2pam.uicontroller.route.DestinasiRegister
import com.example.ucp2pam.view.KatalogDetailScreen
import com.example.ucp2pam.view.KatalogFormScreen
import com.example.ucp2pam.view.KatalogListScreen
import com.example.ucp2pam.view.LoginScreen
import com.example.ucp2pam.view.RegisterScreen
import com.example.ucp2pam.viewmodel.HewanViewModel
import com.example.ucp2pam.viewmodel.HewanViewModelFactory
import com.example.ucp2pam.viewmodel.LoginViewModel
import com.example.ucp2pam.viewmodel.LoginViewModelFactory

@Composable
fun TernakKuApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    val apiService = RetrofitClient.getApiService(context)
    val authRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository = JaringanHewanRepository(apiService)

    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(authRepository)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModelFactory(hewanRepository)
    )

    val startDestination = if (authRepository.isLoggedIn()) {
        DestinasiKatalog.route
    } else {
        DestinasiLogin.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiKatalog.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    loginViewModel.resetState()
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                viewModel = loginViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiKatalog.route) {
            KatalogListScreen(
                viewModel = hewanViewModel,
                onNavigateToEntry = { navController.navigate(DestinasiEntry.route) },
                onNavigateToDetail = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onLogout = {
                    authRepository.logout()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiKatalog.route) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntry.route) {
            KatalogFormScreen(
                isEdit = false,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(DestinasiDetail.itemIdArg) ?: 0
            KatalogDetailScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate("${DestinasiEdit.route}/$id")
                }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })
        ) {
            KatalogFormScreen(
                isEdit = true,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
