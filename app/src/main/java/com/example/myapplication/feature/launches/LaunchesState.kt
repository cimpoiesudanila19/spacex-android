package com.example.myapplication.feature.launches

import com.example.myapplication.domain.model.Launch

data class LaunchesState(
    val launches: List<Launch> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)
