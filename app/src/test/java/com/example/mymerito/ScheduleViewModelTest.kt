package com.example.mymerito

import com.example.mymerito.ui.UiState
import com.example.mymerito.ui.schedule.ScheduleViewModel
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `stan przechodzi z Loading do Success`() = runTest(mainRule.dispatcher) {
        val repository = FakeScheduleRepository()
        val viewModel = ScheduleViewModel(repository)
        assertEquals(UiState.Loading, viewModel.state.value)
        advanceUntilIdle()
        assertEquals(UiState.Success(repository.items), viewModel.state.value)
    }

    @Test
    fun `blad sieci daje stan Error`() = runTest(mainRule.dispatcher) {
        val viewModel = ScheduleViewModel(FakeScheduleRepository(IOException()))
        assertEquals(UiState.Loading, viewModel.state.value)
        advanceUntilIdle()
        assertTrue(viewModel.state.value is UiState.Error)
    }
}
