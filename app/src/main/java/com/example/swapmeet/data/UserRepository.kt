package com.example.swapmeet.data

import com.example.swapmeet.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val usersCollection = FirebaseFirestore.getInstance().collection("users")

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                _authState.value = AuthState.SignedOut
            } else {
                usersCollection.document(firebaseUser.uid).get()
                    .addOnSuccessListener { doc ->
                        val user = User(
                            id = firebaseUser.uid,
                            name = doc.getString("name") ?: "",
                            email = firebaseUser.email ?: "",
                            phone = doc.getString("phone") ?: "",
                            rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                            totalRatings = doc.getLong("totalRatings")?.toInt() ?: 0,
                        )
                        _authState.value = AuthState.SignedIn(user)
                    }
                    .addOnFailureListener {
                        _authState.value = AuthState.SignedOut
                    }
            }
        }
    }

    suspend fun signUp(name: String, email: String, phone: String, password: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Sign up failed")
            val user = User(id = uid, name = name, email = email, phone = phone)
            usersCollection.document(uid).set(
                hashMapOf(
                    "name" to name,
                    "email" to email,
                    "phone" to phone,
                    "rating" to 0f,
                    "totalRatings" to 0,
                )
            ).await()
            _authState.value = AuthState.SignedIn(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Sign in failed")
            val doc = usersCollection.document(uid).get().await()
            val user = User(
                id = uid,
                name = doc.getString("name") ?: "",
                email = email,
                phone = doc.getString("phone") ?: "",
                rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                totalRatings = doc.getLong("totalRatings")?.toInt() ?: 0,
            )
            _authState.value = AuthState.SignedIn(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(name: String, email: String, phone: String) {
        val uid = auth.currentUser?.uid ?: return
        usersCollection.document(uid).update(
            mapOf<String, Any>(
                "name" to name,
                "email" to email,
                "phone" to phone,
            )
        ).await()
        val current = _authState.value
        if (current is AuthState.SignedIn) {
            _authState.value = AuthState.SignedIn(
                current.user.copy(name = name, email = email, phone = phone)
            )
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
