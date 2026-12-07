package com.example.mymerito

import com.example.mymerito.data.remote.GradeRequestDto
import com.example.mymerito.ui.grades.GradeForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GradeFormTest {
    private val valid = GradeForm(" Sieci ", 4.0, "5", "2")

    @Test
    fun `poprawny formularz tworzy zadanie`() {
        assertEquals(GradeRequestDto("Sieci", 4.0, 5, 2), valid.toRequest())
    }

    @Test
    fun `bledne pola blokuja zapis`() {
        listOf(
            valid.copy(subject = " "),
            valid.copy(grade = null),
            valid.copy(grade = 7.0),
            valid.copy(ects = "-3"),
            valid.copy(ects = "31"),
            valid.copy(ects = "abc"),
            valid.copy(semester = "0")
        ).forEach { assertNull(it.toString(), it.toRequest()) }
    }
}
