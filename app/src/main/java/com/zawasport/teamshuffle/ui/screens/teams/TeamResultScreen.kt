package com.zawasport.teamshuffle.ui.screens.teams

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zawasport.teamshuffle.domain.model.Player
import com.zawasport.teamshuffle.domain.model.Sport
import com.zawasport.teamshuffle.domain.model.TeamResult
import com.zawasport.teamshuffle.ui.components.GradientButton
import com.zawasport.teamshuffle.ui.components.ScreenBackground
import com.zawasport.teamshuffle.ui.components.SportsGradientHeader
import com.zawasport.teamshuffle.ui.components.SubstitutesCard
import com.zawasport.teamshuffle.ui.components.TeamCard
import com.zawasport.teamshuffle.ui.viewmodel.HistoryViewModel
import com.zawasport.teamshuffle.ui.viewmodel.HomeViewModel
import com.zawasport.teamshuffle.util.ShareImageHelper
import com.zawasport.teamshuffle.util.TeamFormatter
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector


@Composable
fun TeamResultScreen(
    players: List<Player>,
    onNavigateBack: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
    historyViewModel: HistoryViewModel = hiltViewModel(),
) {
    val teamResult by homeViewModel.teamResult.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var shuffleKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (teamResult == null) {
            onNavigateBack()
        }
    }

    val result = teamResult ?: return

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SportsGradientHeader(
                title = result.sport.displayName,
                subtitle = "${result.teams.size} teams • ${result.teamSize} players/team",
                icon = sportIcon(result.sport),
                badge = result.sport.emoji,
            )

            ActionButtonsRow(
                onReshuffle = {
                    homeViewModel.reshuffle(players)
                    shuffleKey++
                },
                onCopy = {
                    copyToClipboard(context, result)
                    Toast.makeText(context, "Teams copied to clipboard!", Toast.LENGTH_SHORT).show()
                },
                onShare = { shareTeams(context, result) },
                onShareImage = {
                    runCatching { ShareImageHelper.shareAsImage(context, result) }
                        .onFailure {
                            Toast.makeText(context, "Failed to create image", Toast.LENGTH_SHORT).show()
                        }
                },
                onSave = {
                    historyViewModel.saveSession(result) {
                        Toast.makeText(context, "Session saved!", Toast.LENGTH_SHORT).show()
                    }
                },
            )

            LazyColumn(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(result.teams, key = { _, team -> "${shuffleKey}_${team.number}" }) { index, team ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(300, delayMillis = index * 80)) +
                            slideInVertically(tween(300, delayMillis = index * 80)) { it / 3 },
                    ) {
                        TeamCard(team = team, showSkill = result.balanced)
                    }
                }

                if (result.substitutes.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        SubstitutesCard(substitutes = result.substitutes)
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun ActionButtonsRow(
    onReshuffle: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onShareImage: () -> Unit,
    onSave: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
        GradientButton(
            text = "Reshuffle",
            icon = Icons.Default.Shuffle,
            onClick = onReshuffle,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ActionButton(Icons.Default.ContentCopy, "Copy", onCopy, Modifier.weight(1f))
            ActionButton(Icons.Default.Share, "Text", onShare, Modifier.weight(1f))
            ActionButton(Icons.Default.Image, "Image", onShareImage, Modifier.weight(1f))
            ActionButton(Icons.Default.Save, "Save", onSave, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(10.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
    ) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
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

private fun copyToClipboard(context: Context, result: TeamResult) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Team Shuffle", TeamFormatter.format(result))
    clipboard.setPrimaryClip(clip)
}

private fun shareTeams(context: Context, result: TeamResult) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Team Shuffle - ${result.sport.displayName}")
        putExtra(Intent.EXTRA_TEXT, TeamFormatter.format(result))
    }
    context.startActivity(Intent.createChooser(intent, "Share Teams"))
}
