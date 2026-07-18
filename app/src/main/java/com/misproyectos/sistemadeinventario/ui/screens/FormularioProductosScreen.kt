package com.misproyectos.sistemadeinventario.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.misproyectos.sistemadeinventario.model.Producto
import com.misproyectos.sistemadeinventario.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioProductoScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProductoViewModel = viewModel()
) {
    var nombre by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }

    var nombreError by remember { mutableStateOf<String?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }
    var precioError by remember { mutableStateOf<String?>(null) }

    var isSaving by remember { mutableStateOf(false) }
    val operationResult by viewModel.operationResult.collectAsState()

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
            TopAppBar(title = { Text("Nuevo Producto") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
                            val nuevoProducto = Producto(
                                nombre = nombre.trim(),
                                stock = stock.toInt(),
                                precio = precio.toDouble(),
                                categoria = categoria.trim().ifBlank { null }
                            )
                            viewModel.crearProducto(
                                producto = nuevoProducto,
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
                    Text("Guardar")
                }
            }
        }
    }
}