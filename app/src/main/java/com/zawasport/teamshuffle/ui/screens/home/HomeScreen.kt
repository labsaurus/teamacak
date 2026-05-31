package com.zawasport.teamshuffle.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zawasport.teamshuffle.domain.model.Player
import com.zawasport.teamshuffle.domain.model.Sport
import com.zawasport.teamshuffle.domain.model.TeamMode
import com.zawasport.teamshuffle.ui.components.GradientButton
import com.zawasport.teamshuffle.ui.components.ScreenBackground
import com.zawasport.teamshuffle.ui.components.SportsGradientHeader
import com.zawasport.teamshuffle.ui.theme.BrandGradient
import com.zawasport.teamshuffle.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    players: List<Player>,
    onNavigateToPlayers: () -> Unit,
    onNavigateToTeamResult: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            SportsGradientHeader(
                title = "Team Shuffle",
                subtitle = "Split sports teams fairly & fast",
            )

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PlayerCountCard(
                    playerCount = uiState.playerCount,
                    onManagePlayers = onNavigateToPlayers,
                )

                SportSelectionSection(
                    selectedSport = uiState.selectedSport,
                    onSportSelected = viewModel::selectSport,
                )

                TeamModeSection(
                    mode = uiState.teamMode,
                    selectedSport = uiState.selectedSport,
                    customTeamSize = uiState.customTeamSize,
                    teamCount = uiState.teamCount,
                    onModeChange = viewModel::setTeamMode,
                    onCustomSizeChanged = viewModel::setCustomTeamSize,
                    onTeamCountChanged = viewModel::setTeamCount,
                )

                BalancedToggleCard(
                    balanced = uiState.balanced,
                    onToggle = viewModel::setBalanced,
                )

                AnimatedVisibility(
                    visible = uiState.canGenerate,
                    enter = fadeIn() + slideInVertically { it / 3 },
                ) {
                    GradientButton(
                        text = "Shuffle Teams Now",
                        icon = Icons.Default.Shuffle,
                        onClick = {
                            viewModel.generateTeams(players)
                            onNavigateToTeamResult()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (!uiState.canGenerate) {
                    OutlinedButton(
                        onClick = onNavigateToPlayers,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("  Add at least 2 players", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PlayerCountCard(
    playerCount: Int,
    onManagePlayers: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BrandGradient),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = playerCount.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Players Ready",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Manage your player list",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(
                onClick = onManagePlayers,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(36.dp),
            ) {
                Text("Manage", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SportSelectionSection(
    selectedSport: Sport,
    onSportSelected: (Sport) -> Unit,
) {
    Column {
        SectionTitle(icon = Icons.Default.Sports, title = "Select Sport")
        Spacer(modifier = Modifier.height(8.dp))
        Sport.entries.chunked(2).forEach { rowSports ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowSports.forEach { sport ->
                    SportCard(
                        sport = sport,
                        selected = selectedSport == sport,
                        onClick = { onSportSelected(sport) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowSports.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TeamModeSection(
    mode: TeamMode,
    selectedSport: Sport,
    customTeamSize: Int,
    teamCount: Int,
    onModeChange: (TeamMode) -> Unit,
    onCustomSizeChanged: (Int) -> Unit,
    onTeamCountChanged: (Int) -> Unit,
) {
    Column {
        SectionTitle(icon = Icons.Default.Tune, title = "Split Mode")
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options = listOf(
                "By Team Size" to TeamMode.BY_SIZE,
                "By Team Count" to TeamMode.BY_COUNT,
            )
            options.forEachIndexed { index, (label, value) ->
                SegmentedButton(
                    selected = mode == value,
                    onClick = { onModeChange(value) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                when (mode) {
                    TeamMode.BY_SIZE -> {
                        if (selectedSport == Sport.CUSTOM) {
                            Text(
                                text = "Players per team: $customTeamSize",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Slider(
                                value = customTeamSize.toFloat(),
                                onValueChange = { onCustomSizeChanged(it.toInt()) },
                                valueRange = 1f..20f,
                                steps = 18,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        } else {
                            Text(
                                text = "${selectedSport.playersPerTeam} players per team",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Leftover players become substitutes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    TeamMode.BY_COUNT -> {
                        Text(
                            text = "Number of teams: $teamCount",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Slider(
                            value = teamCount.toFloat(),
                            onValueChange = { onTeamCountChanged(it.toInt()) },
                            valueRange = 2f..12f,
                            steps = 9,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = "Players are split evenly across all teams",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BalancedToggleCard(
    balanced: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!balanced) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.Balance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Balanced Teams",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Even out team strength based on skill",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = balanced, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = "  $title",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SportCard(
    sport: Sport,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.01f else 1f,
        animationSpec = tween(150),
        label = "sport_scale",
    )
    val icon = sportIcon(sport)
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.surface,
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) BrandGradient
                        else SolidColor(MaterialTheme.colorScheme.surfaceVariant),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = sport.displayName,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Column {
                Text(
                    text = sport.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
                if (sport != Sport.CUSTOM) {
                    Text(
                        text = "${sport.playersPerTeam}/team",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun sportIcon(sport: Sport): ImageVector = when (sport) {
    Sport.FUTSAL, Sport.FOOTBALL -> Icons.Default.SportsSoccer
    Sport.VOLLEYBALL -> Icons.Default.SportsVolleyball
    Sport.BASKETBALL -> Icons.Default.SportsBasketball
    Sport.BADMINTON -> Icons.Default.SportsTennis
    Sport.CUSTOM -> Icons.Default.Tune
}
