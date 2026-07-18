package com.misproyectos.sistemadeinventario.network

import com.misproyectos.sistemadeinventario.model.Producto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @GET("productos")
    suspend fun getProductos(): List<Producto>

    @GET("productos/{id}")
    suspend fun getProducto(@Path("id") id: Int): Producto

    @POST("productos")
    suspend fun createProducto(@Body producto: Producto): Producto

    @PUT("productos/{id}")
    suspend fun updateProducto(
        @Path("id") id: Int,
        @Body producto: Producto
    ): Producto

    @DELETE("productos/{id}")
    suspend fun deleteProducto(@Path("id") id: Int): Response<Unit>
}