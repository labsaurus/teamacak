package com.zawasport.teamshuffle.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zawasport.teamshuffle.data.repository.SessionRepository
import com.zawasport.teamshuffle.domain.model.SavedSession
import com.zawasport.teamshuffle.domain.model.TeamResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val sessions: List<SavedSession> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    val sessions: StateFlow<List<SavedSession>> = sessionRepository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun saveSession(result: TeamResult, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = sessionRepository.saveSession(result)
            onSaved(id)
        }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            sessionRepository.deleteSession(id)
        }
    }

    fun clearAllSessions() {
        viewModelScope.launch {
            sessionRepository.clearAllSessions()
        }
    }
}
