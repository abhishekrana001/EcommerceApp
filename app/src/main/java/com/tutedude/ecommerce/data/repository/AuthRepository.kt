package com.tutedude.ecommerce.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.tutedude.ecommerce.data.model.User
import com.tutedude.ecommerce.utils.Resource
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    fun isLoggedIn(): Boolean = firebaseAuth.currentUser != null

    suspend fun register(name: String, email: String, password: String, contact: String): Resource<Unit> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: return Resource.Error("Registration failed. Please try again.")
            val user = User(uid = uid, name = name, email = email, contact = contact)
            firestore.collection("users").document(uid).set(user).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Registration failed.")
        }
    }

    suspend fun login(email: String, password: String): Resource<Unit> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Login failed. Check your credentials.")
        }
    }

    fun logout() {
        firebaseAuth.signOut()
    }

    suspend fun getCurrentUser(): User? {
        val uid = currentUserId ?: return null
        return try {
            firestore.collection("users").document(uid).get().await()
                .toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }
}
