package com.example.mymerito

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.mymerito.data.remote.GradeDto
import com.example.mymerito.data.remote.GradeRequestDto
import com.example.mymerito.data.remote.GradeSummaryDto
import com.example.mymerito.data.repository.GradesRepository
import com.example.mymerito.ui.LOADING_TAG
import com.example.mymerito.ui.grades.ECTS_FIELD_TAG
import com.example.mymerito.ui.grades.GradesViewModel
import com.example.mymerito.ui.grades.SUBJECT_FIELD_TAG
import com.example.mymerito.ui.theme.MyMeritoTheme
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule
import org.junit.Test

private class FakeRepository : GradesRepository {
    var failing = false
    /** Dopóki nie zostanie ukończone, pobieranie "trwa". */
    var gate: CompletableDeferred<Unit>? = null
    private val grades = mutableListOf(GradeDto(1, "Kotlin", 5.0, 6, 1))

    override suspend fun getGrades(): List<GradeDto> {
        gate?.await()
        if (failing) throw IOException()
        return grades.toList()
    }

    override suspend fun getSummary() = GradeSummaryDto(
        grades.sumOf { it.grade * it.ects } / grades.sumOf { it.ects },
        grades.sumOf { it.ects }
    )

    override suspend fun addGrade(request: GradeRequestDto) {
        grades += GradeDto(2, request.subject, request.grade, request.ects, request.semester)
    }

    override suspend fun updateGrade(id: Int, request: GradeRequestDto) = Unit

    override suspend fun deleteGrade(id: Int) = Unit
}

class GradesScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val repository = FakeRepository()

    private fun showScreen() {
        val viewModel = GradesViewModel(repository)
        compose.setContent {
            MyMeritoTheme { GradesScreen(onBack = {}, viewModel = viewModel) }
        }
    }

    @Test
    fun widacWskaznikLadowania() {
        repository.gate = CompletableDeferred()
        showScreen()
        compose.onNodeWithTag(LOADING_TAG).assertIsDisplayed()
    }

    @Test
    fun poSukcesieWidacListeIsrednia() {
        showScreen()
        compose.onNodeWithText("Kotlin").assertIsDisplayed()
        compose.onNodeWithText("Średnia ważona: 5.00 | Suma ECTS: 6").assertIsDisplayed()
        compose.onNodeWithTag(LOADING_TAG).assertDoesNotExist()
    }

    @Test
    fun bladIPonowienie() {
        repository.failing = true
        showScreen()
        compose.onNodeWithText("Brak połączenia z serwerem", substring = true).assertIsDisplayed()

        repository.failing = false
        compose.onNodeWithText("Spróbuj ponownie").performClick()
        compose.onNodeWithText("Kotlin").assertIsDisplayed()
    }

    @Test
    fun dodanieOcenyPrzezDialog() {
        showScreen()
        compose.onNodeWithText("Dodaj ocenę").performClick()
        compose.onNodeWithTag(SUBJECT_FIELD_TAG).performTextInput("Sieci")
        compose.onNodeWithText("3.0").performClick()
        compose.onNodeWithTag(ECTS_FIELD_TAG).performTextInput("4")
        compose.onNodeWithText("Zapisz").performClick()

        compose.onNodeWithText("Sieci").assertIsDisplayed()
        // (5.0*6 + 3.0*4) / 10 = 4.20
        compose.onNodeWithText("Średnia ważona: 4.20 | Suma ECTS: 10").assertIsDisplayed()
    }
}
