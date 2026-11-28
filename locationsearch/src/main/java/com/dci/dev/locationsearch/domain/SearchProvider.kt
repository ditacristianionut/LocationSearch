package com.dci.dev.locationsearch.domain

/**
 * A geocoding service the host app can select at any time via [com.dci.dev.locationsearch.LocationSearch.setProvider].
 * To add a provider: add a subtype here, then handle it in `DefaultLocationSearch.repositoryFor`.
 */
public sealed interface SearchProvider {

    public class LocationIq(internal val apiKey: String) : SearchProvider {
        init {
            require(apiKey.isNotBlank()) { "LocationIQ API key must not be blank" }
        }

        override fun equals(other: Any?): Boolean = other is LocationIq && other.apiKey == apiKey
        override fun hashCode(): Int = apiKey.hashCode()

        // Never print the key.
        override fun toString(): String = "LocationIq(apiKey=***)"
    }
}
