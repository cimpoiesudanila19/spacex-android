package com.example.myapplication.data.repository

import com.example.myapplication.data.api.SpaceXApi
import com.example.myapplication.data.api.dto.LaunchDto
import com.example.myapplication.data.api.dto.LinksDto
import com.example.myapplication.data.api.dto.PatchDto
import com.example.myapplication.data.db.dao.LaunchDao
import com.example.myapplication.data.db.entity.LaunchEntity
import com.example.myapplication.domain.model.Launch
import com.example.myapplication.data.repository.LaunchRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class LaunchRepositoryTest {

    private lateinit var api: SpaceXApi
    private lateinit var dao: LaunchDao
    private lateinit var repository: LaunchRepository

    private val launchDto = LaunchDto(
        id = "id1",
        name = "Mission 1",
        dateUtc = "2024-01-15T12:00:00.000Z",
        links = LinksDto(patch = PatchDto(small = "https://patch.small", large = "https://patch.large")),
    )
    private val launchEntity = LaunchEntity(
        id = "id1",
        name = "Mission 1",
        dateUtc = "2024-01-15T12:00:00.000Z",
        dateUtcMillis = 1705312800000L,
        patchSmallUrl = "https://patch.small",
        webcastUrl = null,
        youtubeId = null,
    )
    private val launch = Launch(
        id = "id1",
        name = "Mission 1",
        dateUtc = "2024-01-15T12:00:00.000Z",
        patchSmallUrl = "https://patch.small",
        webcastUrl = null,
        youtubeId = null,
    )

    @Before
    fun setup() {
        api = mock()
        dao = mock()
        repository = LaunchRepository(api, dao)
    }

    @Test
    fun observeLaunches_emitsFromDaoMappedToDomain() = runTest {
        whenever(dao.getAllLaunches()).thenReturn(flowOf(listOf(launchEntity)))

        val results = repository.observeLaunches().toList()

        assertEquals(1, results.size)
        assertEquals(listOf(launch), results[0])
    }

    @Test
    fun refreshLaunches_fetchesAndInserts() = runTest {
        whenever(api.getLaunches()).thenReturn(listOf(launchDto))

        val result = repository.refreshLaunches()

        assertTrue(result.isSuccess)
        verify(dao).insertAll(any())
    }

    @Test
    fun refreshLaunches_whenApiFails_returnsFailure() = runTest {
        whenever(api.getLaunches()).thenThrow(RuntimeException("Network error"))

        val result = repository.refreshLaunches()

        assertFalse(result.isSuccess)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun getLaunchById_whenInCache_returnsFromDao() = runTest {
        whenever(dao.getById("id1")).thenReturn(launchEntity)

        val result = repository.getLaunchById("id1")

        assertTrue(result.isSuccess)
        assertEquals(launch, result.getOrNull())
        verify(dao).getById(eq("id1"))
    }

    @Test
    fun getLaunchById_whenNotInCache_fetchesFromApiAndCaches() = runTest {
        whenever(dao.getById("id1")).thenReturn(null)
        whenever(api.getLaunchById("id1")).thenReturn(launchDto)

        val result = repository.getLaunchById("id1")

        assertTrue(result.isSuccess)
        assertEquals(launch, result.getOrNull())
        verify(api).getLaunchById(eq("id1"))
        verify(dao).insert(any())
    }

    @Test
    fun getLaunchById_whenApiFails_returnsFailure() = runTest {
        whenever(dao.getById("id1")).thenReturn(null)
        whenever(api.getLaunchById("id1")).thenThrow(RuntimeException("Not found"))

        val result = repository.getLaunchById("id1")

        assertTrue(result.isFailure)
        assertNull(result.getOrNull())
    }
}
