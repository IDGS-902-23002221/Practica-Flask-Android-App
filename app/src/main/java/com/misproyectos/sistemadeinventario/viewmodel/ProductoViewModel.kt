package com.misproyectos.sistemadeinventario.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.misproyectos.sistemadeinventario.model.Producto
import com.misproyectos.sistemadeinventario.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import com.google.gson.stream.MalformedJsonException

// Estado de la pantalla principal (lista)
data class ProductoUiState(
    val productos: List<Producto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ProductoViewModel : ViewModel() {

    private val repository = ProductoRepository()

    private val _uiState = MutableStateFlow(ProductoUiState())
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    private val _productoSeleccionado = MutableStateFlow<Producto?>(null)
    val productoSeleccionado: StateFlow<Producto?> = _productoSeleccionado.asStateFlow()

    private val _operationResult = MutableStateFlow<String?>(null)
    val operationResult: StateFlow<String?> = _operationResult.asStateFlow()

    init {
        cargarProductos()
    }

    // Traduce cualquier excepción de red/servidor a un mensaje claro para el usuario


    private fun mensajeDeError(e: Exception): String {
        return when (e) {
            is UnknownHostException ->
                "No hay conexión a Internet. Verifica tu red."
            is ConnectException ->
                "No se pudo conectar con el servidor. Verifica tu red."
            is SocketTimeoutException ->
                "El servidor tardó demasiado en responder. Intenta de nuevo."
            is MalformedJsonException ->
                "Error al procesar los datos recibidos del servidor."
            is HttpException ->
                "Error del servidor: ${e.code()}"
            is IOException ->
                "Error de conexión. Verifica tu red."
            else ->
                "Ocurrió un error inesperado. Intenta de nuevo."
        }
    }

    fun cargarProductos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val lista = repository.getProductos()
                _uiState.value = _uiState.value.copy(
                    productos = lista,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = mensajeDeError(e)
                )
            }
        }
    }

    fun cargarProducto(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val producto = repository.getProducto(id)
                _productoSeleccionado.value = producto
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = mensajeDeError(e)
                )
            }
        }
    }

    fun crearProducto(
        producto: Producto,
        onSuccess: () -> Unit,
        onError: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.createProducto(producto)
                onSuccess()
                cargarProductos()
            } catch (e: Exception) {
                _operationResult.value = mensajeDeError(e)
                onError()
            }
        }
    }

    fun actualizarProducto(
        id: Int,
        producto: Producto,
        onSuccess: () -> Unit,
        onError: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.updateProducto(id, producto)
                onSuccess()
                cargarProductos()
            } catch (e: Exception) {
                _operationResult.value = mensajeDeError(e)
                onError()
            }
        }
    }

    fun eliminarProducto(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteProducto(id)
                cargarProductos()
            } catch (e: Exception) {
                _operationResult.value = mensajeDeError(e)
            }
        }
    }

    fun limpiarError() {
        _operationResult.value = null
    }
}