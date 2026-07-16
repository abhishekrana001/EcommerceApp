package com.tutedude.ecommerce.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tutedude.ecommerce.data.repository.AuthRepository
import com.tutedude.ecommerce.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<Resource<Unit>>(Resource.Idle)
    val authState: StateFlow<Resource<Unit>> = _authState

    val isLoggedIn: Boolean
        get() = authRepository.isLoggedIn()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = Resource.Error("Email and password cannot be empty.")
            return
        }
        viewModelScope.launch {
            _authState.value = Resource.Loading
            _authState.value = authRepository.login(email, password)
        }
    }

    fun register(name: String, email: String, password: String, contact: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = Resource.Error("Please fill all required fields.")
            return
        }
        if (password.length < 6) {
            _authState.value = Resource.Error("Password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            _authState.value = Resource.Loading
            _authState.value = authRepository.register(name, email, password, contact)
        }
    }

    fun resetState() {
        _authState.value = Resource.Idle
    }

    fun logout() = authRepository.logout()
}
