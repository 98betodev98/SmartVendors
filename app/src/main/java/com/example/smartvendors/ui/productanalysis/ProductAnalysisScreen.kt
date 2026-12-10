
package com.example.smartvendors.ui.productanalysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartvendors.domain.model.Product

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ProductAnalysisScreen(
    product: Product,
    onBack: () -> Unit,
    viewModel: ProductAnalysisViewModel = remember { ProductAnalysisViewModel() }
) {
    val analysis by viewModel.analysis.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Análisis inteligente") },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(product.title, style = MaterialTheme.typography.titleLarge)
            Text("Categoría: ${product.category}")
            Text("Marca: ${product.brand}")
            Text("Precio: S/ ${product.price}")
            Text("Descuento: ${product.discountPercentage}%")
            Text("Valoración: ${product.rating}/5")
            Text("Stock disponible: ${product.stock}")

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    viewModel.analyzeProduct(
                        title = product.title,
                        category = product.category,
                        description = product.description,
                        price = product.price,
                        discount = product.discountPercentage,
                        rating = product.rating,
                        stock = product.stock
                    )
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Text(
                    if (isLoading) " Analizando..." else " Analizar producto con IA",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            if (analysis.isNotBlank()) {
                Text("Resultado del análisis", style = MaterialTheme.typography.titleMedium)
                Text(analysis, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
