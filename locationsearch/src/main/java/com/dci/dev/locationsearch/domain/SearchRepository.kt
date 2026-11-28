package com.dci.dev.locationsearch.domain

internal interface SearchRepository {
    suspend fun search(query: String): SearchResult
}
