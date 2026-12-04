package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Listing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ListingsRepository {
    fun getUserListings(): Flow<List<Listing>>
    fun getBrowseListings(): Flow<List<Listing>>
    fun getListingById(id: String): Listing?
    fun getBrowseListingById(id: String): Listing?
    suspend fun addListing(listing: Listing)
    suspend fun updateListing(listing: Listing)
    suspend fun removeListing(id: String)
    suspend fun recordView(id: String)
}

class InMemoryListingsRepository(
    initialListings: List<Listing> = emptyList(),
    initialBrowseListings: List<Listing> = emptyList(),
) : ListingsRepository {

    private val _listings = MutableStateFlow(initialListings)
    private val _browseListings = MutableStateFlow(initialBrowseListings)

    override fun getUserListings(): Flow<List<Listing>> = _listings.asStateFlow()

    override fun getBrowseListings(): Flow<List<Listing>> = _browseListings.asStateFlow()

    override fun getListingById(id: String): Listing? =
        _listings.value.find { it.id == id }

    override fun getBrowseListingById(id: String): Listing? =
        _browseListings.value.find { it.id == id }

    override suspend fun addListing(listing: Listing) {
        _listings.value = _listings.value + listing
    }

    override suspend fun updateListing(listing: Listing) {
        _listings.value = _listings.value.map { if (it.id == listing.id) listing else it }
    }

    override suspend fun removeListing(id: String) {
        _listings.value = _listings.value.filter { it.id != id }
    }

    override suspend fun recordView(id: String) {
        _browseListings.value = _browseListings.value.map {
            if (it.id == id) it.copy(views = it.views + 1) else it
        }
    }
}
