package com.example.myapplication.data.mapper

import com.example.myapplication.data.api.dto.LaunchDto
import com.example.myapplication.data.db.entity.LaunchEntity
import com.example.myapplication.domain.model.Launch
import java.time.Instant

object LaunchMapper {

    private fun String.toEpochMillis(): Long =
        runCatching { Instant.parse(this).toEpochMilli() }.getOrDefault(0L)

    fun LaunchDto.toDomain(): Launch = Launch(
        id = id,
        name = name,
        dateUtc = dateUtc,
        patchSmallUrl = links?.patch?.small,
        webcastUrl = links?.webcast,
        youtubeId = links?.youtubeId,
    )

    fun LaunchDto.toEntity(): LaunchEntity = LaunchEntity(
        id = id,
        name = name,
        dateUtc = dateUtc,
        dateUtcMillis = dateUtc.toEpochMillis(),
        patchSmallUrl = links?.patch?.small,
        webcastUrl = links?.webcast,
        youtubeId = links?.youtubeId,
    )

    fun LaunchEntity.toDomain(): Launch = Launch(
        id = id,
        name = name,
        dateUtc = dateUtc,
        patchSmallUrl = patchSmallUrl,
        webcastUrl = webcastUrl,
        youtubeId = youtubeId,
    )

    fun Launch.toEntity(): LaunchEntity = LaunchEntity(
        id = id,
        name = name,
        dateUtc = dateUtc,
        dateUtcMillis = dateUtc.toEpochMillis(),
        patchSmallUrl = patchSmallUrl,
        webcastUrl = webcastUrl,
        youtubeId = youtubeId,
    )
}
