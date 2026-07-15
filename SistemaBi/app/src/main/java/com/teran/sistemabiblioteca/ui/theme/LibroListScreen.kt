package com.teran.sistemabiblioteca.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teran.sistemabiblioteca.data.Libro
import com.teran.sistemabiblioteca.viewmodel.BibliotecaViewModel

val MaderaOscura = Color(0xFF3E2723)
val PergaminoClaro = Color(0xFFFDFBF7)
val DoradoViejo = Color(0xFF8D6E63)
val PapelTarjeta = Color(0xFFFFFFFF)
val VerdeDisponible = Color(0xFF2E7D32)
val RojoInactivo = Color(0xFFC62828)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibroListScreen(
    viewModel: BibliotecaViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val state = viewModel.uiState

    // 🟢 ESTADOS PARA EL DIÁLOGO DE ELIMINACIÓN
    var showDeleteDialog by remember { mutableStateOf(false) }
    var libroSeleccionado by remember { mutableStateOf<Libro?>(null) }

    // 🟢 COMPONENTE DEL ALERTDIALOG
    if (showDeleteDialog && libroSeleccionado != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "Confirmar eliminación",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Gusta eliminar \"${libroSeleccionado?.titulo}\"?",
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        libroSeleccionado?.id?.let { id ->
                            viewModel.deleteLibro(id)
                        }
                        showDeleteDialog = false
                        libroSeleccionado = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = RojoInactivo)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    libroSeleccionado = null
                }) {
                    Text("Cancelar", color = Color.Gray)
                }
            },
            containerColor = PapelTarjeta,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Book, contentDescription = null, tint = Color.White, modifier = Modifier.padding(end = 8.dp))
                        Text(text = "Biblioteca Terán", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaderaOscura)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = MaderaOscura,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Libro")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nuevo Libro", fontFamily = FontFamily.Serif)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(PergaminoClaro)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = MaderaOscura)
                }
                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.errorMessage, color = RojoInactivo, fontFamily = FontFamily.Serif, fontSize = 16.sp, modifier = Modifier.padding(bottom = 16.dp))
                        Button(onClick = { viewModel.getLibros() }, colors = ButtonDefaults.buttonColors(containerColor = MaderaOscura)) {
                            Text("Reintentar", color = Color.White)
                        }
                    }
                }
                state.libros.isEmpty() -> {
                    Text(text = "La estantería está vacía.\nAgrega un nuevo ejemplar.", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = DoradoViejo, modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.libros) { libro ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = PapelTarjeta),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.width(6.dp).height(80.dp).background(brush = Brush.verticalGradient(colors = listOf(DoradoViejo, MaderaOscura)), shape = RoundedCornerShape(3.dp)))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = libro.titulo, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaderaOscura, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(text = "por ${libro.autor}", fontFamily = FontFamily.Serif, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
                                        Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "${libro.editorial} (${libro.anio_publicacion})", fontFamily = FontFamily.SansSerif, fontSize = 12.sp, color = DoradoViejo)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            val disponibleText = if (libro.disponible == 1) "Disponible" else "Prestado"
                                            val disponibleColor = if (libro.disponible == 1) VerdeDisponible else RojoInactivo
                                            Text(text = disponibleText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = disponibleColor, modifier = Modifier.background(disponibleColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(onClick = { onNavigateToEdit(libro.id ?: 0) }) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar", tint = DoradoViejo)
                                        }

                                        // ⚠️ CAMBIO AQUÍ: En lugar de borrar directo, abre el diálogo guardando el libro seleccionado
                                        IconButton(onClick = {
                                            libroSeleccionado = libro
                                            showDeleteDialog = true
                                        }) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = RojoInactivo.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}