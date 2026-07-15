package com.teran.sistemabiblioteca.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teran.sistemabiblioteca.data.Libro
import com.teran.sistemabiblioteca.viewmodel.BibliotecaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibroFormScreen(
    viewModel: BibliotecaViewModel,
    libroId: Int? = null,
    onNavigateBack: () -> Unit
) {
    val state = viewModel.uiState
    val isEditMode = libroId != null

    // Campos del formulario
    var titulo by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var editorial by remember { mutableStateOf("") }
    var anioPublicacion by remember { mutableStateOf("") }
    var disponible by remember { mutableStateOf(1) } // 1 = Disponible, 0 = Prestado

    // Estados de validación local
    var tituloError by remember { mutableStateOf(false) }
    var autorError by remember { mutableStateOf(false) }
    var anioError by remember { mutableStateOf(false) }

    // Cargar datos si estamos editando
    LaunchedEffect(libroId, state.libros) {
        if (isEditMode) {
            val libro = state.libros.find { it.id == libroId }
            libro?.let {
                titulo = it.titulo
                autor = it.autor
                editorial = it.editorial
                anioPublicacion = it.anio_publicacion.toString()
                disponible = it.disponible
            }
        }
    }

    // Monitorear el éxito para regresar automáticamente
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.resetSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Modificar Ejemplar" else "Nuevo Ejemplar",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaderaOscura)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(PergaminoClaro)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Icono decorativo superior
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = DoradoViejo,
                    modifier = Modifier
                        .size(72.dp)
                        .padding(bottom = 8.dp)
                )

                // Tarjeta contenedora del Formulario (Efecto Ficha Catálogo)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PapelTarjeta),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Datos del Libro",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaderaOscura
                        )

                        // 1. Campo Título
                        OutlinedTextField(
                            value = titulo,
                            onValueChange = {
                                titulo = it
                                tituloError = it.isBlank()
                            },
                            label = { Text("Título del libro", fontFamily = FontFamily.Serif) },
                            isError = tituloError,
                            supportingText = { if (tituloError) Text("El título es obligatorio", color = RojoInactivo) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaderaOscura,
                                focusedLabelColor = MaderaOscura,
                                cursorColor = MaderaOscura
                            ),
                            singleLine = true
                        )

                        // 2. Campo Autor
                        OutlinedTextField(
                            value = autor,
                            onValueChange = {
                                autor = it
                                autorError = it.trim().length < 3
                            },
                            label = { Text("Autor", fontFamily = FontFamily.Serif) },
                            isError = autorError,
                            supportingText = { if (autorError) Text("Mínimo 3 caracteres", color = RojoInactivo) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaderaOscura,
                                focusedLabelColor = MaderaOscura,
                                cursorColor = MaderaOscura
                            ),
                            singleLine = true
                        )

                        // 3. Campo Editorial
                        OutlinedTextField(
                            value = editorial,
                            onValueChange = { editorial = it },
                            label = { Text("Editorial", fontFamily = FontFamily.Serif) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaderaOscura,
                                focusedLabelColor = MaderaOscura,
                                cursorColor = MaderaOscura
                            ),
                            singleLine = true
                        )

                        // 4. Campo Año de Publicación
                        OutlinedTextField(
                            value = anioPublicacion,
                            onValueChange = {
                                anioPublicacion = it
                                anioError = it.toIntOrNull() == null && it.isNotEmpty()
                            },
                            label = { Text("Año de publicación", fontFamily = FontFamily.Serif) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = anioError,
                            supportingText = { if (anioError) Text("Introduce un año válido", color = RojoInactivo) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaderaOscura,
                                focusedLabelColor = MaderaOscura,
                                cursorColor = MaderaOscura
                            ),
                            singleLine = true
                        )

                        // 5. Selector de Disponibilidad (Solo visible en Modo Edición)
                        if (isEditMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Estado del ejemplar:",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 14.sp,
                                    color = MaderaOscura
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = disponible == 1,
                                        onClick = { disponible = 1 },
                                        colors = RadioButtonDefaults.colors(selectedColor = MaderaOscura)
                                    )
                                    Text("Disponible", fontSize = 14.sp, fontFamily = FontFamily.Serif)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    RadioButton(
                                        selected = disponible == 0,
                                        onClick = { disponible = 0 },
                                        colors = RadioButtonDefaults.colors(selectedColor = MaderaOscura)
                                    )
                                    Text("Prestado", fontSize = 14.sp, fontFamily = FontFamily.Serif)
                                }
                            }
                        }
                    }
                }

                // Mostrar mensaje de error general si la API falla
                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage,
                        color = RojoInactivo,
                        fontFamily = FontFamily.Serif,
                        fontSize = 14.sp
                    )
                }

                // Botón de Acción Principal (Guardar / Actualizar)
                Button(
                    onClick = {
                        val anioInt = anioPublicacion.toIntOrNull() ?: 0
                        tituloError = titulo.isBlank()
                        autorError = autor.trim().length < 3
                        anioError = anioInt <= 0

                        if (!tituloError && !autorError && !anioError) {
                            val libro = Libro(
                                id = libroId,
                                titulo = titulo.trim(),
                                autor = autor.trim(),
                                editorial = editorial.trim(),
                                anio_publicacion = anioInt,
                                disponible = disponible
                            )

                            if (isEditMode) {
                                viewModel.updateLibro(libroId!!, libro)
                            } else {
                                viewModel.addLibro(libro)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaderaOscura,
                        disabledContainerColor = Color.Gray
                    ),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = if (isEditMode) "Actualizar Registro" else "Registrar Ejemplar",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}