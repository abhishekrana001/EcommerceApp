package com.tutedude.ecommerce.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutedude.ecommerce.data.model.Product
import com.tutedude.ecommerce.data.remote.FakeStoreProduct
import com.tutedude.ecommerce.data.repository.ProductRepository
import com.tutedude.ecommerce.data.repository.RecommendedRepository
import com.tutedude.ecommerce.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val recommendedRepository: RecommendedRepository
) : ViewModel() {

    private val _products = MutableStateFlow<Resource<List<Product>>>(Resource.Loading)
    val products: StateFlow<Resource<List<Product>>> = _products

    private val _recommended = MutableStateFlow<Resource<List<FakeStoreProduct>>>(Resource.Loading)
    val recommended: StateFlow<Resource<List<FakeStoreProduct>>> = _recommended

    init {
        loadProducts()
        loadRecommended()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _products.value = Resource.Loading
            _products.value = productRepository.getAllProducts()
        }
    }

    fun loadRecommended() {
        viewModelScope.launch {
            _recommended.value = Resource.Loading
            _recommended.value = recommendedRepository.getRecommendedProducts()
        }
    }
}
