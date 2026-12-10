
package com.example.smartvendors.ui.cambiosdevoluciones

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.smartvendors.data.repository.SolicitudCambioRepository
import com.example.smartvendors.domain.model.SolicitudCambio
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisSolicitudesScreen(
    onBack: () -> Unit
) {
    val repository = remember {
        SolicitudCambioRepository()
    }

    val scope = rememberCoroutineScope()

    var solicitudes by remember {
        mutableStateOf<List<SolicitudCambio>>(emptyList())
    }

    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun cargarSolicitudes() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid.isNullOrBlank()) {
            error = "No se encontró una sesión de usuario."
            cargando = false
            return
        }

        scope.launch {
            cargando = true
            error = null

            repository.obtenerSolicitudes(uid)
                .onSuccess {
                    solicitudes = it
                }
                .onFailure {
                    error = it.message
                        ?: "No se pudieron cargar las solicitudes."
                }

            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarSolicitudes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis solicitudes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { cargarSolicitudes() }
                    ) {
                        Text("Actualizar")
                    }
                }
            )
        }
    ) { padding ->

        when {
            cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        error ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            solicitudes.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Todavía no tienes solicitudes registradas.")
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(solicitudes) { solicitud ->
                        SolicitudCard(solicitud)
                    }
                }
            }
        }
    }
}

@Composable
private fun SolicitudCard(solicitud: SolicitudCambio) {

    // Convertir Base64 a Bitmap para visualizar la fotografía.
    val bitmap = remember(solicitud.imagenEvidencia) {
        try {
            if (solicitud.imagenEvidencia.isNotBlank()) {
                val bytes = Base64.decode(
                    solicitud.imagenEvidencia,
                    Base64.DEFAULT
                )

                BitmapFactory.decodeByteArray(
                    bytes,
                    0,
                    bytes.size
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                solicitud.tituloProducto,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Pedido: #${solicitud.pedidoId.take(8)}")
            Text("Tipo: ${solicitud.tipo}")
            Text("Cantidad: ${solicitud.cantidad}")
            Text("Motivo: ${solicitud.motivo}")
            Text("Descripción: ${solicitud.descripcion}")

            Text(
                "Fecha: ${
                    SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                    ).format(Date(solicitud.fecha))
                }"
            )

            // EVIDENCIA FOTOGRÁFICA
            if (bitmap != null) {

                HorizontalDivider()

                Text(
                    "Evidencia fotográfica",
                    style = MaterialTheme.typography.titleSmall
                )

                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Fotografía de evidencia",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Fit
                )

            } else if (solicitud.imagenEvidencia.isNotBlank()) {

                Text(
                    "No se pudo visualizar la fotografía.",
                    color = MaterialTheme.colorScheme.error
                )

            } else {

                Text(
                    "Sin evidencia fotográfica",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Estado:")

                Spacer(modifier = Modifier.width(8.dp))

                SuggestionChip(
                    onClick = {},
                    label = {
                        Text(solicitud.estado)
                    }
                )
            }
        }
    }
}
