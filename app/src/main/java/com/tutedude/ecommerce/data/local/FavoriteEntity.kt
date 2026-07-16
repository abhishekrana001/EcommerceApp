package com.tutedude.ecommerce.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local Room representation of a favorited product.
 * Kept as a lightweight snapshot so favorites still render even if the
 * remote product is later deleted or offline.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val title: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val uploaderName: String,
    val uploaderContact: String,
    val addedAt: Long = System.currentTimeMillis()
)
