package com.grantbingham.swapmeet.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grantbingham.swapmeet.data.FirestoreListingsRepository
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.ListingsRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.model.Listing
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListingsViewModel(
    private val repository: ListingsRepository = FirestoreListingsRepository(),
    private val storageRepository: StorageRepository = StorageRepository(),
    private val geocodingRepository: GeocodingRepository = GeocodingRepository(),
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    val listings: StateFlow<List<Listing>> = repository.getUserListings()
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    private val _saveComplete = MutableSharedFlow<Boolean>()
    val saveComplete: SharedFlow<Boolean> = _saveComplete

    fun getListingById(id: String): Listing? = repository.getListingById(id)

    fun addListing(context: Context, listing: Listing) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val path = "listings/${UserSession.currentUserId}"
                val uploadedUrls = storageRepository.uploadImages(
                    context, listing.photoUrls, path,
                )
                val geocoded = if (listing.location.isNotBlank() && listing.latitude == null) {
                    geocodingRepository.geocode(context, listing.location)
                } else {
                    null
                }
                repository.addListing(
                    listing.copy(
                        photoUrls = uploadedUrls,
                        latitude = geocoded?.latitude ?: listing.latitude,
                        longitude = geocoded?.longitude ?: listing.longitude,
                        createdAt = System.currentTimeMillis(),
                    )
                )
                _saveComplete.emit(true)
            } catch (_: Exception) {
                _saveComplete.emit(false)
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateListing(context: Context, listing: Listing, previousPhotoUrls: List<String>) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val path = "listings/${UserSession.currentUserId}"
                val uploadedUrls = storageRepository.uploadImages(
                    context, listing.photoUrls, path,
                )
                val existingListing = repository.getListingById(listing.id)
                val locationChanged = existingListing?.location != listing.location
                val geocoded = if (locationChanged && listing.location.isNotBlank() && listing.latitude == null) {
                    geocodingRepository.geocode(context, listing.location)
                } else {
                    null
                }
                repository.updateListing(
                    listing.copy(
                        photoUrls = uploadedUrls,
                        latitude = geocoded?.latitude ?: listing.latitude ?: existingListing?.latitude,
                        longitude = geocoded?.longitude ?: listing.longitude ?: existingListing?.longitude,
                    )
                )

                val removedUrls = previousPhotoUrls.filter { it !in uploadedUrls }
                removedUrls.forEach { storageRepository.deleteImage(it) }

                _saveComplete.emit(true)
            } catch (_: Exception) {
                _saveComplete.emit(false)
            } finally {
                _isSaving.value = false
            }
        }
    }

    // Best effort: a missed view count is not worth surfacing to the viewer.
    fun recordView(id: String) {
        viewModelScope.launch {
            try {
                repository.recordView(id)
            } catch (_: Exception) {
            }
        }
    }

    fun removeListing(id: String) {
        viewModelScope.launch {
            val listing = repository.getListingById(id)
            repository.removeListing(id)
            listing?.photoUrls?.forEach { url ->
                storageRepository.deleteImage(url)
            }
        }
    }
}
