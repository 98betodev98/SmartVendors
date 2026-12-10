package com.example.smartvendors.ui.cambiosdevoluciones

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.smartvendors.data.repository.SolicitudCambioRepository
import com.example.smartvendors.domain.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@Composable
fun SolicitudCambioScreen(
    pedidoId: String,
    producto: CartItem,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {

    val repository = remember {
        SolicitudCambioRepository()
    }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var tipo by remember { mutableStateOf("Cambio") }
    var motivo by remember { mutableStateOf("Producto defectuoso") }
    var descripcion by remember { mutableStateOf("") }
    var cantidad by remember { mutableIntStateOf(1) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    var imagenBase64 by remember { mutableStateOf("") }
    var imagenPreview by remember { mutableStateOf<Bitmap?>(null) }
    var procesandoImagen by remember { mutableStateOf(false) }

    val motivos = listOf(
        "Producto defectuoso",
        "Producto equivocado",
        "Producto dañado",
        "Otro"
    )

    // SELECTOR DE IMAGEN
    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        if (uri != null) {
            scope.launch {
                procesandoImagen = true
                mensaje = null

                try {
                    val resultado = withContext(Dispatchers.IO) {
                        comprimirImagen(context, uri)
                    }

                    imagenPreview = resultado.first
                    imagenBase64 = resultado.second

                } catch (e: Exception) {
                    mensaje = e.message
                        ?: "No se pudo procesar la fotografía."
                    imagenPreview = null
                    imagenBase64 = ""
                }

                procesandoImagen = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Nueva solicitud",
            style = MaterialTheme.typography.titleLarge
        )

        HorizontalDivider()

        // INFORMACIÓN DEL PRODUCTO
        Text(
            producto.title,
            style = MaterialTheme.typography.titleMedium
        )

        Text("Cantidad comprada: ${producto.quantity}")

        Text("Precio: S/ %.2f".format(producto.price))

        // TIPO DE SOLICITUD
        Text(
            "Tipo de solicitud",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = tipo == "Cambio",
                onClick = { tipo = "Cambio" },
                label = { Text("Cambio") }
            )

            FilterChip(
                selected = tipo == "Devolución",
                onClick = { tipo = "Devolución" },
                label = { Text("Devolución") }
            )
        }

        // MOTIVO
        Text(
            "Motivo",
            style = MaterialTheme.typography.titleMedium
        )

        motivos.forEach { opcion ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = motivo == opcion,
                    onClick = { motivo = opcion }
                )

                Text(opcion)
            }
        }

        // CANTIDAD
        Text(
            "Cantidad a solicitar",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { if (cantidad > 1) cantidad-- },
                enabled = cantidad > 1
            ) {
                Text("-")
            }

            Text(
                "$cantidad",
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            OutlinedButton(
                onClick = {
                    if (cantidad < producto.quantity) cantidad++
                },
                enabled = cantidad < producto.quantity
            ) {
                Text("+")
            }
        }

        // DESCRIPCIÓN
        OutlinedTextField(
            value = descripcion,
            onValueChange = {
                descripcion = it
                mensaje = null
            },
            label = { Text("Descripción del problema") },
            placeholder = {
                Text("Explica brevemente el motivo...")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        // EVIDENCIA FOTOGRÁFICA
        HorizontalDivider()

        Text(
            "Evidencia fotográfica",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            "Adjunta una fotografía del producto como evidencia."
        )

        OutlinedButton(
            onClick = {
                selectorImagen.launch("image/*")
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !procesandoImagen && !guardando
        ) {
            Text(
                if (imagenPreview != null)
                    "Cambiar fotografía"
                else
                    "Seleccionar fotografía"
            )
        }

        if (procesandoImagen) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Procesando fotografía...")
            }
        }

        // VISTA PREVIA
        imagenPreview?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Evidencia del producto",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                "Fotografía adjunta correctamente.",
                color = MaterialTheme.colorScheme.primary
            )

            TextButton(
                onClick = {
                    imagenPreview = null
                    imagenBase64 = ""
                },
                enabled = !guardando
            ) {
                Text("Eliminar fotografía")
            }
        }

        // MENSAJE
        mensaje?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error
            )
        }

        // REGISTRAR SOLICITUD
        Button(
            onClick = {

                val uid = FirebaseAuth
                    .getInstance()
                    .currentUser?.uid

                if (uid.isNullOrBlank()) {
                    mensaje = "No se encontró una sesión de usuario."

                } else if (descripcion.isBlank()) {
                    mensaje = "Describe brevemente el problema."

                } else if (procesandoImagen) {
                    mensaje = "Espera a que termine el procesamiento de la fotografía."

                } else {

                    scope.launch {

                        guardando = true
                        mensaje = null

                        repository.registrarSolicitud(
                            uid = uid,
                            pedidoId = pedidoId,
                            productId = producto.productId,
                            tituloProducto = producto.title,
                            cantidad = cantidad,
                            tipo = tipo,
                            motivo = motivo,
                            descripcion = descripcion.trim(),
                            imagenEvidencia = imagenBase64
                        ).onSuccess {
                            onSuccess()
                        }.onFailure {
                            mensaje = it.message
                                ?: "No se pudo registrar la solicitud."
                        }

                        guardando = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !guardando && !procesandoImagen
        ) {

            if (guardando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Registrar solicitud")
            }
        }

        // CANCELAR
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !guardando && !procesandoImagen
        ) {
            Text("Cancelar")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// COMPRIMIR Y CONVERTIR IMAGEN A BASE64
private fun comprimirImagen(
    context: Context,
    uri: Uri
): Pair<Bitmap, String> {

    val input = context.contentResolver.openInputStream(uri)
        ?: throw Exception("No se pudo abrir la imagen.")

    val original = input.use {
        BitmapFactory.decodeStream(it)
    } ?: throw Exception("La imagen seleccionada no es válida.")

    // Reducir dimensiones para ahorrar espacio.
    val maxDimension = 800

    val escala = minOf(
        1f,
        maxDimension.toFloat() / maxOf(original.width, original.height)
    )

    val ancho = (original.width * escala).toInt().coerceAtLeast(1)
    val alto = (original.height * escala).toInt().coerceAtLeast(1)

    val bitmap = if (
        ancho != original.width || alto != original.height
    ) {
        Bitmap.createScaledBitmap(original, ancho, alto, true)
    } else {
        original
    }

    // Intentar comprimir hasta conseguir un tamaño adecuado.
    for (calidad in listOf(60, 50, 40, 30)) {

        val output = ByteArrayOutputStream()

        bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            calidad,
            output
        )

        val bytes = output.toByteArray()

        // Límite preventivo para no acercarnos al máximo de Firestore.
        if (bytes.size <= 450 * 1024) {

            val base64 = Base64.encodeToString(
                bytes,
                Base64.NO_WRAP
            )

            return Pair(bitmap, base64)
        }
    }

    throw Exception(
        "La fotografía es demasiado grande. Selecciona otra imagen."
    )
}
