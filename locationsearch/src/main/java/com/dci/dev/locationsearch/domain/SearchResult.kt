package com.dci.dev.locationsearch.domain

/** Outcome of one search. */
public sealed interface SearchResult {
    public data class Success(val locations: List<Location>) : SearchResult
    public data object Empty : SearchResult
    public data class Failure(val reason: FailureReason) : SearchResult
}

public enum class FailureReason { NetworkUnavailable, RateLimited, Unauthorized, Unknown }
