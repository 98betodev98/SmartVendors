
package com.example.smartvendors.ui.cambiosdevoluciones

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvendors.domain.model.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CambiosDevolucionesScreen(
    onBack: () -> Unit,
    viewModel: CambiosDevolucionesViewModel = viewModel()
) {
    val pedidos by viewModel.pedidos.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var pedidoSeleccionado by remember {
        mutableStateOf<Order?>(null)
    }

    var productoSeleccionado by remember {
        mutableStateOf<com.example.smartvendors.domain.model.CartItem?>(null)
    }

    BackHandler {
        when {
            productoSeleccionado != null ->
                productoSeleccionado = null

            pedidoSeleccionado != null ->
                pedidoSeleccionado = null

            else -> onBack()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.cargarPedidos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Cambios y devoluciones")
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            when {
                                productoSeleccionado != null ->
                                    productoSeleccionado = null

                                pedidoSeleccionado != null ->
                                    pedidoSeleccionado = null

                                else -> onBack()
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { padding ->

        when {

            // FORMULARIO DE SOLICITUD
            productoSeleccionado != null && pedidoSeleccionado != null -> {

                SolicitudCambioScreen(
                    pedidoId = pedidoSeleccionado!!.id,
                    producto = productoSeleccionado!!,
                    onBack = {
                        productoSeleccionado = null
                    },
                    onSuccess = {
                        productoSeleccionado = null
                        pedidoSeleccionado = null
                        viewModel.cargarPedidos()
                    }
                )
            }

            // LISTA DE PEDIDOS
            pedidoSeleccionado == null -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {

                    Text(
                        "Selecciona un pedido",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    when {

                        isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        error != null -> {
                            Text(
                                text = error ?: "",
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        pedidos.isEmpty() -> {
                            Text("No tienes pedidos registrados.")
                        }

                        else -> {

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                items(pedidos) { pedido ->

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                pedidoSeleccionado = pedido
                                            }
                                    ) {

                                        Column(
                                            modifier = Modifier.padding(16.dp)
                                        ) {

                                            Text(
                                                "Pedido #${pedido.id.take(8)}",
                                                style = MaterialTheme.typography.titleMedium
                                            )

                                            Text("Estado: ${pedido.estado}")

                                            Text(
                                                "Fecha: ${
                                                    SimpleDateFormat(
                                                        "dd/MM/yyyy HH:mm",
                                                        Locale.getDefault()
                                                    ).format(Date(pedido.fecha))
                                                }"
                                            )

                                            Text("Productos: ${pedido.items.size}")

                                            Text(
                                                "Total: S/ %.2f".format(pedido.total)
                                            )

                                            Text(
                                                "Ver productos",
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // LISTA DE PRODUCTOS DEL PEDIDO
            else -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {

                    Text(
                        "Productos del pedido",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(
                        onClick = {
                            pedidoSeleccionado = null
                        }
                    ) {
                        Text("← Volver a pedidos")
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(pedidoSeleccionado!!.items) { producto ->

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Icon(
                                        Icons.Default.ShoppingBag,
                                        contentDescription = null
                                    )

                                    Spacer(
                                        modifier = Modifier.width(12.dp)
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            producto.title,
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        Text(
                                            "Cantidad comprada: ${producto.quantity}"
                                        )

                                        Text(
                                            "Precio: S/ %.2f".format(producto.price)
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            productoSeleccionado = producto
                                        }
                                    ) {
                                        Text("Solicitar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
