package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class FirestoreListingsRepository : ListingsRepository {

    private val collection = FirebaseFirestore.getInstance().collection("listings")

    @Volatile
    private var cache: List<Listing> = emptyList()

    private fun allListings(): Flow<List<Listing>> = callbackFlow {
        val registration = collection.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val listings = snapshot?.documents?.mapNotNull { it.toListing() } ?: emptyList()
            cache = listings
            trySend(listings)
        }
        awaitClose { registration.remove() }
    }

    // Restart the snapshot listener on every auth change: Firestore permanently
    // cancels a listener that hits PERMISSION_DENIED (rules require sign-in, so
    // signing out kills it), and the ownership filter must track the current user.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun listingsFor(predicate: (Listing, String) -> Boolean): Flow<List<Listing>> =
        UserSession.authState.flatMapLatest { authState ->
            when (authState) {
                is AuthState.SignedIn -> allListings().map { listings ->
                    listings.filter { predicate(it, authState.user.id) }
                }
                AuthState.SignedOut -> flowOf(emptyList())
                AuthState.Loading -> emptyFlow()
            }
        }

    override fun getUserListings(): Flow<List<Listing>> =
        listingsFor { listing, userId -> listing.ownerId == userId }

    override fun getBrowseListings(): Flow<List<Listing>> =
        listingsFor { listing, userId -> listing.ownerId != userId }

    override fun getListingById(id: String): Listing? = cache.find { it.id == id }

    override fun getBrowseListingById(id: String): Listing? = cache.find { it.id == id }

    override suspend fun addListing(listing: Listing) {
        collection.document(listing.id).set(listing.toFirestoreMap()).await()
    }

    // The view counter is bumped by other users while the owner has the edit
    // form open, so an edit must not write back its stale copy of it.
    override suspend fun updateListing(listing: Listing) {
        collection.document(listing.id).update(listing.toFirestoreMap() - "views").await()
    }

    override suspend fun removeListing(id: String) {
        collection.document(id).delete().await()
    }

    // firestore.rules lets a non-owner change only this field, by exactly +1.
    override suspend fun recordView(id: String) {
        collection.document(id).update("views", FieldValue.increment(1)).await()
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
    "rating" to rating,
    "tradeCount" to tradeCount,
    "views" to views,
    "lookingFor" to lookingFor,
    "location" to location,
    "latitude" to latitude,
    "longitude" to longitude,
    "createdAt" to createdAt,
)
