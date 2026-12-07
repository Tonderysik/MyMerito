package com.example.mymerito.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class GradeDto(
    val id: Int,
    val subject: String,
    val grade: Double,
    val ects: Int,
    val semester: Int
)

@Serializable
data class GradeRequestDto(
    val subject: String,
    val grade: Double,
    val ects: Int,
    val semester: Int
)

@Serializable
data class GradeSummaryDto(val average: Double, val totalEcts: Int)

@Serializable
data class ScheduleItemDto(
    val id: Int,
    val startTime: String,
    val endTime: String,
    val title: String,
    val room: String,
    val lecturer: String,
    val date: String
)

@Serializable
data class ErrorDto(val error: String, val status: Int)
