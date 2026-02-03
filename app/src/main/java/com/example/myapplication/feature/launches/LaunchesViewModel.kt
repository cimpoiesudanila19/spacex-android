package com.example.myapplication.feature.launches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.LaunchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LaunchesViewModel @Inject constructor(
    private val repository: LaunchRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LaunchesState())
    val state: StateFlow<LaunchesState> = _state.asStateFlow()

    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeLaunches().collect { launches ->
                _state.update { it.copy(launches = launches, isLoading = false) }
            }
        }
        load()
    }

    fun load() = refresh()

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.refreshLaunches()
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message ?: "Unknown error") } }
                .onSuccess { _state.update { it.copy(isLoading = false) } }
        }
    }
}
