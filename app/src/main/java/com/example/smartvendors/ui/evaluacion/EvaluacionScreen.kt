
package com.example.smartvendors.ui.evaluacion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartvendors.data.repository.EvaluacionRepository
import com.example.smartvendors.data.repository.ResultadoEvaluacionRepository
import com.example.smartvendors.domain.model.Capacitacion
import com.example.smartvendors.domain.model.ResultadoEvaluacion
import kotlinx.coroutines.launch

@Composable
fun EvaluacionScreen(
    capacitacion: Capacitacion,
    onBack: () -> Unit
) {
    val evaluacion = remember(capacitacion.id) {
        EvaluacionRepository()
            .obtenerEvaluaciones(listOf(capacitacion))
            .firstOrNull()
    }

    if (evaluacion == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No se encontró una evaluación para esta capacitación.")

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onBack) {
                Text("Regresar")
            }
        }
        return
    }

    val respuestas = remember(evaluacion.id) {
        mutableStateListOf<Int?>().apply {
            repeat(evaluacion.preguntas.size) {
                add(null)
            }
        }
    }

    val repository = remember {
        ResultadoEvaluacionRepository()
    }

    val scope = rememberCoroutineScope()

    var preguntaActual by remember(evaluacion.id) {
        mutableStateOf(0)
    }

    var finalizada by remember(evaluacion.id) {
        mutableStateOf(false)
    }

    var enviando by remember(evaluacion.id) {
        mutableStateOf(false)
    }

    var guardado by remember(evaluacion.id) {
        mutableStateOf(false)
    }

    var errorGuardado by remember(evaluacion.id) {
        mutableStateOf<String?>(null)
    }

    val puntaje = evaluacion.preguntas.indices.sumOf { indice ->
        if (respuestas[indice] == evaluacion.preguntas[indice].respuestaCorrecta) {
            4
        } else {
            0
        }
    }

    fun guardarResultado() {
        if (enviando || guardado) return

        scope.launch {
            enviando = true
            errorGuardado = null

            val resultado = ResultadoEvaluacion(
                evaluacionId = evaluacion.id,
                capacitacionId = capacitacion.id,
                tituloCapacitacion = capacitacion.titulo,
                puntaje = puntaje,
                aprobado = puntaje >= 12
            )

            val respuesta = repository.guardarResultado(resultado)

            respuesta.fold(
                onSuccess = {
                    guardado = true
                },
                onFailure = { error ->
                    errorGuardado = error.message
                        ?: "No se pudo guardar el resultado."
                }
            )

            enviando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Evaluación",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = capacitacion.titulo,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (!finalizada) {

            val pregunta = evaluacion.preguntas[preguntaActual]

            Text(
                text = "Pregunta ${preguntaActual + 1} de ${evaluacion.preguntas.size}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = pregunta.enunciado,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            pregunta.opciones.forEachIndexed { indice, opcion ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            respuestas[preguntaActual] = indice
                        },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = respuestas[preguntaActual] == indice,
                            onClick = {
                                respuestas[preguntaActual] = indice
                            }
                        )

                        Text(
                            text = opcion,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (preguntaActual < evaluacion.preguntas.lastIndex) {
                        preguntaActual++
                    } else {
                        finalizada = true
                        guardarResultado()
                    }
                },
                enabled = respuestas[preguntaActual] != null && !enviando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (preguntaActual == evaluacion.preguntas.lastIndex) {
                        "Finalizar evaluación"
                    } else {
                        "Siguiente pregunta"
                    }
                )
            }

        } else {

            val aprobado = puntaje >= 12

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (aprobado) {
                            "¡Evaluación aprobada!"
                        } else {
                            "Evaluación no aprobada"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (aprobado) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "$puntaje / 20",
                        style = MaterialTheme.typography.displayMedium
                    )

                    Text("Puntaje obtenido")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (aprobado) {
                            "¡Felicitaciones! Has superado la evaluación."
                        } else {
                            "Necesitas obtener al menos 12 puntos para aprobar."
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (enviando) {
                CircularProgressIndicator()

                Text("Guardando resultado en Firebase...")
            } else if (guardado) {
                Text(
                    text = "Resultado guardado correctamente.",
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = errorGuardado
                        ?: "No se pudo guardar el resultado.",
                    color = MaterialTheme.colorScheme.error
                )

                Button(
                    onClick = { guardarResultado() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !enviando
                ) {
                    Text("Reintentar guardado")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Revisión de respuestas",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            evaluacion.preguntas.forEachIndexed { indice, item ->
                val correcta =
                    respuestas[indice] == item.respuestaCorrecta

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${indice + 1}. ${item.enunciado}",
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = if (correcta) {
                                "Respuesta correcta"
                            } else {
                                "Respuesta incorrecta"
                            },
                            color = if (correcta) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )

                        Text(
                            text = "Respuesta correcta: ${item.opciones[item.respuestaCorrecta]}"
                        )

                        if (item.explicacion.isNotBlank()) {
                            Text(
                                text = item.explicacion,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Regresar a la capacitación")
            }
        }
    }
}
