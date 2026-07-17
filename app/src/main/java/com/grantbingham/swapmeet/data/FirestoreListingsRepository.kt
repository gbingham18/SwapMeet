package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreListingsRepository : ListingsRepository {

    private val collection = FirebaseFirestore.getInstance().collection("listings")

    @Volatile
    private var cache: List<Listing> = emptyList()

    override fun getUserListings(): Flow<List<Listing>> = callbackFlow {
        val userId = UserSession.currentUserId
        val registration = collection.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val listings = snapshot?.documents?.mapNotNull { it.toListing() } ?: emptyList()
            cache = listings
            trySend(listings.filter { it.ownerId == userId })
        }
        awaitClose { registration.remove() }
    }

    override fun getBrowseListings(): Flow<List<Listing>> = callbackFlow {
        val userId = UserSession.currentUserId
        val registration = collection.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val listings = snapshot?.documents?.mapNotNull { it.toListing() } ?: emptyList()
            cache = listings
            trySend(listings.filter { it.ownerId != userId })
        }
        awaitClose { registration.remove() }
    }

    override fun getListingById(id: String): Listing? = cache.find { it.id == id }

    override fun getBrowseListingById(id: String): Listing? = cache.find { it.id == id }

    override suspend fun addListing(listing: Listing) {
        collection.document(listing.id).set(listing.toFirestoreMap()).await()
    }

    override suspend fun updateListing(listing: Listing) {
        collection.document(listing.id).set(listing.toFirestoreMap()).await()
    }

    override suspend fun removeListing(id: String) {
        collection.document(id).delete().await()
    }
}

@Suppress("UNCHECKED_CAST")
private fun DocumentSnapshot.toListing(): Listing? {
    return try {
        Listing(
            id = id,
            ownerId = getString("ownerId") ?: return null,
            ownerName = getString("ownerName") ?: "",
            title = getString("title") ?: return null,
            description = getString("description") ?: "",
            photoUrls = get("photoUrls") as? List<String> ?: emptyList(),
            condition = getString("condition")?.let { Condition.valueOf(it) } ?: Condition.Good,
            category = getString("category")?.let { Category.valueOf(it) } ?: Category.Other,
            rating = getDouble("rating")?.toFloat() ?: 0f,
            tradeCount = getLong("tradeCount")?.toInt() ?: 0,
            views = getLong("views")?.toInt() ?: 0,
            lookingFor = get("lookingFor") as? List<String> ?: emptyList(),
            location = getString("location") ?: "",
            latitude = getDouble("latitude"),
            longitude = getDouble("longitude"),
            createdAt = getLong("createdAt") ?: 0L,
        )
    } catch (e: Exception) {
        null
    }
}

private fun Listing.toFirestoreMap(): Map<String, Any?> = hashMapOf(
    "ownerId" to ownerId,
    "ownerName" to ownerName,
    "title" to title,
    "description" to description,
    "photoUrls" to photoUrls,
    "condition" to condition.name,
    "category" to category.name,
    "rating" to rating,
    "tradeCount" to tradeCount,
    "views" to views,
    "lookingFor" to lookingFor,
    "location" to location,
    "latitude" to latitude,
    "longitude" to longitude,
    "createdAt" to createdAt,
)
