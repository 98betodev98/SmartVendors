package com.example.smartvendors.domain.model

data class Evaluacion(
    val id: String = "",
    val capacitacionId: String = "",
    val titulo: String = "",
    val preguntas: List<PreguntaEvaluacion> = emptyList()
)
