package com.example.smartvendors.domain.model

data class Capacitacion(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val imagen: String = "",
    val contenido: String = "",
    val duracion: String = "",
    val categoria: String = "",
    val activa: Boolean = true
)
