package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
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
}

class InMemoryListingsRepository : ListingsRepository {

    private val _listings = MutableStateFlow(sampleListings)
    private val _browseListings = MutableStateFlow(sampleBrowseListings)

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
}

private val sampleBrowseListings = listOf(
    Listing(
        id = "b1",
        ownerId = "user2",
        ownerName = "Alex Rivera",
        title = "LS3 6.2L V8 Crate Engine",
        description = "Pulled from a 2010 Camaro SS. 45k miles, runs strong. Includes wiring harness and ECU.",
        photoUrls = emptyList(),
        condition = Condition.Good,
        category = Category.Engine,
        rating = 4.7f,
        tradeCount = 2,
        views = 63,
        lookingFor = listOf("LT1 engine", "Built 350"),
        location = "Denver, CO",
    ),
    Listing(
        id = "b2",
        ownerId = "user3",
        ownerName = "Jordan Lee",
        title = "Recaro Sportster CS Seats (Pair)",
        description = "Black leather/alcantara. Came out of an E46 M3. Includes sliders and brackets.",
        photoUrls = emptyList(),
        condition = Condition.LikeNew,
        category = Category.Interior,
        rating = 4.9f,
        tradeCount = 0,
        views = 112,
        lookingFor = listOf("Bride seats", "Sparco harnesses"),
        location = "Portland, OR",
    ),
    Listing(
        id = "b3",
        ownerId = "user4",
        ownerName = "Sam Chen",
        title = "T56 Magnum 6-Speed Transmission",
        description = "Tremec T56 Magnum, freshly rebuilt. Good for 700hp.",
        photoUrls = emptyList(),
        condition = Condition.Good,
        category = Category.Transmission,
        rating = 4.3f,
        tradeCount = 4,
        views = 201,
        lookingFor = listOf("TH400", "4L80E"),
        location = "Seattle, WA",
    ),
    Listing(
        id = "b4",
        ownerId = "user2",
        ownerName = "Alex Rivera",
        title = "Brembo GT Big Brake Kit",
        description = "6-piston front calipers, 380mm rotors. Fits S197/S550 Mustang.",
        photoUrls = emptyList(),
        condition = Condition.LikeNew,
        category = Category.Brakes,
        rating = 5.0f,
        tradeCount = 1,
        views = 78,
        lookingFor = listOf("Wilwood brakes", "StopTech kit"),
        location = "Denver, CO",
    ),
)

private val sampleListings = listOf(
    Listing(
        id = "1",
        ownerId = "user1",
        ownerName = "Grant Bingham",
        title = "BC Racing Coilovers (S550 Mustang)",
        description = "BR Series, 30-way adjustable dampening. 8k miles on them. Includes camber plates.",
        photoUrls = emptyList(),
        condition = Condition.Good,
        category = Category.Suspension,
        rating = 4.5f,
        tradeCount = 3,
        views = 42,
        lookingFor = listOf("KW coilovers", "Air suspension kit"),
        location = "Austin, TX",
    ),
    Listing(
        id = "2",
        ownerId = "user1",
        ownerName = "Grant Bingham",
        title = "Borla S-Type Cat-Back Exhaust",
        description = "Fits 2015-2023 Mustang GT. Stainless steel, black tips. Deep tone without drone.",
        photoUrls = emptyList(),
        condition = Condition.LikeNew,
        category = Category.Exhaust,
        rating = 4.8f,
        tradeCount = 1,
        views = 87,
        lookingFor = listOf("Corsa exhaust", "Long tube headers"),
        location = "Austin, TX",
    ),
    Listing(
        id = "3",
        ownerId = "user1",
        ownerName = "Grant Bingham",
        title = "Forgestar F14 Wheels 19x10",
        description = "Set of 4, matte black. 5x114.3 bolt pattern. Includes TPMS sensors. No curb rash.",
        photoUrls = emptyList(),
        condition = Condition.Good,
        category = Category.Wheels,
        rating = 4.2f,
        tradeCount = 5,
        views = 134,
        lookingFor = listOf("Weld wheels", "CCW classics"),
        location = "Austin, TX",
    ),
)
