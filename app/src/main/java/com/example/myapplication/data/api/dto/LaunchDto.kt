package com.example.myapplication.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LaunchDto(
    val id: String,
    val name: String,
    @SerialName("date_utc") val dateUtc: String,
    val links: LinksDto? = null,
)

@Serializable
data class LinksDto(
    val patch: PatchDto? = null,
    val webcast: String? = null,
    @SerialName("youtube_id") val youtubeId: String? = null,
)

@Serializable
data class PatchDto(
    val small: String? = null,
    val large: String? = null,
)
