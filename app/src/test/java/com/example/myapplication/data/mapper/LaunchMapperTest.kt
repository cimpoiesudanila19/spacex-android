package com.example.myapplication.data.mapper

import com.example.myapplication.data.api.dto.LaunchDto
import com.example.myapplication.data.api.dto.LinksDto
import com.example.myapplication.data.api.dto.PatchDto
import com.example.myapplication.data.db.entity.LaunchEntity
import com.example.myapplication.domain.model.Launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchMapperTest {

    private val dto = LaunchDto(
        id = "id1",
        name = "Mission 1",
        dateUtc = "2024-01-15T12:00:00.000Z",
        links = LinksDto(
            patch = PatchDto(small = "https://patch.small", large = "https://patch.large"),
            webcast = "https://youtube.com/watch?v=abc",
            youtubeId = "abc",
        ),
    )

    @Test
    fun dto_toDomain_mapsAllFields() {
        val launch = with(LaunchMapper) { dto.toDomain() }
        assertEquals("id1", launch.id)
        assertEquals("Mission 1", launch.name)
        assertEquals("2024-01-15T12:00:00.000Z", launch.dateUtc)
        assertEquals("https://patch.small", launch.patchSmallUrl)
        assertEquals("https://youtube.com/watch?v=abc", launch.webcastUrl)
        assertEquals("abc", launch.youtubeId)
    }

    @Test
    fun dto_toEntity_mapsAllFields() {
        val entity = with(LaunchMapper) { dto.toEntity() }
        assertEquals("id1", entity.id)
        assertEquals("Mission 1", entity.name)
        assertEquals("2024-01-15T12:00:00.000Z", entity.dateUtc)
        assertTrue("dateUtcMillis should be > 0 for valid ISO-8601", entity.dateUtcMillis > 0)
        assertEquals("https://patch.small", entity.patchSmallUrl)
        assertEquals("https://youtube.com/watch?v=abc", entity.webcastUrl)
        assertEquals("abc", entity.youtubeId)
    }

    @Test
    fun dto_toEntity_dateUtcMillis_parsedCorrectly() {
        val dtoFixedDate = dto.copy(dateUtc = "2020-12-06T16:17:00.000Z")
        val entity = with(LaunchMapper) { dtoFixedDate.toEntity() }
        assertTrue(entity.dateUtcMillis > 0)
    }

    @Test
    fun dto_withNullLinks_mapsToNullOptionalFields() {
        val dtoNoLinks = dto.copy(links = null)
        val launch = with(LaunchMapper) { dtoNoLinks.toDomain() }
        assertNull(launch.patchSmallUrl)
        assertNull(launch.webcastUrl)
        assertNull(launch.youtubeId)
    }

    @Test
    fun entity_toDomain_roundtrip() {
        val entity = with(LaunchMapper) { dto.toEntity() }
        val launch = with(LaunchMapper) { entity.toDomain() }
        assertEquals(dto.id, launch.id)
        assertEquals(dto.name, launch.name)
        assertEquals(dto.dateUtc, launch.dateUtc)
    }

    @Test
    fun launch_toEntity_roundtrip() {
        val launch = Launch(
            id = "id2",
            name = "Mission 2",
            dateUtc = "2024-02-01T00:00:00.000Z",
            patchSmallUrl = null,
            webcastUrl = null,
            youtubeId = null,
        )
        val entity = with(LaunchMapper) { launch.toEntity() }
        assertEquals(launch.id, entity.id)
        assertEquals(launch.name, entity.name)
        val back = with(LaunchMapper) { entity.toDomain() }
        assertEquals(launch.id, back.id)
        assertEquals(launch.name, back.name)
    }
}
