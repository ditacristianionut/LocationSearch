package com.dci.dev.locationsearch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import com.dci.dev.locationsearch.LocationSearch
import com.dci.dev.locationsearch.domain.SearchResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class LocationSearchViewModel(private val locationSearch: LocationSearch) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null
    private var lastQuery: String? = null
    private var inFlightQuery: String? = null

    init {
        // Results of the previous provider are stale once the host switches provider.
        viewModelScope.launch {
            locationSearch.provider.drop(1).collect {
                searchJob?.cancel()
                lastQuery = null
                inFlightQuery = null
                _state.update { it.copy(status = SearchStatus.Idle, results = emptyList()) }
            }
        }
    }

    fun onQueryChange(query: String) {
        if (query.isBlank()) {
            searchJob?.cancel()
            lastQuery = null
            inFlightQuery = null
            _state.value = SearchUiState()
        } else {
            _state.update { it.copy(query = query) }
        }
    }

    fun submit() {
        val query = _state.value.query.trim()
        if (query.length < MIN_QUERY_LENGTH || query == lastQuery || query == inFlightQuery) return

        searchJob?.cancel() // a newer submit supersedes the older request
        lastQuery = null // a failure must stay retryable
        inFlightQuery = query
        _state.update { it.copy(status = SearchStatus.Loading) }

        searchJob = viewModelScope.launch {
            val result = locationSearch.search(query)
            inFlightQuery = null
            when (result) {
                is SearchResult.Success -> {
                    lastQuery = query
                    _state.update { it.copy(status = SearchStatus.Success, results = result.locations) }
                }
                SearchResult.Empty -> {
                    lastQuery = query
                    _state.update { it.copy(status = SearchStatus.Empty, results = emptyList()) }
                }
                is SearchResult.Failure ->
                    _state.update { it.copy(status = SearchStatus.Failure(result.reason), results = emptyList()) }
            }
        }
    }

    companion object {
        fun factory(locationSearch: LocationSearch) = viewModelFactory {
            initializer { LocationSearchViewModel(locationSearch) }
        }
    }
}
