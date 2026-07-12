package com.example.swapmeet.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.swapmeet.data.FirestoreListingsRepository
import com.example.swapmeet.data.ListingsRepository
import com.example.swapmeet.model.Category
import com.example.swapmeet.model.Listing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class BrowseViewModel(
    private val repository: ListingsRepository = FirestoreListingsRepository(),
) : ViewModel() {

    private val allListings: StateFlow<List<Listing>> = repository.getBrowseListings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _selectedLocation = MutableStateFlow<String?>(null)
    val selectedLocation: StateFlow<String?> = _selectedLocation.asStateFlow()

    val availableLocations: StateFlow<List<String>> = allListings
        .combine(MutableStateFlow(Unit)) { listings, _ ->
            listings.map { it.location }.distinct().sorted()
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val listings: StateFlow<List<Listing>> = combine(
        allListings,
        _searchQuery,
        _selectedCategory,
        _selectedLocation,
    ) { listings, query, category, location ->
        listings.filter { listing ->
            val matchesQuery = query.isBlank() ||
                listing.title.contains(query, ignoreCase = true) ||
                listing.description.contains(query, ignoreCase = true) ||
                listing.lookingFor.any { it.contains(query, ignoreCase = true) }
            val matchesCategory = category == null || listing.category == category
            val matchesLocation = location == null || listing.location == location
            matchesQuery && matchesCategory && matchesLocation
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun getListingById(id: String): Listing? = repository.getBrowseListingById(id)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: Category?) {
        _selectedCategory.value = category
    }

    fun selectLocation(location: String?) {
        _selectedLocation.value = location
    }
}
