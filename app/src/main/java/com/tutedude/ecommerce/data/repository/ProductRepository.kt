package com.tutedude.ecommerce.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.tutedude.ecommerce.data.model.Product
import com.tutedude.ecommerce.utils.Resource
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val firebaseAuth: FirebaseAuth
) {

    private val productsCollection = firestore.collection("products")

    /** Fetch all products, newest first, for the Home screen. */
    suspend fun getAllProducts(): Resource<List<Product>> {
        return try {
            val snapshot = productsCollection
                .orderBy("timestamp")
                .get()
                .await()
            val products = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.apply { id = doc.id }
            }.sortedByDescending { it.timestamp }
            Resource.Success(products)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load products.")
        }
    }

    suspend fun getProductById(productId: String): Resource<Product> {
        return try {
            val doc = productsCollection.document(productId).get().await()
            val product = doc.toObject(Product::class.java)?.apply { id = doc.id }
                ?: return Resource.Error("Product not found.")
            Resource.Success(product)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load product.")
        }
    }

    /** Uploads a list of local image URIs to Firebase Storage and returns their download URLs. */
    private suspend fun uploadImages(imageUris: List<Uri>): List<String> {
        val urls = mutableListOf<String>()
        for (uri in imageUris) {
            val ref = storage.reference.child("product_images/${UUID.randomUUID()}.jpg")
            ref.putFile(uri).await()
            urls.add(ref.downloadUrl.await().toString())
        }
        return urls
    }

    suspend fun uploadProduct(
        title: String,
        description: String,
        price: Double,
        imageUris: List<Uri>,
        uploaderName: String,
        uploaderContact: String
    ): Resource<Unit> {
        return try {
            val uid = firebaseAuth.currentUser?.uid
                ?: return Resource.Error("You must be logged in to upload a product.")

            if (imageUris.size < 3) {
                return Resource.Error("Please add at least 3 product images.")
            }

            val imageUrls = uploadImages(imageUris)
            val docRef = productsCollection.document()
            val product = Product(
                id = docRef.id,
                title = title,
                description = description,
                price = price,
                imageUrls = imageUrls,
                uploaderId = uid,
                uploaderName = uploaderName,
                uploaderContact = uploaderContact,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(product).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to upload product.")
        }
    }
}
