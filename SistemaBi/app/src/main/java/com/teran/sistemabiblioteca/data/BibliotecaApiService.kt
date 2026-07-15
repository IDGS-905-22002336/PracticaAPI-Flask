package com.teran.sistemabiblioteca.data

import com.teran.sistemabiblioteca.data.Libro
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface BibliotecaApiService {

    // Consultar todos los libros (GET)
    @GET("api/libros")
    suspend fun getLibros(): Response<List<Libro>>

    // Agregar un libro (POST)
    @POST("api/libros")
    suspend fun addLibro(@Body libro: Libro): Response<Map<String, Any>>

    // Modificar un libro (PUT)
    @PUT("api/libros/{id}")
    suspend fun updateLibro(@Path("id") id: Int, @Body libro: Libro): Response<Map<String, Any>>

    // Eliminar un libro (DELETE)
    @DELETE("api/libros/{id}")
    suspend fun deleteLibro(@Path("id") id: Int): Response<Map<String, Any>>
}