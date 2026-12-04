package com.grantbingham.swapmeet.ui.previews

import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.Message
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.model.User

// Sample data backing the @Preview composables that live alongside each screen
// in ui/screens. Nothing here is referenced by production code paths.

// Host-machine paths, resolvable only while rendering IDE previews (LayoutLib
// runs on the development machine); on a device Coil fails and shows nothing.
private const val PREVIEW_IMAGE_DIR =
    "/Users/grantbingham/AndroidStudioProjects/SwapMeet/testdata/images"

val previewUser = User(
    id = "user1",
    name = "Grant Bingham",
    email = "gbingham18@gmail.com",
    phone = "(512) 555-0147",
    rating = 4.5f,
    totalRatings = 12,
)

val previewCoiloverListing = Listing(
    id = "b2",
    ownerId = "user3",
    ownerName = "Michael Busch",
    title = "Chevy Silverado",
    description = "2022 Silverado, 40,000 miles",
    photoUrls = listOf(
        "$PREVIEW_IMAGE_DIR/ChevySilverado.jpeg",
        "$PREVIEW_IMAGE_DIR/ChevySilverado_2.png",
    ),
    condition = Condition.LikeNew,
    rating = 4.9f,
    tradeCount = 0,
    views = 112,
    lookingFor = listOf("Bride seats", "Sparco harnesses"),
    location = "Spokane Valley, WA",
)

val previewEngineListing = Listing(
    id = "b1",
    ownerId = "user2",
    title = "LS3 6.2L V8 Crate Engine",
    description = "Pulled from a 2010 Camaro SS. 45k miles, runs strong.",
    photoUrls = emptyList(),
    condition = Condition.Good,
    rating = 4.7f,
    tradeCount = 2,
    views = 63,
    lookingFor = listOf("LT1 engine", "Built 350"),
    location = "Denver, CO",
)

val previewUserListings = listOf(
    previewCoiloverListing,
    Listing(
        id = "2",
        ownerId = "user1",
        ownerName = "Grant Bingham",
        title = "Borla S-Type Cat-Back Exhaust",
        description = "Fits 2015-2023 Mustang GT. Stainless steel, black tips. Deep tone without drone.",
        photoUrls = emptyList(),
        condition = Condition.LikeNew,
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
        rating = 4.2f,
        tradeCount = 5,
        views = 134,
        lookingFor = listOf("Weld wheels", "CCW classics"),
        location = "Austin, TX",
    ),
)

val previewBrowseListings = listOf(
    Listing(
        id = "b1",
        ownerId = "user2",
        ownerName = "Grant Bingham",
        title = "Nissan Altima",
        description = "2012 Altima Coupe, 130,000 miles.",
        photoUrls = listOf("$PREVIEW_IMAGE_DIR/NissanAltima.jpeg"),
        condition = Condition.Good,
        rating = 4.7f,
        tradeCount = 2,
        views = 63,
        lookingFor = listOf("LT1 engine", "Built 350"),
        location = "7303 E 6th Ave. Spokane Valley, WA",
    ),
    Listing(
        id = "b2",
        ownerId = "user3",
        ownerName = "Michael Busch",
        title = "Chevy Silverado",
        description = "2022 Silverado, 40,000 miles",
        photoUrls = listOf(
            "$PREVIEW_IMAGE_DIR/ChevySilverado.jpeg",
            "$PREVIEW_IMAGE_DIR/ChevySilverado_2.png",
        ),
        condition = Condition.LikeNew,
        rating = 4.9f,
        tradeCount = 0,
        views = 112,
        lookingFor = listOf("Bride seats", "Sparco harnesses"),
        location = "Spokane Valley, WA",
    ),
)

val previewTrades = listOf(
    Trade(
        id = "t1",
        proposerId = "user2",
        proposerName = "Alex Rivera",
        recipientId = "user1",
        recipientName = "Grant Bingham",
        offeredItems = listOf(
            TradeItem(listingId = "b1", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "1",
        targetListingTitle = "BC Racing Coilovers (S550 Mustang)",
        message = "I'll trade my LS3 for your coilovers plus cash on your end?",
        status = TradeStatus.Pending,
    ),
    Trade(
        id = "t2",
        proposerId = "user4",
        proposerName = "Sam Chen",
        recipientId = "user1",
        recipientName = "Grant Bingham",
        offeredItems = listOf(
            TradeItem(listingId = "b3", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "2",
        targetListingTitle = "Borla S-Type Cat-Back Exhaust",
        message = "T56 Magnum for your Borla exhaust? Straight trade.",
        status = TradeStatus.Pending,
    ),
    Trade(
        id = "t3",
        proposerId = "user1",
        proposerName = "Grant Bingham",
        recipientId = "user3",
        recipientName = "Jordan Lee",
        offeredItems = listOf(
            TradeItem(listingId = "3", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "b2",
        targetListingTitle = "Recaro Sportster CS Seats (Pair)",
        message = "Interested in your Recaros. My Forgestars are in great shape, no curb rash.",
        status = TradeStatus.Pending,
    ),
    Trade(
        id = "t4",
        proposerId = "user2",
        proposerName = "Alex Rivera",
        recipientId = "user1",
        recipientName = "Grant Bingham",
        offeredItems = listOf(
            TradeItem(listingId = "b4", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "3",
        targetListingTitle = "Forgestar F14 Wheels 19x10",
        message = "Trade my Brembo kit for your wheels?",
        status = TradeStatus.Declined,
    ),
)

val previewPendingTrade = previewTrades.first()

val previewResolvedListings = mapOf("b1" to previewEngineListing)

val previewChatMessages = listOf(
    Message(
        id = "1",
        tradeId = "t1",
        senderId = "other",
        senderName = "Alex Rivera",
        text = "Hey, when can you meet for the trade?",
        timestamp = 0L,
    ),
    Message(
        id = "2",
        tradeId = "t1",
        senderId = "me",
        senderName = "Grant",
        text = "I'm free this Saturday afternoon",
        timestamp = 0L,
    ),
    Message(
        id = "3",
        tradeId = "t1",
        senderId = "other",
        senderName = "Alex Rivera",
        text = "Perfect, how about 2pm at the AutoZone on Lamar?",
        timestamp = 0L,
    ),
    Message(
        id = "4",
        tradeId = "t1",
        senderId = "me",
        senderName = "Grant",
        text = "Works for me. I'll bring the coilovers in the original box. See you then!",
        timestamp = 0L,
    ),
)
