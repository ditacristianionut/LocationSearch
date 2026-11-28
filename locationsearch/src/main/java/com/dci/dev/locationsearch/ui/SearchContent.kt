package com.dci.dev.locationsearch.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dci.dev.locationsearch.R
import com.dci.dev.locationsearch.domain.FailureReason
import com.dci.dev.locationsearch.domain.Location

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SearchContent(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onLocationSelected: (Location) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column(
                Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                SearchField(
                    query = state.query,
                    canSearch = state.canSearch,
                    isLoading = state.status == SearchStatus.Loading,
                    onQueryChange = onQueryChange,
                    onSubmit = onSubmit,
                    onBack = onBack,
                )
                if (state.query.isNotBlank() && !state.canSearch) {
                    Text(
                        text = stringResource(R.string.lib_min_query_hint, MIN_QUERY_LENGTH),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp),
                    )
                }
            }
        },
    ) { padding ->
        Crossfade(
            targetState = state.status,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            modifier = Modifier.fillMaxSize().padding(padding),
            label = "search-status",
        ) { status ->
            when (status) {
                SearchStatus.Idle -> Illustration(R.drawable.lib_map_isometric, message = null)
                SearchStatus.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator(Modifier.size(64.dp))
                }
                SearchStatus.Success -> ResultsList(state.results, onLocationSelected)
                SearchStatus.Empty -> Illustration(R.drawable.lib_page_not_found, stringResource(R.string.lib_no_results))
                is SearchStatus.Failure ->
                    Illustration(R.drawable.lib_page_not_found, stringResource(status.reason.messageRes()), isError = true)
            }
        }
    }
}

private fun FailureReason.messageRes(): Int = when (this) {
    FailureReason.NetworkUnavailable -> R.string.lib_error_network
    FailureReason.RateLimited -> R.string.lib_error_rate_limited
    FailureReason.Unauthorized -> R.string.lib_error_unauthorized
    FailureReason.Unknown -> R.string.lib_error_unknown
}

@Composable
private fun Illustration(drawableRes: Int, message: String?, isError: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(drawableRes),
            contentDescription = null, // decorative; the message carries the meaning
            modifier = Modifier.fillMaxWidth(0.6f),
        )
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}
