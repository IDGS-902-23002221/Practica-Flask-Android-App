package com.misproyectos.sistemadeinventario.model

data class Producto (
    val id: Int = 0,
    val nombre: String,
    val stock: Int,
    val precio: Double,
    val categoria: String? = null
)