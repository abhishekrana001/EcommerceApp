package com.tutedude.ecommerce.ui.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutedude.ecommerce.data.model.Product
import com.tutedude.ecommerce.data.remote.FakeStoreApi
import com.tutedude.ecommerce.data.repository.FavoriteRepository
import com.tutedude.ecommerce.data.repository.ProductRepository
import com.tutedude.ecommerce.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val favoriteRepository: FavoriteRepository,
    private val fakeStoreApi: FakeStoreApi
) : ViewModel() {

    private val productId: String = checkNotNull(savedStateHandle["productId"])
    private val isRemote: Boolean = savedStateHandle.get<String>("isRemote")?.toBoolean() ?: false

    private val _product = MutableStateFlow<Resource<Product>>(Resource.Loading)
    val product: StateFlow<Resource<Product>> = _product

    val isFavorite: StateFlow<Boolean> = favoriteRepository.isFavorite(productId)
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), false)

    init {
        loadProduct()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            _product.value = Resource.Loading
            _product.value = if (isRemote) {
                try {
                    val fakeProduct = fakeStoreApi.getProducts().first { it.id.toString() == productId }
                    Resource.Success(
                        Product(
                            id = fakeProduct.id.toString(),
                            title = fakeProduct.title,
                            description = fakeProduct.description,
                            price = fakeProduct.price,
                            imageUrls = listOf(fakeProduct.image),
                            uploaderName = "FakeStore Seller",
                            uploaderContact = "Not available"
                        )
                    )
                } catch (e: Exception) {
                    Resource.Error(e.localizedMessage ?: "Failed to load product.")
                }
            } else {
                productRepository.getProductById(productId)
            }
        }
    }

    fun toggleFavorite(product: Product) {
        viewModelScope.launch {
            if (isFavorite.value) {
                favoriteRepository.removeFavorite(product.id)
            } else {
                favoriteRepository.addFavorite(product)
            }
        }
    }
}
