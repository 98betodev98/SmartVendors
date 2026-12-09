
package com.example.smartvendors.ui.capacitaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartvendors.domain.model.Capacitacion

@Composable
fun DetalleCapacitacionScreen(
    capacitacion: Capacitacion,
    viewModel: CapacitacionViewModel,
    onBack: () -> Unit,
    onEvaluationClick: (Capacitacion) -> Unit = {}
) {
    val completadas by viewModel.capacitacionesCompletadas.collectAsState()
    val isMarkingCompleted by viewModel.isMarkingCompleted.collectAsState()
    val completionMessage by viewModel.completionMessage.collectAsState()

    val isCompleted = capacitacion.id in completadas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = capacitacion.categoria,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = capacitacion.titulo,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = capacitacion.descripcion,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Duración estimada: ${capacitacion.duracion}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Contenido de la capacitación",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = capacitacion.contenido.ifBlank {
                "El contenido de esta capacitación aún no está disponible."
            },
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (isCompleted) {
            Text(
                text = "✓ Capacitación completada",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        } else {
            Button(
                onClick = {
                    viewModel.marcarComoCompletada(capacitacion.id)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isMarkingCompleted
            ) {
                if (isMarkingCompleted) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Marcar como completada")
                }
            }
        }

        completionMessage?.let { mensaje ->
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = mensaje,
                color = if (isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // HU14: ACCESO A LA EVALUACIÓN
        Button(
            onClick = {
                onEvaluationClick(capacitacion)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Realizar evaluación")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors()
        ) {
            Text("Volver a capacitaciones")
        }
    }
}
