package com.example.mymerito

import com.example.mymerito.data.remote.GradeDto
import com.example.mymerito.data.remote.GradeRequestDto
import com.example.mymerito.data.remote.GradeSummaryDto
import com.example.mymerito.data.remote.ScheduleItemDto
import com.example.mymerito.data.repository.GradesRepository
import com.example.mymerito.data.repository.ScheduleRepository

/** Repozytorium w pamięci. Ustawienie [error] symuluje błąd każdego wywołania. */
class FakeGradesRepository : GradesRepository {
    var error: Exception? = null
    private val grades = mutableListOf(
        GradeDto(1, "Kotlin", 5.0, 6, 1),
        GradeDto(2, "Architektura", 4.0, 4, 1)
    )
    private var nextId = 3

    private fun check() {
        error?.let { throw it }
    }

    override suspend fun getGrades(): List<GradeDto> {
        check()
        return grades.toList()
    }

    override suspend fun getSummary(): GradeSummaryDto {
        check()
        val ects = grades.sumOf { it.ects }
        val average = if (ects == 0) 0.0 else grades.sumOf { it.grade * it.ects } / ects
        return GradeSummaryDto(average, ects)
    }

    override suspend fun addGrade(request: GradeRequestDto) {
        check()
        grades += GradeDto(nextId++, request.subject, request.grade, request.ects, request.semester)
    }

    override suspend fun updateGrade(id: Int, request: GradeRequestDto) {
        check()
        val index = grades.indexOfFirst { it.id == id }
        grades[index] = GradeDto(id, request.subject, request.grade, request.ects, request.semester)
    }

    override suspend fun deleteGrade(id: Int) {
        check()
        grades.removeAll { it.id == id }
    }
}

class FakeScheduleRepository(private val error: Exception? = null) : ScheduleRepository {
    val items = listOf(ScheduleItemDto(1, "08:15", "11:30", "PUM", "204A", "dr Kowalski", "2026-12-12"))

    override suspend fun getSchedule(): List<ScheduleItemDto> {
        error?.let { throw it }
        return items
    }
}
