package com.dci.dev.locationsearch.data

import com.dci.dev.locationsearch.LocationSearch
import com.dci.dev.locationsearch.data.locationiq.LocationIqApi
import com.dci.dev.locationsearch.data.locationiq.LocationIqRepository
import com.dci.dev.locationsearch.domain.SearchProvider
import com.dci.dev.locationsearch.domain.SearchRepository
import com.dci.dev.locationsearch.domain.SearchResult
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

internal class DefaultLocationSearch(
    initial: SearchProvider,
    private val client: OkHttpClient,
    private val moshi: Moshi,
) : LocationSearch {

    private val _provider = MutableStateFlow(initial)
    override val provider: StateFlow<SearchProvider> = _provider.asStateFlow()

    private val locationIqApi: LocationIqApi by lazy { retrofit(LocationIqApi.BASE_URL).create(LocationIqApi::class.java) }

    override fun setProvider(provider: SearchProvider) {
        _provider.value = provider
    }

    override suspend fun search(query: String): SearchResult = repositoryFor(_provider.value).search(query)

    // Exhaustive over the sealed SearchProvider: adding a provider fails to compile until handled here.
    private fun repositoryFor(provider: SearchProvider): SearchRepository = when (provider) {
        is SearchProvider.LocationIq -> LocationIqRepository(locationIqApi, provider.apiKey)
    }

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
}
