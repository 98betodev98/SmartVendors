
package com.example.smartvendors.ui.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceScreen(
    onBack: () -> Unit,
    performanceViewModel: PerformanceViewModel = viewModel()
) {

    val totalPedidos by performanceViewModel.totalPedidos.collectAsState()
    val ventasTotales by performanceViewModel.ventasTotales.collectAsState()
    val pedidosPendientes by performanceViewModel.pedidosPendientes.collectAsState()
    val unidadesVendidas by performanceViewModel.unidadesVendidas.collectAsState()
    val isLoading by performanceViewModel.isLoading.collectAsState()
    val error by performanceViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        performanceViewModel.loadPerformance()
    }

    val pedidosNoPendientes =
        (totalPedidos - pedidosPendientes).coerceAtLeast(0)

    val promedioPedido =
        if (totalPedidos > 0) ventasTotales / totalPedidos else 0.0

    val porcentajePendiente =
        if (totalPedidos > 0) {
            pedidosPendientes * 100.0 / totalPedidos
        } else {
            0.0
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mi rendimiento")
                },
                navigationIcon = {
                    Button(onClick = onBack) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            Text(
                text = "Dashboard de rendimiento",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Indicadores de actividad comercial y pedidos.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {

                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = error ?: "Error al cargar rendimiento",
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                performanceViewModel.refresh()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        // FILA 1: INDICADORES PRINCIPALES

                        item {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PerformanceCard(
                                    titulo = "Ventas acumuladas",
                                    valor = formatCurrency(ventasTotales),
                                    modifier = Modifier.weight(1f)
                                )

                                PerformanceCard(
                                    titulo = "Pedidos registrados",
                                    valor = totalPedidos.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // FILA 2

                        item {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PerformanceCard(
                                    titulo = "Pedidos pendientes",
                                    valor = pedidosPendientes.toString(),
                                    modifier = Modifier.weight(1f)
                                )

                                PerformanceCard(
                                    titulo = "Unidades vendidas",
                                    valor = unidadesVendidas.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // FILA 3: INDICADORES CALCULADOS

                        item {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PerformanceCard(
                                    titulo = "Promedio por pedido",
                                    valor = formatCurrency(promedioPedido),
                                    modifier = Modifier.weight(1f)
                                )

                                PerformanceCard(
                                    titulo = "% Pendientes",
                                    valor = String.format(
                                        Locale("es", "PE"),
                                        "%.1f%%",
                                        porcentajePendiente
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // GRÁFICO CIRCULAR

                        item {
                            OrderStatusChart(
                                pending = pedidosPendientes,
                                other = pedidosNoPendientes,
                                total = totalPedidos
                            )
                        }

                        // RESUMEN

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "Resumen de actividad",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text("Total de pedidos: $totalPedidos")

                                    Text("Pedidos pendientes: $pedidosPendientes")

                                    Text("Pedidos no pendientes: $pedidosNoPendientes")

                                    Text(
                                        "Promedio de venta: ${formatCurrency(promedioPedido)}"
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            performanceViewModel.refresh()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Actualizar rendimiento")
                    }
                }
            }
        }
    }
}

@Composable
private fun PerformanceCard(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun OrderStatusChart(
    pending: Int,
    other: Int,
    total: Int
) {
    val pendingColor = MaterialTheme.colorScheme.primary
    val otherColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Distribución de pedidos",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier.size(190.dp),
                contentAlignment = Alignment.Center
            ) {

                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val stroke = 24.dp.toPx()
                    val diameter = size.minDimension - stroke

                    val topLeft = Offset(
                        (size.width - diameter) / 2,
                        (size.height - diameter) / 2
                    )

                    val arcSize = Size(diameter, diameter)

                    // Fondo del gráfico
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = stroke,
                            cap = StrokeCap.Butt
                        )
                    )

                    if (total > 0) {

                        val pendingSweep =
                            360f * pending.toFloat() / total.toFloat()

                        val otherSweep = 360f - pendingSweep

                        if (pendingSweep > 0f) {
                            drawArc(
                                color = pendingColor,
                                startAngle = -90f,
                                sweepAngle = pendingSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = stroke,
                                    cap = StrokeCap.Butt
                                )
                            )
                        }

                        if (otherSweep > 0f) {
                            drawArc(
                                color = otherColor,
                                startAngle = -90f + pendingSweep,
                                sweepAngle = otherSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = stroke,
                                    cap = StrokeCap.Butt
                                )
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = total.toString(),
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = "Pedidos",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ChartLegend(
                    color = pendingColor,
                    title = "Pendientes",
                    value = pending
                )

                ChartLegend(
                    color = otherColor,
                    title = "No pendientes",
                    value = other
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Información calculada a partir de tus pedidos registrados.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ChartLegend(
    color: androidx.compose.ui.graphics.Color,
    title: String,
    value: Int
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

private fun formatCurrency(amount: Double): String {
    return "S/ " + String.format(
        Locale("es", "PE"),
        "%.2f",
        amount
    )
}
