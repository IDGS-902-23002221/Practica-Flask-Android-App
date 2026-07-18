package com.misproyectos.sistemadeinventario.repository

import com.misproyectos.sistemadeinventario.model.Producto
import com.misproyectos.sistemadeinventario.network.RetrofitInstance

class ProductoRepository {
    private val api = RetrofitInstance.api
    suspend fun getProductos(): List<Producto> {
        return api.getProductos()
    }

    suspend fun getProducto(id: Int): Producto {
        return api.getProducto(id)
    }

    suspend fun createProducto(producto: Producto): Producto {
        return api.createProducto(producto)
    }

    suspend fun updateProducto(id: Int, producto: Producto): Producto {
        return api.updateProducto(id, producto)
    }

    suspend fun deleteProducto(id: Int) {
        api.deleteProducto(id)
    }

}