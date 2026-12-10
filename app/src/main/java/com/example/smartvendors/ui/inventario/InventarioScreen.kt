
package com.example.smartvendors.ui.inventario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvendors.ui.catalog.CatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventarioScreen(
    onBack: () -> Unit,
    viewModel: CatalogViewModel = viewModel()
) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }

    var productoSeleccionado by remember {
        mutableStateOf<com.example.smartvendors.domain.model.Product?>(null)
    }

    var nuevoStock by remember {
        mutableStateOf("")
    }

    val isUpdatingStock by viewModel.isUpdatingStock.collectAsStateWithLifecycle()
    val stockMessage by viewModel.stockMessage.collectAsStateWithLifecycle()

    val stockUpdateSuccess by viewModel.stockUpdateSuccess.collectAsStateWithLifecycle()

    LaunchedEffect(stockUpdateSuccess) {
        if (stockUpdateSuccess) {
            productoSeleccionado = null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    val productosFiltrados = products.filter { producto ->
        val coincideBusqueda =
            producto.title.contains(busqueda, ignoreCase = true) ||
                    producto.category.contains(busqueda, ignoreCase = true) ||
                    producto.brand.contains(busqueda, ignoreCase = true)

        val coincideFiltro = when (filtro) {
            "Stock bajo" -> producto.stock in 1..10
            "Sin stock" -> producto.stock <= 0
            "Disponible" -> producto.stock > 10
            else -> true
        }

        coincideBusqueda && coincideFiltro
    }

    val totalProductos = products.size
    val stockBajo = products.count { it.stock in 1..10 }
    val sinStock = products.count { it.stock <= 0 }


    productoSeleccionado?.let { producto ->

        AlertDialog(
            onDismissRequest = {
                if (!isUpdatingStock) {
                    productoSeleccionado = null
                }
            },
            title = {
                Text("Actualizar inventario")
            },
            text = {
                Column {
                    Text(producto.title)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nuevoStock,
                        onValueChange = { valor ->
                            if (valor.all { it.isDigit() }) {
                                nuevoStock = valor
                            }
                        },
                        label = {
                            Text("Nueva cantidad de stock")
                        },
                        singleLine = true
                    )

                    Text("Stock actual: ${producto.stock}")
                }
            },
            confirmButton = {
                Button(
                    enabled = nuevoStock.isNotBlank() &&
                            nuevoStock.toIntOrNull() != null &&
                            !isUpdatingStock,
                    onClick = {
                        viewModel.updateProductStock(
                            producto.id,
                            nuevoStock.toInt()
                        )
                    }
                ) {
                    if (isUpdatingStock) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Guardar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isUpdatingStock,
                    onClick = {
                        productoSeleccionado = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                "Control de existencias",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResumenInventario(
                    titulo = "Productos",
                    cantidad = totalProductos.toString(),
                    modifier = Modifier.weight(1f)
                )

                ResumenInventario(
                    titulo = "Stock bajo",
                    cantidad = stockBajo.toString(),
                    modifier = Modifier.weight(1f)
                )

                ResumenInventario(
                    titulo = "Sin stock",
                    cantidad = sinStock.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar producto") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Filtrar por existencia",
                style = MaterialTheme.typography.titleSmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Todos", "Stock bajo", "Sin stock").forEach { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null && products.isEmpty() -> {
                    Column {
                        Text(
                            errorMessage ?: "Error al cargar inventario",
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(onClick = { viewModel.loadProducts() }) {
                            Text("Reintentar")
                        }
                    }
                }

                productosFiltrados.isEmpty() -> {
                    Text("No se encontraron productos.")
                }

                else -> {
                    Text(
                        "Productos encontrados: ${productosFiltrados.size}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            productosFiltrados,
                            key = { it.id }
                        ) { producto ->

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Text(
                                        producto.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        "Marca: ${producto.brand}",
                                        style = MaterialTheme.typography.bodySmall
                                    )

                                    Text("Categoría: ${producto.category}")

                                    Text(
                                        "Precio: S/ %.2f".format(producto.price)
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "Existencias: ${producto.stock}",
                                            style = MaterialTheme.typography.titleSmall
                                        )

                                        Text(
                                            when {
                                                producto.stock <= 0 -> "Sin stock"
                                                producto.stock <= 10 -> "Stock bajo"
                                                else -> "Disponible"
                                            },
                                            color = when {
                                                producto.stock <= 0 ->
                                                    MaterialTheme.colorScheme.error

                                                producto.stock <= 10 ->
                                                    MaterialTheme.colorScheme.tertiary

                                                else ->
                                                    MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            productoSeleccionado = producto
                                            nuevoStock = producto.stock.toString()
                                            viewModel.clearStockMessage()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Actualizar stock")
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

@Composable
private fun ResumenInventario(
    titulo: String,
    cantidad: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Text(
                cantidad,
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                titulo,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
