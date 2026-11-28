package com.dci.dev.locationsearch.domain

/** A place a user can pick. Immutable; [placeId] is provider-neutral and stable per provider. */
public data class Location(
    val placeId: String,
    val name: String,
    val region: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double,
)
