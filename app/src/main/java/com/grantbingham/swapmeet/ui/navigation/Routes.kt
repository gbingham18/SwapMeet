package com.grantbingham.swapmeet.ui.navigation

import kotlinx.serialization.Serializable

@Serializable data object ProfileRoute
@Serializable data object TermsRoute
@Serializable data object BrowseRoute
@Serializable data object ListingsRoute
@Serializable data object TradeRoute
@Serializable data class ListingDetailRoute(val listingId: String)
@Serializable data object CreateListingRoute
@Serializable data class EditListingRoute(val listingId: String)
@Serializable data class ProposeTradeRoute(val listingId: String)
@Serializable data class TradeDetailRoute(val tradeId: String)
@Serializable data class CounterOfferRoute(val tradeId: String)
@Serializable data class ChatRoute(val tradeId: String)
