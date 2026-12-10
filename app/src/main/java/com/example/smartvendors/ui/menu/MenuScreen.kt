
package com.example.smartvendors.ui.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class MenuOption(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
fun MenuScreen(
    onProfileClick: () -> Unit,
    onCatalogClick: () -> Unit,
    onClientsClick: () -> Unit,
    onRecommendationsClick: () -> Unit,
    onAssistantClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    userRole: String = "USER",
    onAdminConsultantsClick: () -> Unit = {},
    onCapacitacionesClick: () -> Unit = {},
    onHistorialEvaluacionesClick: () -> Unit = {},
    onInventarioClick: () -> Unit = {},
    onCambiosDevolucionesClick: () -> Unit = {},
    onMisSolicitudesClick: () -> Unit = {}
) {

    // OPCIONES DEL MENÚ SEGÚN EL ROL

    val options = if (userRole == "ADMIN") {

        listOf(
            MenuOption(
                "Gestión consultoras",
                Icons.Default.AdminPanelSettings,
                Color(0xFF275EF5),
                onAdminConsultantsClick
            ),
            MenuOption(
                "Estadísticas",
                Icons.Default.BarChart,
                Color(0xFF69B5E2),
                onStatisticsClick
            )
        )

    } else {

        listOf(
            MenuOption(
                "Capacitaciones",
                Icons.Default.School,
                Color(0xFF275EF5),
                onCapacitacionesClick
            ),
            MenuOption(
                "Inventario",
                Icons.Default.Inventory2,
                Color(0xFF269B83),
                onInventarioClick
            ),
            MenuOption(
                "Mi rendimiento",
                Icons.Default.BarChart,
                Color(0xFFDA9B42),
                onHistorialEvaluacionesClick
            ),
            MenuOption(
                "Recomendaciones",
                Icons.Default.Recommend,
                Color(0xFF9168C5),
                onRecommendationsClick
            ),
            MenuOption(
                "Asistente IA",
                Icons.Default.SmartToy,
                Color(0xFF80418C),
                onAssistantClick
            ),
            MenuOption(
                "Estadísticas",
                Icons.Default.BarChart,
                Color(0xFF69B5E2),
                onStatisticsClick
            ),
            MenuOption(
                "Cambios y devoluciones",
                Icons.AutoMirrored.Filled.AssignmentReturn,
                Color(0xFF269B83),
                onCambiosDevolucionesClick
            ),
            MenuOption(
                "Mis solicitudes",
                Icons.Default.History,
                Color(0xFF269B83),
                onMisSolicitudesClick
            )
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Button(
                onClick = onLogoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFBD1717)
                ),
                contentPadding = PaddingValues(16.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null
                )

                Text(
                    text = "Cerrar sesión",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "SmartVendors",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (userRole == "ADMIN") {
                    "Panel de administración"
                } else {
                    "Menú principal"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    top = 8.dp,
                    bottom = 24.dp
                )
            )

            Text(
                text = if (userRole == "ADMIN") {
                    "Administración del sistema"
                } else {
                    "Otras funcionalidades"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                items(options) { option ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clickable {
                                option.onClick()
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = option.color
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {

                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.title,
                                tint = Color.White,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            Text(
                                text = option.title,
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
