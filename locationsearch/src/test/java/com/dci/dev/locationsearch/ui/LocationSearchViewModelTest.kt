package com.dci.dev.locationsearch.ui

import com.dci.dev.locationsearch.LocationSearch
import com.dci.dev.locationsearch.domain.FailureReason
import com.dci.dev.locationsearch.domain.Location
import com.dci.dev.locationsearch.domain.SearchProvider
import com.dci.dev.locationsearch.domain.SearchResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationSearchViewModelTest {

    private val paris = Location("1", "Paris, France", null, "France", 48.8, 2.3)

    private class FakeSearch : LocationSearch {
        override val provider: MutableStateFlow<SearchProvider> = MutableStateFlow(SearchProvider.LocationIq("a"))
        val queries = mutableListOf<String>()
        var next: CompletableDeferred<SearchResult> = CompletableDeferred()
        override fun setProvider(provider: SearchProvider) { this.provider.value = provider }
        override suspend fun search(query: String): SearchResult { queries += query; return next.await() }
    }

    private lateinit var fake: FakeSearch
    private lateinit var vm: LocationSearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fake = FakeSearch()
        vm = LocationSearchViewModel(fake)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `queries shorter than 3 characters are not searched`() {
        vm.onQueryChange("pa")
        vm.submit()
        assertEquals(emptyList<String>(), fake.queries)
        assertEquals(SearchStatus.Idle, vm.state.value.status)
    }

    @Test
    fun `submit shows loading then results`() {
        vm.onQueryChange("paris")
        vm.submit()
        assertEquals(SearchStatus.Loading, vm.state.value.status)
        fake.next.complete(SearchResult.Success(listOf(paris)))
        assertEquals(SearchStatus.Success, vm.state.value.status)
        assertEquals(listOf(paris), vm.state.value.results)
    }

    @Test
    fun `same in-flight or last successful query is not searched twice`() {
        vm.onQueryChange("paris")
        vm.submit(); vm.submit()
        fake.next.complete(SearchResult.Success(listOf(paris)))
        vm.submit()
        assertEquals(listOf("paris"), fake.queries)
    }

    @Test
    fun `a failed search can be retried with the same query`() {
        vm.onQueryChange("paris")
        vm.submit()
        fake.next.complete(SearchResult.Failure(FailureReason.RateLimited))
        assertEquals(SearchStatus.Failure(FailureReason.RateLimited), vm.state.value.status)
        fake.next = CompletableDeferred()
        vm.submit()
        assertEquals(listOf("paris", "paris"), fake.queries)
    }

    @Test
    fun `a newer submit supersedes the older request`() {
        vm.onQueryChange("paris")
        vm.submit()
        val first = fake.next
        fake.next = CompletableDeferred()
        vm.onQueryChange("madrid")
        vm.submit()
        first.complete(SearchResult.Success(listOf(paris))) // late answer of the cancelled request
        assertEquals(SearchStatus.Loading, vm.state.value.status)
        fake.next.complete(SearchResult.Empty)
        assertEquals(SearchStatus.Empty, vm.state.value.status)
    }

    @Test
    fun `clearing the query resets to idle`() {
        vm.onQueryChange("paris")
        vm.submit()
        fake.next.complete(SearchResult.Success(listOf(paris)))
        vm.onQueryChange("")
        assertEquals(SearchUiState(), vm.state.value)
    }

    @Test
    fun `switching provider drops stale results but keeps the query`() {
        vm.onQueryChange("paris")
        vm.submit()
        fake.next.complete(SearchResult.Success(listOf(paris)))
        fake.setProvider(SearchProvider.LocationIq("b"))
        assertEquals(SearchStatus.Idle, vm.state.value.status)
        assertEquals(emptyList<Location>(), vm.state.value.results)
        assertEquals("paris", vm.state.value.query)
    }
}
