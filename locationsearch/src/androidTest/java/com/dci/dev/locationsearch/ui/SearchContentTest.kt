package com.dci.dev.locationsearch.ui

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import com.dci.dev.locationsearch.domain.FailureReason
import com.dci.dev.locationsearch.domain.Location
import org.junit.Rule
import org.junit.Test

class SearchContentTest {

    @get:Rule
    val rule = createComposeRule()

    private fun show(state: SearchUiState) = rule.setContent {
        LocationSearchTheme { SearchContent(state, {}, {}, {}, {}) }
    }

    @Test
    fun shortQueryShowsHintAndDisablesSearch() {
        show(SearchUiState(query = "pa"))
        rule.onNodeWithText("Type at least 3 letters").assertExists()
        rule.onNodeWithContentDescription("Search").assertIsNotEnabled()
    }

    @Test
    fun validQueryEnablesSearch() {
        show(SearchUiState(query = "paris"))
        rule.onNodeWithContentDescription("Search").assertIsEnabled()
    }

    @Test
    fun resultsAreListed() {
        show(SearchUiState("paris", SearchStatus.Success, listOf(Location("1", "Paris, France", null, "France", 0.0, 0.0))))
        rule.onNodeWithText("Paris").assertExists()
    }

    @Test
    fun emptyAndErrorStatesShowMessages() {
        show(SearchUiState("paris", SearchStatus.Empty))
        rule.onNodeWithText("No places found. Try a different search.").assertExists()
    }

    @Test
    fun rateLimitedShowsMessage() {
        show(SearchUiState("paris", SearchStatus.Failure(FailureReason.RateLimited)))
        rule.onNodeWithText("Too many searches. Please wait a moment and try again.").assertExists()
    }
}
