package com.dci.dev.locationsearch.data

import com.dci.dev.locationsearch.data.locationiq.LocationIqApi
import com.dci.dev.locationsearch.data.locationiq.LocationIqRepository
import com.dci.dev.locationsearch.domain.FailureReason
import com.dci.dev.locationsearch.domain.SearchResult
import com.squareup.moshi.Moshi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class LocationIqRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: LocationIqRepository

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
            .build()
            .create(LocationIqApi::class.java)
        repository = LocationIqRepository(api, "secret-key")
    }

    @After
    fun tearDown() = server.shutdown()

    private fun search(): SearchResult = runBlocking { repository.search("par is&x=1") }

    @Test
    fun `maps results sorted by country and skips rows with bad coordinates`() {
        server.enqueue(
            MockResponse().setBody(
                """[
                {"place_id":"1","lat":"48.8","lon":"2.3","display_name":"Paris, France","address":{"town":"Paris","country":"France"}},
                {"place_id":"2","lat":"x","lon":"2.3","display_name":"Broken, Nowhere"},
                {"place_id":"3","lat":"40.4","lon":"-3.7","display_name":"Madrid, Spain","address":{"village":"Madrid","municipality":"Centro","country":null,"county":null}}
                ]"""
            )
        )
        val result = search() as SearchResult.Success
        assertEquals(listOf("1", "3"), result.locations.map { it.placeId })
        assertEquals("Paris, France", result.locations[0].name)
        assertEquals("Madrid, Centro", result.locations[1].name)
    }

    @Test
    fun `encodes the user query instead of passing it through`() {
        server.enqueue(MockResponse().setBody("[]"))
        search()
        val url = server.takeRequest().requestUrl!!
        assertEquals("par is&x=1", url.queryParameter("q"))
        assertEquals(null, url.queryParameter("x"))
    }

    @Test
    fun `empty list and 404 are Empty`() {
        server.enqueue(MockResponse().setBody("[]"))
        server.enqueue(MockResponse().setResponseCode(404).setBody("""{"error":"Unable to geocode"}"""))
        assertEquals(SearchResult.Empty, search())
        assertEquals(SearchResult.Empty, search())
    }

    @Test
    fun `http errors map to failure reasons`() {
        listOf(401 to FailureReason.Unauthorized, 403 to FailureReason.Unauthorized, 429 to FailureReason.RateLimited, 500 to FailureReason.Unknown)
            .forEach { (code, reason) ->
                server.enqueue(MockResponse().setResponseCode(code))
                assertEquals(SearchResult.Failure(reason), search())
            }
    }

    @Test
    fun `connection loss is NetworkUnavailable`() {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        assertEquals(SearchResult.Failure(FailureReason.NetworkUnavailable), search())
    }

    @Test
    fun `malformed json is Unknown`() {
        server.enqueue(MockResponse().setBody("""{"not":"a list"}"""))
        assertEquals(SearchResult.Failure(FailureReason.Unknown), search())
    }

    @Test
    fun `api key is redacted from log lines`() {
        val line = "--> GET https://us1.locationiq.com/v1/search?q=paris&key=secret-key&format=json"
        assertFalse(redactApiKey(line).contains("secret-key"))
        assertTrue(redactApiKey(line).contains("key=***&format=json"))
    }
}
