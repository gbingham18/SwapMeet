package com.grantbingham.swapmeet.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grantbingham.swapmeet.data.FirestoreListingsRepository
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.GeocodingResult
import com.grantbingham.swapmeet.data.ListingsRepository
import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Listing
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LocationFilter(
    val displayName: String,
    val latitude: Double,
    val longitude: Double,
)

@OptIn(FlowPreview::class)
class BrowseViewModel(
    private val repository: ListingsRepository = FirestoreListingsRepository(),
    private val geocodingRepository: GeocodingRepository = GeocodingRepository(),
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val allListings: StateFlow<List<Listing>> = repository.getBrowseListings()
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _locationFilter = MutableStateFlow<LocationFilter?>(null)
    val locationFilter: StateFlow<LocationFilter?> = _locationFilter.asStateFlow()

    private val _selectedRadius = MutableStateFlow<Int?>(null)
    val selectedRadius: StateFlow<Int?> = _selectedRadius.asStateFlow()

    private val _locationQuery = MutableStateFlow("")
    val locationQuery: StateFlow<String> = _locationQuery.asStateFlow()

    private val _locationSuggestions = MutableStateFlow<List<GeocodingResult>>(emptyList())
    val locationSuggestions: StateFlow<List<GeocodingResult>> = _locationSuggestions.asStateFlow()

    val listings: StateFlow<List<Listing>> = combine(
        allListings,
        _searchQuery,
        _selectedCategory,
        _locationFilter,
        _selectedRadius,
    ) { listings, query, category, location, radius ->
        listings.filter { listing ->
            val matchesQuery = query.isBlank() ||
                listing.title.contains(query, ignoreCase = true) ||
                listing.description.contains(query, ignoreCase = true) ||
                listing.lookingFor.any { it.contains(query, ignoreCase = true) }
            val matchesCategory = category == null || listing.category == category
            val matchesLocation = matchesLocationFilter(listing, location, radius)
            matchesQuery && matchesCategory && matchesLocation
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private fun matchesLocationFilter(
        listing: Listing,
        location: LocationFilter?,
        radius: Int?,
    ): Boolean {
        if (location == null) return true
        if (radius == null) return true
        val lat = listing.latitude ?: return false
        val lng = listing.longitude ?: return false
        val distance = GeocodingRepository.distanceMiles(
            location.latitude, location.longitude, lat, lng,
        )
        return distance <= radius
    }

    fun getListingById(id: String): Listing? = repository.getBrowseListingById(id)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: Category?) {
        _selectedCategory.value = category
    }

    fun updateLocationQuery(context: Context, query: String) {
        _locationQuery.value = query
        if (query.length < 2) {
            _locationSuggestions.value = emptyList()
            return
        }
        viewModelScope.launch {
            _locationSuggestions.value = geocodingRepository.searchLocations(context, query)
        }
    }

    fun selectLocationSuggestion(result: GeocodingResult) {
        _locationFilter.value = LocationFilter(
            displayName = result.displayName,
            latitude = result.latitude,
            longitude = result.longitude,
        )
        _locationQuery.value = result.displayName
        _locationSuggestions.value = emptyList()
        if (_selectedRadius.value == null) {
            _selectedRadius.value = 25
        }
    }

    fun selectRadius(radius: Int?) {
        _selectedRadius.value = radius
    }

    fun clearLocationFilter() {
        _locationFilter.value = null
        _selectedRadius.value = null
        _locationQuery.value = ""
        _locationSuggestions.value = emptyList()
    }
}
