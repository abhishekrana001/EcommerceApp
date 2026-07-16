package com.tutedude.ecommerce.utils

/**
 * A generic wrapper to represent the state of any async operation
 * (network / Firebase / Room) in a way the UI layer can react to.
 */
sealed class Resource<out T> {
    object Idle : Resource<Nothing>()
    object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}
