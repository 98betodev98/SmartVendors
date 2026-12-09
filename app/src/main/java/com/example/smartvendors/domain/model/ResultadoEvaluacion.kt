
package com.example.smartvendors.domain.model

import com.google.firebase.Timestamp

data class ResultadoEvaluacion(
    val id: String = "",
    val usuarioId: String = "",
    val evaluacionId: String = "",
    val capacitacionId: String = "",
    val tituloCapacitacion: String = "",
    val puntaje: Int = 0,
    val aprobado: Boolean = false,
    val fecha: Timestamp? = null
)
