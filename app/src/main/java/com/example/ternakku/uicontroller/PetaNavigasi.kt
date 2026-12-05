package com.example.ternakku.uicontroller

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.repositori.TernakKuApplication
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.LoginViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RegisterViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TernakKuApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val sessionManager = remember {
        (context.applicationContext as TernakKuApplication).container.sessionManager
    }

    val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* status izin ditampilkan ulang di HalamanLogin */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

    val startDestination = remember {
        if (sessionManager.getToken() != null) DestinasiHome.route else DestinasiLogin.route
    }

    var loginNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sessionManager) {
        sessionManager.sessionExpiredEvents.collectLatest { reason ->
            loginNotice = reason
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            val loginViewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanLogin(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    loginNotice = null
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                },
                sessionNotice = loginNotice,
                onDismissSessionNotice = { loginNotice = null }
            )
        }

        composable(DestinasiRegister.route) {
            val registerViewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanRegister(
                viewModel = registerViewModel,
                navigateBack = { navController.popBackStack() },
                onRegisterSuccess = { msg ->
                    loginNotice = msg
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            val homeViewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanHome(
                viewModel = homeViewModel,
                onAddClick = { navController.navigate(DestinasiEntry.route) },
                onHewanClick = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onLoggedOut = {
                    loginNotice = "Anda telah keluar dari akun"
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntry.route) {
            val entryViewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanEntry(
                viewModel = entryViewModel,
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            val detailViewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanDetail(
                viewModel = detailViewModel,
                navigateBack = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate("${DestinasiEdit.route}/$id")
                }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            val editViewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanEdit(
                viewModel = editViewModel,
                navigateBack = { navController.popBackStack() }
            )
        }
    }
}
