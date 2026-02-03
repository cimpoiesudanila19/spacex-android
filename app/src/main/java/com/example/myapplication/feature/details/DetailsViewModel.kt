package com.example.myapplication.feature.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.LaunchRepository
import com.example.myapplication.domain.model.Launch
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailsState(
    val launch: Launch? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val repository: LaunchRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val launchId: String = checkNotNull(savedStateHandle["launchId"]) {
        "launchId is required"
    }

    private val _state = MutableStateFlow(DetailsState())
    val state: StateFlow<DetailsState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getLaunchById(launchId)
                .fold(
                    onSuccess = { launch ->
                        _state.update { it.copy(launch = launch, isLoading = false, error = null) }
                    },
                    onFailure = { e ->
                        _state.update { it.copy(isLoading = false, error = e.message ?: "Unknown error") }
                    },
                )
        }
    }
}
