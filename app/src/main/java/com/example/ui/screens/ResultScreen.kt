package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.QuizResult
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ExamPill
import com.example.ui.components.StarRow
import com.example.ui.components.TactileButton
import com.example.ui.components.formatDuration
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CoralDark
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.MarigoldGold
import kotlin.random.Random

@Composable
fun ResultScreen(
    result: QuizResult,
    onPlayAgain: () -> Unit,
    onRetryWrong: () -> Unit,
    onBackHome: () -> Unit,
) {
    BackHandler { onBackHome() }

    var reviewFilter by remember { mutableStateOf("Semua") }
    val showConfetti = result.accuracy >= 70
    val confettiAnim = remember { Animatable(0f) }

    LaunchedEffect(showConfetti) {
        if (showConfetti) {
            confettiAnim.animateTo(1f, animationSpec = tween(2200, easing = LinearEasing))
        }
    }

    val particles = remember {
        val colors = listOf(
            Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF2563EB),
            Color(0xFFF43F5E), Color(0xFFC026D3), Color(0xFF06B6D4),
        )
        List(38) { idx ->
            Triple(Random.nextFloat(), Random.nextFloat() * 0.4f, colors[idx % colors.size])
        }
    }

    val reviewItems = remember(result, reviewFilter) {
        result.session.questions.mapIndexedNotNull { idx, q ->
            val ans = result.session.answers[idx]
            val correct = ans?.isCorrect == true
            val match = when (reviewFilter) {
                "Benar" -> correct
                "Salah" -> !correct
                else -> true
            }
            if (match) Triple(idx + 1, q, ans) else null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                when {
                                    result.accuracy >= 80 -> listOf(Color(0xFF10B981), Color(0xFF047857))
                                    result.accuracy >= 50 -> listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                                    else -> listOf(Color(0xFFEA580C), Color(0xFFC2410C))
                                }
                            )
                        )
                        .padding(22.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (result.session.endedReason != null) {
                            ExamPill(
                                label = result.session.endedReason,
                                containerColor = Color.White.copy(alpha = 0.24f),
                                contentColor = Color.White,
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        StarRow(stars = result.stars, starSize = 36.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = when {
                                result.accuracy >= 90 -> "Luar Biasa! Jagoan!"
                                result.accuracy >= 70 -> "Kerja Bagus!"
                                result.accuracy >= 45 -> "Lumayan, Terus Latihan!"
                                else -> "Jangan Menyerah!"
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${result.session.config.mode.title} • ${result.session.titleLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ResultStatTile("Skor", "${result.accuracy}%", Modifier.weight(1f))
                            ResultStatTile("Benar", "${result.correct}/${result.total}", Modifier.weight(1f))
                            ResultStatTile("Waktu", formatDuration(result.session.elapsedSec), Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RewardChip(
                                icon = Icons.Rounded.AutoAwesome,
                                text = "+${result.xpEarned} XP",
                            )
                            RewardChip(
                                icon = Icons.Rounded.MonetizationOn,
                                text = "+${result.coinsEarned} Koin",
                            )
                        }
                    }
                }
            }

            if (result.leveledUp || result.isNewSprintBest || result.newlyUnlockedBadges.isNotEmpty()) {
                item {
                    ArcadeCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        borderColor = MarigoldGold.copy(alpha = 0.55f),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (result.leveledUp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFB45309))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Naik ke Level ${result.newLevel}!",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                            if (result.isNewSprintBest) {
                                Text(
                                    text = "Rekor baru Tantangan Kilat: ${result.correct} jawaban benar!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            result.newlyUnlockedBadges.forEach { badge ->
                                Text(
                                    text = "Lencana terbuka: ${badge.title} (+${badge.rewardCoins} Koin)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }
            }

            // Action CTAs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TactileButton(
                            text = "Main Lagi",
                            icon = Icons.Rounded.Replay,
                            containerColor = CobaltPrimary,
                            shadowColor = CobaltDark,
                            onClick = onPlayAgain,
                            tag = "result_play_again",
                            modifier = Modifier.weight(1f),
                        )
                        if (result.missedQuestions.isNotEmpty()) {
                            TactileButton(
                                text = "Ulangi Salah",
                                containerColor = CoralDanger,
                                shadowColor = CoralDark,
                                onClick = onRetryWrong,
                                tag = "result_retry_wrong",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onBackHome,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("result_home_button"),
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Kembali ke Beranda", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            // Review header & filter
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Pembahasan Jawaban",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua", "Salah", "Benar").forEach { label ->
                        FilterChip(
                            selected = reviewFilter == label,
                            onClick = { reviewFilter = label },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CobaltPrimary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            itemsIndexed(reviewItems, key = { _, triple -> "${triple.first}_${triple.second.id}" }) { _, (num, q, ans) ->
                val isCorrect = ans?.isCorrect == true
                ArcadeCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isCorrect) EmeraldWin.copy(alpha = 0.45f) else CoralDanger.copy(alpha = 0.45f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (isCorrect) EmeraldWin else CoralDanger,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Soal #$num • ${q.mataPelajaran}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = q.promptText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Jawabanmu: ${ans?.selectedKey ?: "-"} (${ans?.selectedKey?.let { q.pilihan[it] } ?: "Tidak dijawab"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCorrect) EmeraldWin else CoralDanger,
                    )
                    if (!isCorrect) {
                        Text(
                            text = "Jawaban benar: ${q.jawaban} (${q.pilihan[q.jawaban].orEmpty()})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldWin,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = q.pembahasan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Confetti burst overlay
        if (showConfetti && confettiAnim.value < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = confettiAnim.value
                particles.forEach { (xRatio, startY, color) ->
                    val x = xRatio * size.width
                    val y = (startY + p * 1.15f) * size.height
                    drawCircle(
                        color = color.copy(alpha = (1f - p).coerceIn(0f, 1f)),
                        radius = 8.dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
private fun RewardChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.22f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = Color.White)
    }
}
