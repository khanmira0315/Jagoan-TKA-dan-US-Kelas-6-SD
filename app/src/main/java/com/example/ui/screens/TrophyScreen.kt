package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BadgeId
import com.example.data.PlayerProgress
import com.example.data.QuestionBank
import com.example.data.SessionRecord
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ExamPill
import com.example.ui.components.formatDuration
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.subjectColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrophyScreen(
    bank: QuestionBank,
    progress: PlayerProgress,
    modifier: Modifier = Modifier,
) {
    val totalStarsEarned = bank.subjects.sumOf { progress.subjectStats[it.name]?.stars ?: 0 }
    val maxStars = bank.subjects.size * 3

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Ruang Prestasi",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Pantau perkembangan belajarmu dan koleksi semua lencana!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                            )
                        )
                        .padding(18.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Piala",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = progress.rankTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Level ${progress.level} • ${progress.xp} Total XP",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f),
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TrophyStatBox(
                                value = "$totalStarsEarned/$maxStars",
                                label = "Bintang",
                                modifier = Modifier.weight(1f),
                            )
                            TrophyStatBox(
                                value = "${progress.totalAnswered}",
                                label = "Soal Dijawab",
                                modifier = Modifier.weight(1f),
                            )
                            TrophyStatBox(
                                value = "${progress.overallAccuracy}%",
                                label = "Akurasi",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Badges Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Lencana Juara",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    ExamPill(
                        label = "${progress.unlockedBadges.size}/${BadgeId.entries.size}",
                        containerColor = MarigoldGold.copy(alpha = 0.2f),
                        contentColor = Color(0xFFB45309),
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BadgeId.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { badge ->
                                val unlocked = badge.name in progress.unlockedBadges
                                BadgeCard(
                                    badge = badge,
                                    unlocked = unlocked,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Per-subject mastery breakdown
            item {
                Text(
                    text = "Grafik Penguasaan Mapel",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                ArcadeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        bank.subjects.forEach { subj ->
                            val stats = progress.subjectStats[subj.name]
                            val acc = stats?.accuracy ?: 0
                            val accent = subjectColor(subj.name)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = subj.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if ((stats?.answered ?: 0) > 0) "$acc% (${stats!!.correct}/${stats.answered})" else "Belum dimainkan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if ((stats?.answered ?: 0) > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { (acc / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = accent,
                                    trackColor = accent.copy(alpha = 0.14f),
                                    strokeCap = StrokeCap.Round,
                                )
                            }
                        }
                    }
                }
            }

            // Recent History
            item {
                Text(
                    text = "Riwayat Sesi Terakhir",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (progress.history.isEmpty()) {
                item {
                    ArcadeCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Belum ada riwayat sesi",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Ayo mainkan kuis pertamamu dari tab Beranda!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(progress.history.take(10), key = { it.id }) { record ->
                    HistoryRow(record)
                }
            }
        }
    }
}

@Composable
private fun TrophyStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.22f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
        )
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeId,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector = when (badge) {
        BadgeId.FIRST_STEP -> Icons.Rounded.Star
        BadgeId.COMBO_5 -> Icons.Rounded.LocalFireDepartment
        BadgeId.BAHASA_PRO -> Icons.Rounded.MilitaryTech
        BadgeId.MATH_PRO -> Icons.Rounded.WorkspacePremium
        BadgeId.US_HERO -> Icons.Rounded.School
        BadgeId.SPRINT_STAR -> Icons.Rounded.Bolt
        BadgeId.PERFECT_SCORE -> Icons.Rounded.CheckCircle
        BadgeId.ALL_SUBJECTS -> Icons.Rounded.EmojiEvents
    }
    ArcadeCard(
        modifier = modifier.alpha(if (unlocked) 1f else 0.6f),
        containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
        borderColor = if (unlocked) MarigoldGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) MarigoldGold.copy(alpha = 0.18f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (unlocked) icon else Icons.Rounded.Lock,
                    contentDescription = badge.title,
                    tint = if (unlocked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun HistoryRow(record: SessionRecord) {
    val dateText = remember(record.timestampMillis) {
        SimpleDateFormat("dd MMM • HH:mm", Locale.forLanguageTag("id-ID"))
            .format(Date(record.timestampMillis))
    }
    val accColor = when {
        record.accuracy >= 80 -> EmeraldWin
        record.accuracy >= 50 -> MarigoldGold
        else -> CoralDanger
    }

    ArcadeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${record.accuracy}%",
                    style = MaterialTheme.typography.titleSmall,
                    color = accColor,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.subjectLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${record.modeName} • ${record.correct}/${record.total} benar • ${formatDuration(record.durationSec)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
            ExamPill(
                label = "+${record.xpEarned} XP",
                containerColor = CobaltPrimary.copy(alpha = 0.12f),
                contentColor = CobaltPrimary,
            )
        }
    }
}
