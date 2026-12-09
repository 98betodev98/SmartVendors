package com.example.smartvendors.domain.model

data class ProgresoCapacitacion(
    val capacitacionId: String = "",
    val completada: Boolean = false,
    val fechaCompletado: Long = 0L
)