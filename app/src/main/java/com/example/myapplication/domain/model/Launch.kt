package com.example.myapplication.domain.model

data class Launch(
    val id: String,
    val name: String,
    val dateUtc: String,
    val patchSmallUrl: String?,
    val webcastUrl: String?,
    val youtubeId: String? = null,
)
