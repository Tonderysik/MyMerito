package com.example.mymerito.data.repository

import com.example.mymerito.data.remote.ApiService
import com.example.mymerito.data.remote.ScheduleItemDto

interface ScheduleRepository {
    suspend fun getSchedule(): List<ScheduleItemDto>
}

class RemoteScheduleRepository(private val api: ApiService) : ScheduleRepository {
    override suspend fun getSchedule() = api.getSchedule()
}
