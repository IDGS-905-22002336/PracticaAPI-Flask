package com.teran.sistemabiblioteca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.teran.sistemabiblioteca.ui.LibroFormScreen
import com.teran.sistemabiblioteca.ui.LibroListScreen
import com.teran.sistemabiblioteca.viewmodel.BibliotecaViewModel

class MainActivity : ComponentActivity() {

    // Inicializamos el ViewModel que maneja los datos
    private val viewModel: BibliotecaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Aplicamos el tema de la aplicación
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Configuración del sistema de navegación (NavHost)
                    NavHost(
                        navController = navController,
                        startDestination = "lista" // 👈 Indica que iniciará directo en la lista de libros
                    ) {
                        // 1. Pantalla del Listado Principal
                        composable("lista") {
                            LibroListScreen(
                                viewModel = viewModel,
                                onNavigateToAdd = { navController.navigate("formulario") },
                                onNavigateToEdit = { id -> navController.navigate("formulario?id=$id") }
                            )
                        }

                        // 2. Pantalla del Formulario (para agregar o editar)
                        composable("formulario?id={id}") { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                            LibroFormScreen(
                                viewModel = viewModel,
                                libroId = id,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}