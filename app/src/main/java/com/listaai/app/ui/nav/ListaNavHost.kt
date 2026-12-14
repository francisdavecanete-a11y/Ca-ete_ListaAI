package com.listaai.app.ui.nav

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.listaai.app.ui.AppViewModel
import com.listaai.app.ui.screens.AddEntryScreen
import com.listaai.app.ui.screens.AnalyzingScreen
import com.listaai.app.ui.screens.CustomerScreen
import com.listaai.app.ui.screens.HomeScreen
import com.listaai.app.ui.screens.PaningilScreen
import com.listaai.app.ui.screens.PhotoPreviewScreen
import com.listaai.app.ui.screens.ReviewScreen
import com.listaai.app.ui.screens.ScanErrorScreen
import com.listaai.app.ui.screens.ScanHistoryScreen
import com.listaai.app.ui.screens.ScanNotebookScreen
import com.listaai.app.ui.screens.ScanResultScreen
import com.listaai.app.ui.screens.SettingsScreen
import com.listaai.app.ui.screens.WelcomeScreen

object Routes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val ADD = "add"
    const val SCAN = "scan"
    const val PREVIEW = "preview"
    const val ANALYZING = "analyzing"
    const val ERROR = "error"
    const val REVIEW = "review"
    const val RESULT = "result"
    const val HISTORY = "history"
    const val CUSTOMER = "customer"
    const val PANINGIL = "paningil"
    const val SETTINGS = "settings"
}

@Composable
fun ListaNavHost() {
    val vm: AppViewModel = viewModel()
    val nav = rememberNavController()
    val start = if (vm.isOnboarded()) Routes.HOME else Routes.WELCOME

    NavHost(navController = nav, startDestination = start) {

        composable(Routes.WELCOME) {
            WelcomeScreen(vm) {
                vm.markOnboarded()
                nav.navigate(Routes.HOME) {
                    popUpTo(Routes.WELCOME) { inclusive = true }
                }
            }
        }

        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                onScan = { nav.navigate(Routes.SCAN) },
                onAdd = { nav.navigate(Routes.ADD) },
                onHistory = { nav.navigate(Routes.HISTORY) },
                onSettings = { nav.navigate(Routes.SETTINGS) },
                onCustomer = { id -> nav.navigate("${Routes.CUSTOMER}/$id") },
            )
        }

        composable(Routes.ADD) {
            AddEntryScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onSaved = {
                    nav.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }

        composable(Routes.SCAN) {
            ScanNotebookScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onImagePicked = { uri ->
                    vm.resetAnalyzeState()
                    vm.setScanUri(uri)
                    nav.navigate(Routes.PREVIEW)
                },
            )
        }

        composable(Routes.PREVIEW) {
            PhotoPreviewScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onRetake = { nav.popBackStack() },
                onAnalyze = {
                    vm.analyzeImage(vm.scanUri.value)
                    nav.navigate(Routes.ANALYZING)
                },
            )
        }

        composable(Routes.ANALYZING) {
            AnalyzingScreen(
                vm = vm,
                onSuccess = {
                    nav.navigate(Routes.REVIEW) {
                        popUpTo(Routes.ANALYZING) { inclusive = true }
                    }
                },
                onError = { _, _ ->
                    nav.navigate(Routes.ERROR) {
                        popUpTo(Routes.ANALYZING) { inclusive = true }
                    }
                },
                onCancel = {
                    vm.resetAnalyzeState()
                    nav.popBackStack(Routes.PREVIEW, inclusive = false)
                },
            )
        }

        composable(Routes.ERROR) {
            ScanErrorScreen(
                vm = vm,
                onRetry = {
                    vm.analyzeImage(vm.scanUri.value)
                    nav.navigate(Routes.ANALYZING) {
                        popUpTo(Routes.ERROR) { inclusive = true }
                    }
                },
                onManual = { nav.navigate(Routes.ADD) },
                onChooseAnother = {
                    vm.resetAnalyzeState()
                    nav.popBackStack(Routes.SCAN, inclusive = false)
                },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) },
            )
        }

        composable(Routes.REVIEW) {
            ReviewScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onSaved = {
                    nav.navigate(Routes.RESULT) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
            )
        }

        composable(Routes.RESULT) {
            ScanResultScreen(
                vm = vm,
                onDone = {
                    nav.popBackStack(Routes.HOME, inclusive = false)
                    vm.resetScan()
                },
                onHistory = {
                    nav.navigate(Routes.HISTORY) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
            )
        }

        composable(Routes.HISTORY) {
            ScanHistoryScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onScan = { nav.navigate(Routes.SCAN) },
                onOpenSaved = { nav.navigate(Routes.RESULT) },
                onOpenDraft = { nav.navigate(Routes.REVIEW) },
            )
        }

        composable(
            route = "${Routes.CUSTOMER}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            CustomerScreen(
                vm = vm,
                customerId = id,
                onBack = { nav.popBackStack() },
                onPaningil = { cid, name, balance ->
                    vm.openPaningil(cid, name, balance)
                    nav.navigate(Routes.PANINGIL)
                },
            )
        }

        composable(Routes.PANINGIL) {
            PaningilScreen(vm = vm, onBack = { nav.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(vm = vm, onBack = { nav.popBackStack() })
        }
    }
}
