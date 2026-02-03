package com.example.myapplication.data.repository

import com.example.myapplication.data.api.SpaceXApi
import com.example.myapplication.data.db.dao.LaunchDao
import com.example.myapplication.data.mapper.LaunchMapper
import com.example.myapplication.domain.model.Launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LaunchRepository @Inject constructor(
    private val api: SpaceXApi,
    private val dao: LaunchDao,
) {

    fun observeLaunches(): Flow<List<Launch>> =
        dao.getAllLaunches()
            .map { entities -> entities.map { with(LaunchMapper) { it.toDomain() } } }

    suspend fun refreshLaunches(): Result<Unit> = runCatching {
        val list = api.getLaunches()
        val entities = list.map { with(LaunchMapper) { it.toEntity() } }
        dao.insertAll(entities)
    }.map { Unit }

    suspend fun getLaunchById(id: String): Result<Launch> = runCatching {
        dao.getById(id)?.let { with(LaunchMapper) { it.toDomain() } } ?: run {
            val launch = with(LaunchMapper) { api.getLaunchById(id).toDomain() }
            dao.insert(with(LaunchMapper) { launch.toEntity() })
            launch
        }
    }
}
