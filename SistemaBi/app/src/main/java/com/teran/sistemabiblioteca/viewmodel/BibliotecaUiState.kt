package com.teran.sistemabiblioteca.viewmodel

import com.teran.sistemabiblioteca.data.Libro


data class BibliotecaUiState(
    val libros: List<Libro> = emptyList(),
    val isLoading: Boolean = false,         // Controla el CircularProgressIndicator
    val errorMessage: String? = null,       // Almacena el mensaje de error si ocurre
    val isSuccess: Boolean = false          // Para saber si una inserción/edición fue exitosa
)