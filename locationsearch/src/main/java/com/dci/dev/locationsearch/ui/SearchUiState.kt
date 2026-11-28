package com.dci.dev.locationsearch.ui

import com.dci.dev.locationsearch.domain.FailureReason
import com.dci.dev.locationsearch.domain.Location

internal const val MIN_QUERY_LENGTH = 3

internal data class SearchUiState(
    val query: String = "",
    val status: SearchStatus = SearchStatus.Idle,
    val results: List<Location> = emptyList(),
) {
    val canSearch: Boolean get() = query.trim().length >= MIN_QUERY_LENGTH
}

internal sealed interface SearchStatus {
    data object Idle : SearchStatus
    data object Loading : SearchStatus
    data object Success : SearchStatus
    data object Empty : SearchStatus
    data class Failure(val reason: FailureReason) : SearchStatus
}
