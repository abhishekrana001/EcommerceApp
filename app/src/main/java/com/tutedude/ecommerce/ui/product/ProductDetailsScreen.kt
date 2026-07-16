package com.tutedude.ecommerce.ui.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tutedude.ecommerce.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    viewModel: ProductDetailsViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val productState by viewModel.product.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = productState) {
            is Resource.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center
            ) { CircularProgressIndicator() }

            is Resource.Error -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center
            ) { Text(state.message, color = MaterialTheme.colorScheme.error) }

            is Resource.Success -> {
                val product = state.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(product.imageUrls) { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = product.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(220.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(product.title, style = MaterialTheme.typography.headlineSmall)
                        IconButton(onClick = { viewModel.toggleFavorite(product) }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Toggle Favorite",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Text("₹${product.price}", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))

                    Text("Description", style = MaterialTheme.typography.titleMedium)
                    Text(product.description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(16.dp))

                    Divider()
                    Spacer(Modifier.height(12.dp))

                    Text("Seller Information", style = MaterialTheme.typography.titleMedium)
                    Text("Name: ${product.uploaderName}")
                    Text("Contact: ${product.uploaderContact}")
                }
            }

            Resource.Idle -> {}
        }
    }
}
