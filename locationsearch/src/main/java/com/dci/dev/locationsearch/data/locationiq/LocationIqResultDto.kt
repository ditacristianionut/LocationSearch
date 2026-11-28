package com.dci.dev.locationsearch.data.locationiq

import com.dci.dev.locationsearch.domain.Location
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
internal data class LocationIqResultDto(
    @Json(name = "place_id") val id: String?,
    val lat: String,
    val lon: String,
    @Json(name = "display_name") val displayName: String?,
    val address: AddressDto?,
) {
    /** Null when the coordinates are malformed, so one bad row never fails the whole search. */
    fun toLocation(): Location? {
        val latitude = lat.toDoubleOrNull() ?: return null
        val longitude = lon.toDoubleOrNull() ?: return null
        val fullName = displayName.orEmpty()
        return Location(
            placeId = id ?: "$lat,$lon",
            name = address?.shortName()?.takeIf { it.isNotBlank() } ?: fullName,
            region = address?.county ?: address?.municipality,
            country = address?.country ?: fullName.split(", ").lastOrNull()?.takeIf { it.isNotBlank() },
            latitude = latitude,
            longitude = longitude,
        )
    }
}

@JsonClass(generateAdapter = true)
internal data class AddressDto(
    val town: String?,
    val village: String?,
    val municipality: String?,
    val county: String?,
    val country: String?,
    @Json(name = "country_code") val countryCode: String?,
) {
    /** "Town, Country" (or county/municipality when the country is missing); null if neither town nor village. */
    fun shortName(): String? {
        val place = town?.takeIf { it.isNotBlank() } ?: village?.takeIf { it.isNotBlank() } ?: return null
        val suffix = country ?: county ?: if (town.isNullOrBlank()) municipality else null
        return if (suffix.isNullOrBlank()) place else "$place, $suffix"
    }
}
