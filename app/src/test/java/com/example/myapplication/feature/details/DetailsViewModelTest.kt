package com.example.myapplication.feature.details

import androidx.lifecycle.SavedStateHandle
import com.example.myapplication.data.repository.LaunchRepository
import com.example.myapplication.domain.model.Launch
import com.example.myapplication.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: LaunchRepository
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: DetailsViewModel

    private val sampleLaunch = Launch(
        id = "1",
        name = "Mission 1",
        dateUtc = "2024-01-01T00:00:00.000Z",
        patchSmallUrl = null,
        webcastUrl = "https://youtube.com/watch?v=xxx",
    )

    @Before
    fun setup() {
        repository = mock()
        savedStateHandle = SavedStateHandle(mapOf("launchId" to "1"))
    }

    @Test
    fun init_whenRepositoryReturnsSuccess_setsLaunchInState() = runTest {
        whenever(repository.getLaunchById("1")).thenReturn(Result.success(sampleLaunch))

        viewModel = DetailsViewModel(repository, savedStateHandle)

        val state = viewModel.state.value
        assertEquals(sampleLaunch, state.launch)
        assertNull(state.error)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun init_whenRepositoryFails_setsError() = runTest {
        whenever(repository.getLaunchById("1")).thenReturn(
            Result.failure(RuntimeException("Not found")),
        )

        viewModel = DetailsViewModel(repository, savedStateHandle)

        val state = viewModel.state.value
        assertEquals("Not found", state.error)
        assertNull(state.launch)
    }
}
