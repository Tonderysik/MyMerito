package com.example.mymerito.data.repository

import com.example.mymerito.data.remote.ApiService
import com.example.mymerito.data.remote.GradeDto
import com.example.mymerito.data.remote.GradeRequestDto
import com.example.mymerito.data.remote.GradeSummaryDto
import retrofit2.HttpException

interface GradesRepository {
    suspend fun getGrades(): List<GradeDto>
    suspend fun getSummary(): GradeSummaryDto
    suspend fun addGrade(request: GradeRequestDto)
    suspend fun updateGrade(id: Int, request: GradeRequestDto)
    suspend fun deleteGrade(id: Int)
}

class RemoteGradesRepository(private val api: ApiService) : GradesRepository {
    override suspend fun getGrades() = api.getGrades()

    override suspend fun getSummary() = api.getSummary()

    override suspend fun addGrade(request: GradeRequestDto) {
        api.addGrade(request)
    }

    override suspend fun updateGrade(id: Int, request: GradeRequestDto) {
        api.updateGrade(id, request)
    }

    override suspend fun deleteGrade(id: Int) {
        val response = api.deleteGrade(id)
        if (!response.isSuccessful) throw HttpException(response)
    }
}
