package com.example.mymerito

import com.example.mymerito.data.remote.GradeRequestDto
import com.example.mymerito.ui.UiState
import com.example.mymerito.ui.grades.GradesData
import com.example.mymerito.ui.grades.GradesViewModel
import com.example.mymerito.ui.grades.formatAverage
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class GradesViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeGradesRepository()
    private val request = GradeRequestDto("Sieci", 3.0, 10, 1)

    private fun GradesViewModel.data(): GradesData = (state.value as UiState.Success).data

    @Test
    fun `stan przechodzi z Loading do Success`() = runTest(mainRule.dispatcher) {
        val viewModel = GradesViewModel(repository)
        assertEquals(UiState.Loading, viewModel.state.value)
        advanceUntilIdle()
        assertEquals(2, viewModel.data().grades.size)
    }

    @Test
    fun `blad sieci daje stan Error`() = runTest(mainRule.dispatcher) {
        repository.error = IOException("brak sieci")
        val viewModel = GradesViewModel(repository)
        assertEquals(UiState.Loading, viewModel.state.value)
        advanceUntilIdle()
        val state = viewModel.state.value as UiState.Error
        assertTrue(state.message.startsWith("Brak połączenia z serwerem"))
    }

    @Test
    fun `ponowienie po bledzie pobiera dane`() = runTest(mainRule.dispatcher) {
        repository.error = IOException()
        val viewModel = GradesViewModel(repository)
        advanceUntilIdle()
        repository.error = null
        viewModel.load()
        advanceUntilIdle()
        assertEquals(2, viewModel.data().grades.size)
    }

    @Test
    fun `srednia jest pobierana i formatowana`() = runTest(mainRule.dispatcher) {
        val viewModel = GradesViewModel(repository)
        advanceUntilIdle()
        // (5.0*6 + 4.0*4) / 10 = 4.6
        assertEquals("4.60", formatAverage(viewModel.data().summary.average))
        assertEquals(10, viewModel.data().summary.totalEcts)
    }

    @Test
    fun `po dodaniu lista i srednia sie odswiezaja`() = runTest(mainRule.dispatcher) {
        val viewModel = GradesViewModel(repository)
        advanceUntilIdle()
        viewModel.addGrade(request)
        advanceUntilIdle()
        assertEquals(3, viewModel.data().grades.size)
        assertEquals("3.80", formatAverage(viewModel.data().summary.average))
    }

    @Test
    fun `po edycji lista sie odswieza`() = runTest(mainRule.dispatcher) {
        val viewModel = GradesViewModel(repository)
        advanceUntilIdle()
        viewModel.updateGrade(1, request)
        advanceUntilIdle()
        assertEquals("Sieci", viewModel.data().grades.first().subject)
    }

    @Test
    fun `po usunieciu lista i srednia sie odswiezaja`() = runTest(mainRule.dispatcher) {
        val viewModel = GradesViewModel(repository)
        advanceUntilIdle()
        viewModel.deleteGrade(1)
        advanceUntilIdle()
        assertEquals(listOf(2), viewModel.data().grades.map { it.id })
        assertEquals("4.00", formatAverage(viewModel.data().summary.average))
    }

    @Test
    fun `blad 400 z API trafia do komunikatu Snackbara`() = runTest(mainRule.dispatcher) {
        val viewModel = GradesViewModel(repository)
        advanceUntilIdle()
        val body = """{"error":"ECTS musi być w zakresie 1–30","status":400}""".toResponseBody()
        repository.error = HttpException(Response.error<Unit>(400, body))
        viewModel.addGrade(request)
        advanceUntilIdle()
        assertEquals("ECTS musi być w zakresie 1–30", viewModel.message.value)
        viewModel.messageShown()
        assertNull(viewModel.message.value)
    }
}
