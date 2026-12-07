package com.example.mymerito.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("api/grades")
    suspend fun getGrades(): List<GradeDto>

    @GET("api/grades/summary")
    suspend fun getSummary(): GradeSummaryDto

    @POST("api/grades")
    suspend fun addGrade(@Body request: GradeRequestDto): GradeDto

    @PUT("api/grades/{id}")
    suspend fun updateGrade(@Path("id") id: Int, @Body request: GradeRequestDto): GradeDto

    @DELETE("api/grades/{id}")
    suspend fun deleteGrade(@Path("id") id: Int): Response<Unit>

    @GET("api/schedule")
    suspend fun getSchedule(): List<ScheduleItemDto>
}
