package com.zawasport.teamshuffle.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zawasport.teamshuffle.data.repository.PlayerRepository
import com.zawasport.teamshuffle.domain.model.Player
import com.zawasport.teamshuffle.domain.model.Sport
import com.zawasport.teamshuffle.domain.model.TeamMode
import com.zawasport.teamshuffle.domain.model.TeamResult
import com.zawasport.teamshuffle.domain.usecase.GenerateTeamsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val selectedSport: Sport = Sport.FUTSAL,
    val teamMode: TeamMode = TeamMode.BY_SIZE,
    val customTeamSize: Int = 5,
    val teamCount: Int = 2,
    val balanced: Boolean = false,
    val playerCount: Int = 0,
    val canGenerate: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    playerRepository: PlayerRepository,
    private val generateTeamsUseCase: GenerateTeamsUseCase,
) : ViewModel() {

    private val _selectedSport = MutableStateFlow(Sport.FUTSAL)
    private val _teamMode = MutableStateFlow(TeamMode.BY_SIZE)
    private val _customTeamSize = MutableStateFlow(5)
    private val _teamCount = MutableStateFlow(2)
    private val _balanced = MutableStateFlow(false)

    private val _teamResult = MutableStateFlow<TeamResult?>(null)
    val teamResult: StateFlow<TeamResult?> = _teamResult.asStateFlow()

    private val options = combine(
        _selectedSport,
        _teamMode,
        _customTeamSize,
        _teamCount,
        _balanced,
    ) { sport, mode, size, count, balanced ->
        Options(sport, mode, size, count, balanced)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        playerRepository.players,
        options,
    ) { players, opt ->
        HomeUiState(
            selectedSport = opt.sport,
            teamMode = opt.mode,
            customTeamSize = opt.size,
            teamCount = opt.count,
            balanced = opt.balanced,
            playerCount = players.size,
            canGenerate = players.size >= 2,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(),
    )

    fun selectSport(sport: Sport) {
        _selectedSport.value = sport
        if (sport != Sport.CUSTOM) {
            _customTeamSize.value = sport.playersPerTeam
        }
    }

    fun setTeamMode(mode: TeamMode) {
        _teamMode.value = mode
    }

    fun setCustomTeamSize(size: Int) {
        _customTeamSize.value = size.coerceIn(1, 20)
    }

    fun setTeamCount(count: Int) {
        _teamCount.value = count.coerceIn(2, 12)
    }

    fun setBalanced(enabled: Boolean) {
        _balanced.value = enabled
    }

    fun generateTeams(players: List<Player>): TeamResult? {
        if (players.size < 2) return null
        val result = generateTeamsUseCase(
            players = players,
            sport = _selectedSport.value,
            mode = _teamMode.value,
            teamSizeValue = _customTeamSize.value,
            teamCountValue = _teamCount.value,
            balanced = _balanced.value,
        )
        _teamResult.value = result
        return result
    }

    fun setTeamResult(result: TeamResult) {
        _teamResult.value = result
    }

    fun reshuffle(players: List<Player>) {
        generateTeams(players)
    }

    fun clearTeamResult() {
        _teamResult.value = null
    }

    private data class Options(
        val sport: Sport,
        val mode: TeamMode,
        val size: Int,
        val count: Int,
        val balanced: Boolean,
    )
}
