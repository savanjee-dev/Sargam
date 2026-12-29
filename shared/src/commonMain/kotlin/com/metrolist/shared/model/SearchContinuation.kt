package com.metrolist.shared.model

/** Session context required to safely request the next page of YouTube search results. */
data class SearchContinuation(
    val token: String,
    val authenticated: Boolean,
    val visitorData: String? = null,
)
