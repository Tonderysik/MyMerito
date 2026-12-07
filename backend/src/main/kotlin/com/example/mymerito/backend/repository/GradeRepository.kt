package com.example.mymerito.backend.repository

import com.example.mymerito.backend.db.Grades
import com.example.mymerito.backend.model.Grade
import com.example.mymerito.backend.model.GradeRequest
import com.example.mymerito.backend.model.GradeSummary
import kotlin.math.roundToInt
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

class GradeRepository(private val database: Database) {

    suspend fun all(): List<Grade> = database.query {
        Grades.selectAll().orderBy(Grades.id).map { it.toGrade() }
    }

    suspend fun find(id: Int): Grade? = database.query {
        Grades.selectAll().where { Grades.id eq id }.singleOrNull()?.toGrade()
    }

    suspend fun add(request: GradeRequest): Grade = database.query {
        val id = Grades.insertAndGetId { it.fill(request) }.value
        Grade(id, request.subject, request.grade, request.ects, request.semester)
    }

    suspend fun update(id: Int, request: GradeRequest): Grade? = database.query {
        val updated = Grades.update({ Grades.id eq id }) { it.fill(request) }
        if (updated == 0) null
        else Grade(id, request.subject, request.grade, request.ects, request.semester)
    }

    suspend fun delete(id: Int): Boolean = database.query {
        Grades.deleteWhere { Grades.id eq id } > 0
    }

    /** Średnia ważona punktami ECTS, zaokrąglona do dwóch miejsc. */
    suspend fun summary(): GradeSummary {
        val grades = all()
        val totalEcts = grades.sumOf { it.ects }
        if (totalEcts == 0) return GradeSummary(0.0, 0)
        val average = grades.sumOf { it.grade * it.ects } / totalEcts
        return GradeSummary((average * 100).roundToInt() / 100.0, totalEcts)
    }

    private fun UpdateBuilder<*>.fill(request: GradeRequest) {
        this[Grades.subject] = request.subject
        this[Grades.grade] = request.grade
        this[Grades.ects] = request.ects
        this[Grades.semester] = request.semester
    }

    private fun ResultRow.toGrade() = Grade(
        id = this[Grades.id].value,
        subject = this[Grades.subject],
        grade = this[Grades.grade],
        ects = this[Grades.ects],
        semester = this[Grades.semester]
    )
}
