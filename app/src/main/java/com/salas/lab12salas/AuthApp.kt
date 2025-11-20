package com.salas.lab12salas

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val CURSOS = "curso"
    const val PANTALLA_AGREGAR = "agregar"

}

@Composable
fun AuthApp() {
    val navController = rememberNavController()
    GrafoNavegacion(navController = navController)
}

@Composable
fun GrafoNavegacion(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Rutas.REGISTRO) },
                onLoginSuccess = {
                    navController.navigate(Rutas.CURSOS) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.REGISTRO) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Rutas.CURSOS) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Rutas.CURSOS) {
            PantallaCursos(
                alAgregar = {
                    navController.navigate(Rutas.PANTALLA_AGREGAR)
                },
                alEditar = {},
                alSalir = {
                    Firebase.auth.signOut()
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.CURSOS) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.PANTALLA_AGREGAR) {
            PantallaAgregarCurso(
                alVolver = { navController.popBackStack() }
            )
        }
    }
}
