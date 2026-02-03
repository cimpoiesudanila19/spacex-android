package com.example.myapplication.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "launches")
data class LaunchEntity(
    @PrimaryKey val id: String,
    val name: String,
    val dateUtc: String,
    val dateUtcMillis: Long,
    val patchSmallUrl: String?,
    val webcastUrl: String?,
    val youtubeId: String? = null,
)
