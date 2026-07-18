package com.misproyectos.sistemadeinventario.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.misproyectos.sistemadeinventario.model.Producto
import com.misproyectos.sistemadeinventario.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarProductoScreen(
    productoId: Int,
    onNavigateBack: () -> Unit,
    viewModel: ProductoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val productoSeleccionado by viewModel.productoSeleccionado.collectAsState()
    val operationResult by viewModel.operationResult.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }

    var nombreError by remember { mutableStateOf<String?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }
    var precioError by remember { mutableStateOf<String?>(null) }

    var isSaving by remember { mutableStateOf(false) }
    var datosCargados by remember { mutableStateOf(false) }

    // Carga automática de los datos al abrir la pantalla (requisito del PDF)
    LaunchedEffect(productoId) {
        viewModel.cargarProducto(productoId)
    }

    // Cuando llega el producto del servidor, llenamos los campos UNA sola vez
    LaunchedEffect(productoSeleccionado) {
        productoSeleccionado?.let { producto ->
            if (!datosCargados) {
                nombre = producto.nombre
                stock = producto.stock.toString()
                precio = producto.precio.toString()
                categoria = producto.categoria ?: ""
                datosCargados = true
            }
        }
    }

    fun validar(): Boolean {
        var esValido = true

        nombreError = if (nombre.trim().length < 3) {
            esValido = false
            "El nombre debe tener al menos 3 caracteres"
        } else null

        stockError = if (stock.toIntOrNull() == null || stock.toInt() < 0) {
            esValido = false
            "Stock debe ser un número entero válido (0 o mayor)"
        } else null

        precioError = if (precio.toDoubleOrNull() == null || precio.toDouble() <= 0) {
            esValido = false
            "Precio debe ser un número mayor a 0"
        } else null

        return esValido
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Editar Producto") })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && !datosCargados -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.errorMessage != null && !datosCargados -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = uiState.errorMessage ?: "Error desconocido")
                        TextButton(onClick = { viewModel.cargarProducto(productoId) }) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre") },
                            isError = nombreError != null,
                            supportingText = { nombreError?.let { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = stock,
                            onValueChange = { stock = it },
                            label = { Text("Stock") },
                            isError = stockError != null,
                            supportingText = { stockError?.let { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = precio,
                            onValueChange = { precio = it },
                            label = { Text("Precio") },
                            isError = precioError != null,
                            supportingText = { precioError?.let { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = categoria,
                            onValueChange = { categoria = it },
                            label = { Text("Categoría (opcional)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        operationResult?.let {
                            Text(text = it)
                        }

                        if (isSaving) {
                            CircularProgressIndicator()
                        } else {
                            Button(
                                onClick = {
                                    if (validar()) {
                                        isSaving = true
                                        val productoActualizado = Producto(
                                            id = productoId,
                                            nombre = nombre.trim(),
                                            stock = stock.toInt(),
                                            precio = precio.toDouble(),
                                            categoria = categoria.trim().ifBlank { null }
                                        )
                                        viewModel.actualizarProducto(
                                            id = productoId,
                                            producto = productoActualizado,
                                            onSuccess = {
                                                isSaving = false
                                                onNavigateBack()
                                            },
                                            onError = {
                                                isSaving = false
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Actualizar")
                            }
                        }
                    }
                }
            }
        }
    }
}