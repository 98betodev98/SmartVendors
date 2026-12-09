package com.example.smartvendors.domain.model

data class PreguntaEvaluacion(
    val id: String = "",
    val enunciado: String = "",
    val opciones: List<String> = emptyList(),
    val respuestaCorrecta: Int = 0,
    val explicacion: String = ""
)