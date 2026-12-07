package com.example.mymerito.backend.model

import kotlinx.serialization.Serializable

@Serializable
data class Grade(
    val id: Int,
    val subject: String,
    val grade: Double,
    val ects: Int,
    val semester: Int
)

/** Dane przesyłane przy dodawaniu i edycji oceny. */
@Serializable
data class GradeRequest(
    val subject: String,
    val grade: Double,
    val ects: Int,
    val semester: Int
) {
    fun validate() {
        requireText(subject, "subject")
        require(grade in ALLOWED_GRADES) {
            "Nieprawidłowa ocena. Dozwolone: ${ALLOWED_GRADES.joinToString()}"
        }
        require(ects in 1..30) { "ECTS musi być w zakresie 1–30" }
        require(semester >= 1) { "Semestr musi być liczbą dodatnią" }
    }

    companion object {
        val ALLOWED_GRADES = listOf(2.0, 3.0, 3.5, 4.0, 4.5, 5.0)
    }
}

@Serializable
data class GradeSummary(val average: Double, val totalEcts: Int)
