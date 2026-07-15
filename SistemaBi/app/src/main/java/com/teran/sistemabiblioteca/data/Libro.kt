package com.teran.sistemabiblioteca.data

data class Libro(
    val id: Int? = null,
    val titulo: String,
    val autor: String,
    val editorial: String,
    val anio_publicacion: Int,
    val disponible: Int = 1
)