package com.example.mymerito.ui.grades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mymerito.data.remote.ApiClient
import com.example.mymerito.data.remote.GradeDto
import com.example.mymerito.data.remote.GradeRequestDto
import com.example.mymerito.data.remote.GradeSummaryDto
import com.example.mymerito.data.repository.GradesRepository
import com.example.mymerito.data.repository.RemoteGradesRepository
import com.example.mymerito.ui.UiState
import com.example.mymerito.ui.toUserMessage
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GradesData(val grades: List<GradeDto>, val summary: GradeSummaryDto)

fun formatAverage(average: Double): String = String.format(Locale.US, "%.2f", average)

class GradesViewModel(private val repository: GradesRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<GradesData>>(UiState.Loading)
    val state: StateFlow<UiState<GradesData>> = _state.asStateFlow()

    /** Komunikat do wyświetlenia w Snackbarze. */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        _state.value = UiState.Loading
        fetch()
    }

    fun addGrade(request: GradeRequestDto) = change { repository.addGrade(request) }

    fun updateGrade(id: Int, request: GradeRequestDto) = change { repository.updateGrade(id, request) }

    fun deleteGrade(id: Int) = change { repository.deleteGrade(id) }

    fun messageShown() {
        _message.value = null
    }

    private fun change(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = e.toUserMessage()
            }
            // Odświeżamy także po błędzie, np. gdy rekord został już usunięty na serwerze
            fetch()
        }
    }

    private fun fetch() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = try {
                UiState.Success(GradesData(repository.getGrades(), repository.getSummary()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { GradesViewModel(RemoteGradesRepository(ApiClient.service)) }
        }
    }
}
