package com.dci.dev.locationsearch.data.locationiq

import com.dci.dev.locationsearch.data.searchCatching
import com.dci.dev.locationsearch.domain.SearchRepository
import com.dci.dev.locationsearch.domain.SearchResult

internal class LocationIqRepository(
    private val api: LocationIqApi,
    private val apiKey: String,
) : SearchRepository {

    override suspend fun search(query: String): SearchResult = searchCatching {
        api.search(query, apiKey).mapNotNull { it.toLocation() }.sortedBy { it.country }
    }
}
