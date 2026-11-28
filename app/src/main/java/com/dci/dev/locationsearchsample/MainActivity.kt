package com.dci.dev.locationsearchsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.dci.dev.locationsearch.LocationSearch
import com.dci.dev.locationsearch.domain.SearchProvider
import com.dci.dev.locationsearch.ui.LocationSearchScreen
import com.dci.dev.locationsearch.ui.LocationSearchTheme

class MainActivity : ComponentActivity() {

    // One shared instance; call setProvider(...) on it whenever the app wants another provider.
    private val locationSearch by lazy {
        LocationSearch.create(
            provider = SearchProvider.LocationIq(BuildConfig.LOCATION_IQ_API_KEY.ifBlank { "missing-key" }),
            enableLogging = BuildConfig.DEBUG,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocationSearchTheme {
                var searching by rememberSaveable { mutableStateOf(false) }
                var selected by rememberSaveable { mutableStateOf<String?>(null) }

                if (searching) {
                    BackHandler { searching = false }
                    LocationSearchScreen(
                        locationSearch = locationSearch,
                        onLocationSelected = { selected = it.name; searching = false },
                        onBack = { searching = false },
                    )
                } else {
                    Scaffold(Modifier.fillMaxSize()) { padding ->
                        Column(
                            Modifier.fillMaxSize().padding(padding).padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(selected ?: "No location selected")
                            Button(onClick = { searching = true }, Modifier.padding(top = 16.dp)) { Text("Search location") }
                        }
                    }
                }
            }
        }
    }
}
