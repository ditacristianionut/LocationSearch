# Glossary

**Location**: A place a user can pick, identified by a provider-neutral place id, a name, a region, a country and coordinates. Immutable.

**Search Provider**: An external geocoding service that turns a query into Locations. Currently only LocationIQ.

**Search Query**: The text a user types to find Locations. Must reach a minimum length before it is searched.

**Search Result**: The outcome of one search: Success (Locations), Empty (no matches), or Failure with a reason: network unavailable, rate limited, unauthorized, or unknown.

**Host App**: The application that embeds the library. It supplies the API key, the provider choice and the theme.
