package com.dci.dev.locationsearch

import com.dci.dev.locationsearch.data.DefaultLocationSearch
import com.dci.dev.locationsearch.data.buildHttpClient
import com.dci.dev.locationsearch.domain.SearchProvider
import com.dci.dev.locationsearch.domain.SearchResult
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.StateFlow

/**
 * Entry point of the library. Create one instance, share it, and switch [SearchProvider] at any moment.
 * Nothing is cached or stored: queries go only to the selected provider.
 */
public interface LocationSearch {

    /** The provider used for the next search. */
    public val provider: StateFlow<SearchProvider>

    /** Switches provider at runtime. Searches already in flight finish on the previous provider. */
    public fun setProvider(provider: SearchProvider)

    public suspend fun search(query: String): SearchResult

    public companion object {
        /** @param enableLogging pass `BuildConfig.DEBUG`; API keys are always redacted from logs. */
        public fun create(provider: SearchProvider, enableLogging: Boolean = false): LocationSearch =
            DefaultLocationSearch(provider, buildHttpClient(enableLogging), Moshi.Builder().build())
    }
}
