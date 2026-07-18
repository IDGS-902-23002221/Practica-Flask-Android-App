package com.misproyectos.sistemadeinventario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.misproyectos.sistemadeinventario.ui.screens.EditarProductoScreen
import com.misproyectos.sistemadeinventario.ui.screens.FormularioProductoScreen
import com.misproyectos.sistemadeinventario.ui.screens.ListaProductosScreen
import com.misproyectos.sistemadeinventario.viewmodel.ProductoViewModel

sealed class Screen(val route: String) {
    object Lista : Screen("lista")
    object Alta : Screen("alta")
    object Editar : Screen("editar/{productoId}") {
        fun createRoute(productoId: Int) = "editar/$productoId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Lista.route
    ) {
        composable(Screen.Lista.route) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Lista.route)
            }
            val viewModel: ProductoViewModel = viewModel(viewModelStoreOwner = parentEntry)
            ListaProductosScreen(
                viewModel = viewModel,
                onNavigateToAlta = { navController.navigate(Screen.Alta.route) },
                onNavigateToEditar = { id -> navController.navigate(Screen.Editar.createRoute(id)) }
            )
        }

        composable(Screen.Alta.route) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Lista.route)
            }
            val viewModel: ProductoViewModel = viewModel(viewModelStoreOwner = parentEntry)
            FormularioProductoScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Editar.route,
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Lista.route)
            }
            val viewModel: ProductoViewModel = viewModel(viewModelStoreOwner = parentEntry)
            val productoId = backStackEntry.arguments?.getInt("productoId") ?: 0
            EditarProductoScreen(
                productoId = productoId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}