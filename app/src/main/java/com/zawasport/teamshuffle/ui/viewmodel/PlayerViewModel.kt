package com.zawasport.teamshuffle.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zawasport.teamshuffle.data.repository.PlayerRepository
import com.zawasport.teamshuffle.domain.model.Player
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
) : ViewModel() {

    val players: StateFlow<List<Player>> = playerRepository.players
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun addPlayer(name: String, skillLevel: Int = 3) {
        viewModelScope.launch { playerRepository.addPlayer(name, skillLevel) }
    }

    fun addPlayersBulk(rawText: String) {
        val names = rawText
            .split("\n", ",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        viewModelScope.launch { playerRepository.addPlayers(names) }
    }

    fun updatePlayer(id: String, newName: String, skillLevel: Int) {
        viewModelScope.launch { playerRepository.updatePlayer(id, newName, skillLevel) }
    }

    fun deletePlayer(id: String) {
        viewModelScope.launch { playerRepository.deletePlayer(id) }
    }

    fun clearAllPlayers() {
        viewModelScope.launch { playerRepository.clearPlayers() }
    }

    fun loadSamplePlayers() {
        viewModelScope.launch { playerRepository.loadSamplePlayers() }
    }
}
