package com.dci.dev.locationsearch.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.dci.dev.locationsearch.LocationSearch
import com.dci.dev.locationsearch.domain.Location

/** Shim for View-based hosts. Set [locationSearch] before the fragment is attached. */
@Deprecated("Use the LocationSearchScreen composable.", ReplaceWith("LocationSearchScreen"))
public class LocationSearchFragment : Fragment() {

    public var locationSearch: LocationSearch? = null
    public var onLocationSelected: ((Location) -> Unit)? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val search = locationSearch ?: error("LocationSearchFragment.locationSearch must be set")
                LocationSearchTheme {
                    LocationSearchScreen(
                        locationSearch = search,
                        onLocationSelected = { onLocationSelected?.invoke(it) },
                        onBack = { parentFragmentManager.popBackStack() },
                    )
                }
            }
        }
}
