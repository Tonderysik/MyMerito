package com.example.mymerito.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mymerito.data.remote.ApiClient
import com.example.mymerito.data.remote.ScheduleItemDto
import com.example.mymerito.data.repository.RemoteScheduleRepository
import com.example.mymerito.data.repository.ScheduleRepository
import com.example.mymerito.ui.UiState
import com.example.mymerito.ui.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScheduleViewModel(private val repository: ScheduleRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<ScheduleItemDto>>>(UiState.Loading)
    val state: StateFlow<UiState<List<ScheduleItemDto>>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(repository.getSchedule())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ScheduleViewModel(RemoteScheduleRepository(ApiClient.service)) }
        }
    }
}
