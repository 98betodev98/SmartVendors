package com.example.smartvendors.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartvendors.domain.model.Product
import coil.compose.AsyncImage

import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton

import com.example.smartvendors.domain.model.CartItem
import com.example.smartvendors.ui.cart.CartViewModel

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.disk.DiskCache

import coil.request.ImageRequest
import coil.request.CachePolicy

import java.io.File
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onAnalyzeProduct: (Product) -> Unit,
    cartViewModel: CartViewModel = viewModel(),
    viewModel: CatalogViewModel = viewModel()
) {

    val products by viewModel.products.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    var searchQuery by remember {
        mutableStateOf("")
    }

    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current

    val imageLoader = remember {
        ImageLoader.Builder(context)
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("product_image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .build()
    }

    val cartItems by cartViewModel.cartItems.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text("Catálogo")
                },
                actions = {
                    IconButton(
                        onClick = onCartClick
                    ) {
                        BadgedBox(
                            badge = {
                                Badge {
                                    Text(cartItems.size.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Ver carrito"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            when {

                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = errorMessage ?: "Error desconocido",
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(
                            onClick = {
                                viewModel.clearError()
                                viewModel.loadProducts()
                            },
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { query ->
                                searchQuery = query
                                viewModel.searchProducts(query)
                            },
                            label = {
                                Text("Buscar productos")
                            },
                            placeholder = {
                                Text("Ej. mascara, lipstick...")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 16.dp
                                ),
                            singleLine = true
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {

                            TextButton(
                                onClick = {
                                    categoryExpanded = true
                                }
                            ) {
                                Text("Categoría: $selectedCategory")
                            }

                            DropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = {
                                    categoryExpanded = false
                                }
                            ) {

                                DropdownMenuItem(
                                    text = {
                                        Text("Todas")
                                    },
                                    onClick = {
                                        categoryExpanded = false
                                        viewModel.filterByCategory("Todas")
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text("Beauty")
                                    },
                                    onClick = {
                                        categoryExpanded = false
                                        viewModel.filterByCategory("Beauty")
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text("Fragrances")
                                    },
                                    onClick = {
                                        categoryExpanded = false
                                        viewModel.filterByCategory("Fragrances")
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text("Furniture")
                                    },
                                    onClick = {
                                        categoryExpanded = false
                                        viewModel.filterByCategory("Furniture")
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text("Groceries")
                                    },
                                    onClick = {
                                        categoryExpanded = false
                                        viewModel.filterByCategory("Groceries")
                                    }
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            items(products) { product ->
                                ProductCard(
                                    product = product,
                                    imageLoader = imageLoader,
                                    onAnalyzeProduct = {
                                        onAnalyzeProduct(product)
                                    },
                                    onAddToCart = {
                                        cartViewModel.addProduct(
                                            CartItem(
                                                productId = product.id,
                                                title = product.title,
                                                price = product.price,
                                                thumbnail = product.thumbnail,
                                                quantity = 1
                                            )
                                        )
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Producto agregado correctamente",
                                                actionLabel = "VER CARRITO",
                                                withDismissAction = true,
                                                duration = androidx.compose.material3.SnackbarDuration.Short
                                            )

                                            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                                onCartClick()
                                            }
                                        }
                                    })
                            }

                            item {
                                Button(
                                    onClick = onBack,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Volver")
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
private fun ProductCard(
    product: Product,
    imageLoader: ImageLoader,
    onAnalyzeProduct: () -> Unit,
    onAddToCart: () -> Unit
){
    val context = LocalContext.current

    val localImage = File(
        context.filesDir,
        "product_images/${product.id}.img"
    )

    val imageModel = if (
        localImage.exists() && localImage.length() > 0
    ) {
        localImage
    } else {
        product.thumbnail
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {


            AsyncImage(
                model = imageModel,
                imageLoader = imageLoader,
                contentDescription = product.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )


            Text(
                text = product.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp)
            )

            Text(
                text = product.category,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = "⭐ ${product.rating}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )

            Text(
                text = "Precio: S/ %.2f".format(product.price),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "Descuento: %.1f%%".format(product.discountPercentage),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = "Stock: ${product.stock}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Button(
                onClick = onAddToCart,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar al carrito")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onAnalyzeProduct,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("✨ Analizar producto con IA")
            }
        }
    }
}