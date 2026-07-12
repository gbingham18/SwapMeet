package com.example.swapmeet.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.swapmeet.data.FirestoreListingsRepository
import com.example.swapmeet.data.ListingsRepository
import com.example.swapmeet.model.Listing
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListingsViewModel(
    private val repository: ListingsRepository = FirestoreListingsRepository(),
) : ViewModel() {

    val listings: StateFlow<List<Listing>> = repository.getUserListings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun getListingById(id: String): Listing? = repository.getListingById(id)

    fun addListing(listing: Listing) {
        viewModelScope.launch {
            repository.addListing(listing)
        }
    }

    fun updateListing(listing: Listing) {
        viewModelScope.launch {
            repository.updateListing(listing)
        }
    }

    fun removeListing(id: String) {
        viewModelScope.launch {
            repository.removeListing(id)
        }
    }
}
