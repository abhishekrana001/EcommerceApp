package com.tutedude.ecommerce.data.repository

import com.tutedude.ecommerce.data.local.FavoriteDao
import com.tutedude.ecommerce.data.local.FavoriteEntity
import com.tutedude.ecommerce.data.model.Product
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRepository @Inject constructor(
    private val favoriteDao: FavoriteDao
) {

    fun getAllFavorites(): Flow<List<FavoriteEntity>> = favoriteDao.getAllFavorites()

    fun isFavorite(productId: String): Flow<Boolean> = favoriteDao.isFavorite(productId)

    suspend fun addFavorite(product: Product) {
        favoriteDao.addFavorite(
            FavoriteEntity(
                productId = product.id,
                title = product.title,
                description = product.description,
                price = product.price,
                imageUrl = product.imageUrls.firstOrNull() ?: "",
                uploaderName = product.uploaderName,
                uploaderContact = product.uploaderContact
            )
        )
    }

    suspend fun removeFavorite(productId: String) {
        favoriteDao.removeFavoriteById(productId)
    }
}
