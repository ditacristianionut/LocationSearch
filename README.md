# LocationSearch

Material 3 Expressive location search for Jetpack Compose, backed by a pluggable geocoding provider (currently LocationIQ).

## Install

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/ditacristianionut/LocationSearch")
        credentials { username = System.getenv("GPR_USER"); password = System.getenv("GPR_API_KEY") }
    }
}
dependencies { implementation("com.dci.dev:locationsearch:2.0.0") }
```

## Use

```kotlin
val locationSearch = LocationSearch.create(
    provider = SearchProvider.LocationIq(BuildConfig.LOCATION_IQ_API_KEY),
    enableLogging = BuildConfig.DEBUG, // API keys are always redacted from logs
)

LocationSearchTheme { // optional: only if your app has no MaterialTheme of its own
    LocationSearchScreen(
        locationSearch = locationSearch,
        onLocationSelected = { location -> /* ... */ },
        onBack = { /* ... */ },
    )
}

// Switch provider at any moment (stale results are cleared, the typed query is kept):
locationSearch.setProvider(SearchProvider.LocationIq(otherKey))
```

Keep one `LocationSearch` instance for as long as the screen lives. For custom UIs use `locationSearch.search(query)`, which returns `SearchResult` (`Success`, `Empty`, `Failure(reason)`).

Searching runs on the keyboard search action or the search button (minimum 3 characters). There is no search-as-you-type.

## Adding a provider

Add a subtype to `SearchProvider`, a repository implementing `SearchRepository`, and handle it in `DefaultLocationSearch.repositoryFor` (the `when` is exhaustive, so the compiler tells you).

## Security and privacy

- The API key is supplied by the host app at runtime; nothing is stored in the library. A key inside an app can be extracted, so restrict it in the provider dashboard and set a quota. Put a backend proxy in front if you need real secrecy.
- HTTPS only; no cleartext exceptions.
- No history, cache or analytics. Only the query and key are sent, to the selected provider.
- Logging is opt-in and redacts the `key` parameter.

## Build

`local.properties` (git-ignored) may hold `locationiq.apiKey=...` for the sample app. Publishing reads `GPR_USER` and `GPR_API_KEY` from the environment; the version is `VERSION_NAME` in `gradle.properties`.
