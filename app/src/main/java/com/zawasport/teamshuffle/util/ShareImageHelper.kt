package com.zawasport.teamshuffle.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.zawasport.teamshuffle.domain.model.TeamResult
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a [TeamResult] into a clean, shareable PNG using the Android Canvas API
 * (works regardless of how many teams there are, unlike an on-screen capture).
 */
object ShareImageHelper {

    private const val WIDTH = 1080
    private const val MARGIN = 64f

    private val teamColors = listOf(
        Color.parseColor("#2979FF"),
        Color.parseColor("#00B85C"),
        Color.parseColor("#FF8A00"),
        Color.parseColor("#7B1FA2"),
        Color.parseColor("#E53935"),
        Color.parseColor("#00897B"),
        Color.parseColor("#5E35B1"),
        Color.parseColor("#558B2F"),
    )

    fun shareAsImage(context: Context, result: TeamResult) {
        val bitmap = render(result)
        val cacheDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val file = File(cacheDir, "team_shuffle_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Teams split with Team Shuffle 🏆")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share teams as image"))
    }

    private fun render(result: TeamResult): Bitmap {
        val height = computeHeight(result)
        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val bold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val regular = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#14201A"); textSize = 64f; typeface = bold
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6B7B74"); textSize = 38f; typeface = regular
        }
        val teamNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 48f; typeface = bold
        }
        val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 44f; typeface = bold; textAlign = Paint.Align.CENTER
        }
        val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 34f; typeface = regular; textAlign = Paint.Align.RIGHT
        }
        val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#14201A"); textSize = 42f; typeface = regular
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9AA8A1"); textSize = 32f; typeface = regular; textAlign = Paint.Align.CENTER
        }

        var y = MARGIN + 56f
        canvas.drawText("🏆 ${result.sport.displayName}", MARGIN, y, titlePaint)
        y += 56f
        val balancedSuffix = if (result.balanced) " • Balanced" else ""
        canvas.drawText("${result.teams.size} teams • ${result.allPlayers.size} players$balancedSuffix", MARGIN, y, subtitlePaint)
        y += 56f

        result.teams.forEachIndexed { index, team ->
            val color = teamColors[index % teamColors.size]
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            val headerRect = RectF(MARGIN, y, WIDTH - MARGIN, y + 88f)
            canvas.drawRoundRect(headerRect, 24f, 24f, headerPaint)

            // number circle
            val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.WHITE; alpha = 60 }
            canvas.drawCircle(MARGIN + 56f, y + 44f, 30f, circlePaint)
            canvas.drawText(team.number.toString(), MARGIN + 56f, y + 44f + 16f, numberPaint)

            canvas.drawText("Team ${team.number}", MARGIN + 112f, y + 44f + 16f, teamNamePaint)
            canvas.drawText("${team.players.size} players", WIDTH - MARGIN - 32f, y + 44f + 12f, countPaint)
            y += 88f + 20f

            team.players.forEachIndexed { pIndex, player ->
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
                canvas.drawCircle(MARGIN + 24f, y - 14f, 9f, dotPaint)
                canvas.drawText("${pIndex + 1}. $player", MARGIN + 56f, y, playerPaint)
                y += 56f
            }
            y += 28f
        }

        if (result.substitutes.isNotEmpty()) {
            val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FF8A00"); textSize = 44f; typeface = bold
            }
            canvas.drawText("Substitutes", MARGIN, y, subHeaderPaint)
            y += 60f
            result.substitutes.forEachIndexed { index, player ->
                canvas.drawText("${index + 1}. $player", MARGIN + 56f, y, playerPaint)
                y += 56f
            }
            y += 20f
        }

        canvas.drawText("Made with Team Shuffle", WIDTH / 2f, height - 48f, footerPaint)

        return bitmap
    }

    private fun computeHeight(result: TeamResult): Int {
        var h = MARGIN + 56f + 56f + 56f
        result.teams.forEach { team ->
            h += 88f + 20f
            h += team.players.size * 56f
            h += 28f
        }
        if (result.substitutes.isNotEmpty()) {
            h += 60f
            h += result.substitutes.size * 56f
            h += 20f
        }
        h += 96f
        return h.toInt()
    }
}
