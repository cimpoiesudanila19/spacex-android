package com.example.myapplication.feature.launches

import com.example.myapplication.domain.model.Launch
import com.example.myapplication.data.repository.LaunchRepository
import com.example.myapplication.util.MainDispatcherRule
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class LaunchesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: LaunchRepository
    private lateinit var viewModel: LaunchesViewModel

    private val sampleLaunches = listOf(
        Launch(
            id = "1",
            name = "Mission 1",
            dateUtc = "2024-01-01T00:00:00.000Z",
            patchSmallUrl = null,
            webcastUrl = null,
        ),
    )

    @Before
    fun setup() {
        repository = mock()
    }

    @Test
    fun init_whenObserveEmitsLaunches_hasLaunchesAndNoError() = runTest {
        whenever(repository.observeLaunches()).thenReturn(flowOf(sampleLaunches))
        whenever(repository.refreshLaunches()).thenReturn(Result.success(Unit))

        viewModel = LaunchesViewModel(repository)

        val state = viewModel.state.value
        assertEquals(sampleLaunches, state.launches)
        assertNull(state.error)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun refresh_whenRepositoryFails_setsError() = runTest {
        whenever(repository.observeLaunches()).thenReturn(flowOf(emptyList()))
        whenever(repository.refreshLaunches()).thenReturn(
            Result.failure(RuntimeException("Network error")),
        )

        viewModel = LaunchesViewModel(repository)

        val state = viewModel.state.value
        assertEquals("Network error", state.error)
        assertEquals(emptyList<Launch>(), state.launches)
    }
}
