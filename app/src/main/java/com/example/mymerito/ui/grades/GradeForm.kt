package com.example.mymerito.ui.grades

import com.example.mymerito.data.remote.GradeRequestDto

val ALLOWED_GRADES = listOf(2.0, 3.0, 3.5, 4.0, 4.5, 5.0)

/** Zawartość pól formularza oceny wraz z walidacją po stronie aplikacji. */
data class GradeForm(
    val subject: String = "",
    val grade: Double? = null,
    val ects: String = "",
    val semester: String = "1"
) {
    val subjectError: String?
        get() = when {
            subject.isBlank() -> "Podaj nazwę przedmiotu"
            subject.length > 200 -> "Nazwa może mieć najwyżej 200 znaków"
            else -> null
        }
    val gradeError: String?
        get() = if (grade in ALLOWED_GRADES) null else "Wybierz ocenę"
    val ectsError: String?
        get() = if (ects.toIntOrNull() in 1..30) null else "ECTS: liczba od 1 do 30"
    val semesterError: String?
        get() = if ((semester.toIntOrNull() ?: 0) >= 1) null else "Semestr: liczba od 1"

    fun toRequest(): GradeRequestDto? {
        if (listOf(subjectError, gradeError, ectsError, semesterError).any { it != null }) return null
        return GradeRequestDto(subject.trim(), grade!!, ects.toInt(), semester.toInt())
    }
}
