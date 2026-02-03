package com.example.myapplication.data.api

import com.example.myapplication.data.api.dto.LaunchDto
import retrofit2.http.GET
import retrofit2.http.Path

interface SpaceXApi {

    @GET("v4/launches")
    suspend fun getLaunches(): List<LaunchDto>

    @GET("v4/launches/{id}")
    suspend fun getLaunchById(@Path("id") id: String): LaunchDto
}
