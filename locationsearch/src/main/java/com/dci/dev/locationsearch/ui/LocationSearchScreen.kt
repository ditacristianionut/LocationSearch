package com.dci.dev.locationsearch.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dci.dev.locationsearch.LocationSearch
import com.dci.dev.locationsearch.domain.Location

/**
 * Full-screen location search. Pass the same [LocationSearch] instance for the lifetime of the screen;
 * call [LocationSearch.setProvider] on it to change provider at any time.
 */
@Composable
public fun LocationSearchScreen(
    locationSearch: LocationSearch,
    onLocationSelected: (Location) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: LocationSearchViewModel = viewModel(
        factory = remember(locationSearch) { LocationSearchViewModel.factory(locationSearch) }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onSubmit = viewModel::submit,
        onLocationSelected = onLocationSelected,
        onBack = onBack,
        modifier = modifier,
    )
}
