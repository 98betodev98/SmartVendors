
package com.example.smartvendors.ui.evaluacion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartvendors.data.repository.ResultadoEvaluacionRepository
import com.example.smartvendors.domain.model.ResultadoEvaluacion
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HistorialEvaluacionesScreen(
    onBack: () -> Unit
) {
    val repository = remember { ResultadoEvaluacionRepository() }
    val scope = rememberCoroutineScope()

    var resultados by remember {
        mutableStateOf<List<ResultadoEvaluacion>>(emptyList())
    }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun cargarResultados() {
        scope.launch {
            cargando = true
            error = null

            repository.obtenerResultados().fold(
                onSuccess = { resultados = it },
                onFailure = { error = it.message ?: "Error al cargar resultados" }
            )

            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarResultados()
    }

    val promedio = if (resultados.isNotEmpty()) {
        resultados.map { it.puntaje }.average()
    } else {
        0.0
    }

    val nivel = when {
        resultados.isEmpty() -> "Sin nivel"
        promedio < 12 -> "Sin nivel"
        promedio < 15 -> "Bronce"
        promedio < 18 -> "Plata"
        else -> "Oro"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Mi rendimiento",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = onBack) {
                Text("Volver")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (cargando) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (error != null) {
            Text(
                text = error!!,
                color = MaterialTheme.colorScheme.error
            )

            Button(onClick = { cargarResultados() }) {
                Text("Reintentar")
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Mi nivel actual")
                    Text(
                        nivel,
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Promedio: ${"%.2f".format(Locale.getDefault(), promedio)} / 20"
                    )

                    Text("Evaluaciones realizadas: ${resultados.size}")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Historial de evaluaciones",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (resultados.isEmpty()) {
                Text("Todavía no tienes evaluaciones registradas.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(resultados, key = { it.id }) { resultado ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    resultado.tituloCapacitacion,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text("Puntaje: ${resultado.puntaje} / 20")

                                Text(
                                    if (resultado.aprobado) {
                                        "Estado: Aprobado"
                                    } else {
                                        "Estado: Desaprobado"
                                    },
                                    color = if (resultado.aprobado) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )

                                val fecha = resultado.fecha?.toDate()?.let {
                                    SimpleDateFormat(
                                        "dd/MM/yyyy HH:mm",
                                        Locale.getDefault()
                                    ).format(it)
                                } ?: "Fecha no disponible"

                                Text(
                                    "Fecha: $fecha",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
