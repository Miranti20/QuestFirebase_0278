package com.example.tugas11.view.controllNavigasi

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tugas11.repositori.AplikasiDataSiswa
import com.example.tugas11.view.DetailSiswaScreen
import com.example.tugas11.view.EditSiswaScreen
import com.example.tugas11.view.EntrySiswaScreen
import com.example.tugas11.view.HomeScreen
import com.example.tugas11.view.route.DestinasiDetail
import com.example.tugas11.view.route.DestinasiEdit
import com.example.tugas11.view.route.DestinasiEntry
import com.example.tugas11.view.route.DestinasiHome
import com.example.tugas11.viewmodel.DetailViewModel
import com.example.tugas11.viewmodel.EditViewModel

@Composable
fun DataSiswaApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val aplikasi = LocalContext.current.applicationContext as AplikasiDataSiswa
    val repositorySiswa = aplikasi.container.repositorySiswa

    val muatUlangHome: () -> Unit = {
        navController.navigate(DestinasiHome.route) {
            popUpTo(DestinasiHome.route) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiHome.route,
        modifier = modifier
    ) {
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                navigateToItemUpdate = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                }
            )
        }

        composable(DestinasiEntry.route) {
            EntrySiswaScreen(navigateBack = muatUlangHome)
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.itemIdArg) {
                    type = NavType.LongType
                }
            )
        ) { entry ->
            val detailViewModel: DetailViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = viewModelFactory {
                    initializer {
                        val idSiswa = checkNotNull(
                            createSavedStateHandle().get<Long>(DestinasiDetail.itemIdArg)
                        )
                        DetailViewModel(idSiswa, repositorySiswa)
                    }
                }
            )

            DetailSiswaScreen(
                navigateToEditItem = { id ->
                    navController.navigate("${DestinasiEdit.route}/$id")
                },
                navigateBack = { navController.popBackStack() },
                onDeleted = muatUlangHome,
                viewModel = detailViewModel
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.itemIdArg) {
                    type = NavType.LongType
                }
            )
        ) { entry ->
            val editViewModel: EditViewModel = viewModel(
                viewModelStoreOwner = entry,
                factory = viewModelFactory {
                    initializer {
                        val idSiswa = checkNotNull(
                            createSavedStateHandle().get<Long>(DestinasiEdit.itemIdArg)
                        )
                        EditViewModel(idSiswa, repositorySiswa)
                    }
                }
            )

            EditSiswaScreen(
                navigateBack = { navController.popBackStack() },
                onSaved = muatUlangHome,
                viewModel = editViewModel
            )
        }
    }
}