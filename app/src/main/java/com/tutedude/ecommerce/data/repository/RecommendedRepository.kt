package com.tutedude.ecommerce.data.repository

import com.tutedude.ecommerce.data.remote.FakeStoreApi
import com.tutedude.ecommerce.data.remote.FakeStoreProduct
import com.tutedude.ecommerce.utils.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecommendedRepository @Inject constructor(
    private val fakeStoreApi: FakeStoreApi
) {
    suspend fun getRecommendedProducts(): Resource<List<FakeStoreProduct>> {
        return try {
            Resource.Success(fakeStoreApi.getProducts())
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load recommended products.")
        }
    }
}
