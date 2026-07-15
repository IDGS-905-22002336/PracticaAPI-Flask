package com.teran.sistemabiblioteca.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teran.sistemabiblioteca.data.Libro
import com.teran.sistemabiblioteca.data.RetrofitClient
import kotlinx.coroutines.launch
import java.io.IOException

class BibliotecaViewModel : ViewModel() {

    var uiState by mutableStateOf(BibliotecaUiState())
        private set

    init {
        getLibros() // Carga los libros automáticamente al iniciar
    }

    // 1. OBTENER LIBROS (GET)
    fun getLibros() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = RetrofitClient.apiService.getLibros()
                if (response.isSuccessful && response.body() != null) {
                    uiState = uiState.copy(libros = response.body()!!, isLoading = false)
                } else {
                    uiState = uiState.copy(isLoading = false, errorMessage = "Error interno del servidor (Code: ${response.code()})")
                }
            } catch (e: IOException) {
                // Captura si no hay internet o el servidor Flask está apagado
                uiState = uiState.copy(isLoading = false, errorMessage = "No se pudo conectar con el servidor. Verifica tu conexión.")
            } catch (e: Exception) {
                // Esto te pintará en rojo en tu celular la causa exacta del error
                uiState = uiState.copy(isLoading = false, errorMessage = "Error: ${e.localizedMessage}")
            }
        }
    }

    // 2. AGREGAR LIBRO (POST)
    fun addLibro(libro: Libro) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isSuccess = false)
            try {
                val response = RetrofitClient.apiService.addLibro(libro)
                if (response.isSuccessful) {
                    uiState = uiState.copy(isLoading = false, isSuccess = true)
                    getLibros() // Recargamos la lista
                } else {
                    uiState = uiState.copy(isLoading = false, errorMessage = "Error al registrar el libro.")
                }
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, errorMessage = "Error de red al intentar registrar.")
            }
        }
    }

    // 3. EDITAR LIBRO (PUT)
    fun updateLibro(id: Int, libro: Libro) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isSuccess = false)
            try {
                val response = RetrofitClient.apiService.updateLibro(id, libro)
                if (response.isSuccessful) {
                    uiState = uiState.copy(isLoading = false, isSuccess = true)
                    getLibros()
                } else {
                    uiState = uiState.copy(isLoading = false, errorMessage = "Error al actualizar el libro.")
                }
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, errorMessage = "Error de red al intentar actualizar.")
            }
        }
    }

    // 4. ELIMINAR LIBRO (DELETE)
    fun deleteLibro(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = RetrofitClient.apiService.deleteLibro(id)
                if (response.isSuccessful) {
                    getLibros() // Recarga la lista sin el elemento borrado
                } else {
                    uiState = uiState.copy(isLoading = false, errorMessage = "Error al eliminar el libro.")
                }
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, errorMessage = "Error de red al intentar eliminar.")
            }
        }
    }

    // Limpiar el estado de éxito tras navegar
    fun resetSuccess() {
        uiState = uiState.copy(isSuccess = false)
    }
}