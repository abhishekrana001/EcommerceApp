package com.tutedude.ecommerce.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tutedude.ecommerce.data.model.Product
import com.tutedude.ecommerce.data.remote.FakeStoreProduct
import com.tutedude.ecommerce.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onProductClick: (String, Boolean) -> Unit,
    onUploadClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onLogout: () -> Unit
) {
    val products by viewModel.products.collectAsState()
    val recommended by viewModel.recommended.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EcommerceApp") },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(Icons.Default.Favorite, contentDescription = "Favorites")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onUploadClick) {
                Icon(Icons.Default.Add, contentDescription = "Upload Product")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("All Products", style = MaterialTheme.typography.titleLarge)
            }

            when (val state = products) {
                is Resource.Loading -> item { LoadingRow() }
                is Resource.Error -> item { ErrorRow(state.message) { viewModel.loadProducts() } }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        item { Text("No products yet. Be the first to upload one!") }
                    } else {
                        items(state.data, key = { it.id }) { product ->
                            ProductCard(product) { onProductClick(product.id, false) }
                        }
                    }
                }
                Resource.Idle -> {}
            }

            item { Spacer(Modifier.height(8.dp)) }
            item { Text("Recommended for You", style = MaterialTheme.typography.titleLarge) }

            item {
                when (val state = recommended) {
                    is Resource.Loading -> LoadingRow()
                    is Resource.Error -> ErrorRow(state.message) { viewModel.loadRecommended() }
                    is Resource.Success -> RecommendedRow(state.data) { fakeProduct ->
                        onProductClick(fakeProduct.id.toString(), true)
                    }
                    Resource.Idle -> {}
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)) {
        Row(modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = product.imageUrls.firstOrNull(),
                contentDescription = product.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    product.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Text("₹${product.price}", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun RecommendedRow(items: List<FakeStoreProduct>, onClick: (FakeStoreProduct) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(items, key = { it.id }) { item ->
            Card(modifier = Modifier
                .width(160.dp)
                .clickable { onClick(item) }) {
                Column(modifier = Modifier.padding(8.dp)) {
                    AsyncImage(
                        model = item.image,
                        contentDescription = item.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(item.title, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                    Text("$${item.price}", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun LoadingRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) { CircularProgressIndicator() }
}

@Composable
private fun ErrorRow(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(message, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onRetry) { Text("Retry") }
    }
}

