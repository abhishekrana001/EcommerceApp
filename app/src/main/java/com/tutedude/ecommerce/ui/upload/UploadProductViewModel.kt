package com.tutedude.ecommerce.ui.upload

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutedude.ecommerce.data.repository.AuthRepository
import com.tutedude.ecommerce.data.repository.ProductRepository
import com.tutedude.ecommerce.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UploadProductViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uploadState = MutableStateFlow<Resource<Unit>>(Resource.Idle)
    val uploadState: StateFlow<Resource<Unit>> = _uploadState

    fun uploadProduct(title: String, description: String, priceText: String, imageUris: List<Uri>) {
        val price = priceText.toDoubleOrNull()
        if (title.isBlank() || description.isBlank() || price == null) {
            _uploadState.value = Resource.Error("Please fill all fields with valid values.")
            return
        }
        if (imageUris.size < 3) {
            _uploadState.value = Resource.Error("Please select at least 3 images.")
            return
        }

        viewModelScope.launch {
            _uploadState.value = Resource.Loading
            val user = authRepository.getCurrentUser()
            _uploadState.value = productRepository.uploadProduct(
                title = title,
                description = description,
                price = price,
                imageUris = imageUris,
                uploaderName = user?.name ?: "Unknown",
                uploaderContact = user?.contact ?: "Not provided"
            )
        }
    }

    fun resetState() {
        _uploadState.value = Resource.Idle
    }
}
