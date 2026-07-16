package com.tutedude.ecommerce.data.model

/**
 * Represents a product uploaded by a user, stored in Firebase Firestore.
 * No-arg constructor + var properties are required for Firestore's automatic deserialization.
 */
data class Product(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var price: Double = 0.0,
    var imageUrls: List<String> = emptyList(),
    var uploaderId: String = "",
    var uploaderName: String = "",
    var uploaderContact: String = "",
    var timestamp: Long = System.currentTimeMillis()
)
