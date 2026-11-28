package com.dci.dev.locationsearch.data

import com.dci.dev.locationsearch.domain.FailureReason
import com.dci.dev.locationsearch.domain.Location
import com.dci.dev.locationsearch.domain.SearchResult
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

internal suspend fun searchCatching(block: suspend () -> List<Location>): SearchResult =
    try {
        block().let { if (it.isEmpty()) SearchResult.Empty else SearchResult.Success(it) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        when (e.code()) {
            404 -> SearchResult.Empty // LocationIQ answers 404 "Unable to geocode" when nothing matches
            401, 403 -> SearchResult.Failure(FailureReason.Unauthorized)
            429 -> SearchResult.Failure(FailureReason.RateLimited)
            else -> SearchResult.Failure(FailureReason.Unknown)
        }
    } catch (e: IOException) {
        SearchResult.Failure(FailureReason.NetworkUnavailable)
    } catch (e: Exception) {
        SearchResult.Failure(FailureReason.Unknown)
    }
