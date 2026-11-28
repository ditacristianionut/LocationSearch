package com.dci.dev.locationsearch.data.locationiq

import retrofit2.http.GET
import retrofit2.http.Query

internal interface LocationIqApi {

    // Query values are percent-encoded by Retrofit; never pass `encoded = true` for user input.
    @GET("v1/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("key") key: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 50,
        @Query("addressdetails") addressDetails: Int = 1,
    ): List<LocationIqResultDto>

    companion object {
        const val BASE_URL = "https://us1.locationiq.com/"
    }
}
