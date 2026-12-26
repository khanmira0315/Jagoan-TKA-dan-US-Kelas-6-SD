package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameMode
import com.example.data.PlayerProgress
import com.example.data.QuestionBank
import com.example.data.SubjectSummary
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ExamPill
import com.example.ui.components.StarRow
import com.example.ui.components.subjectIcon
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.subjectColor

@Composable
fun HomeScreen(
    bank: QuestionBank,
    progress: PlayerProgress,
    onSelectMode: (GameMode) -> Unit,
    onQuickPlaySubject: (SubjectSummary) -> Unit,
    onRetryMissed: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTkaInfo by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                HeroPlayerHeader(
                    progress = progress,
                    totalQuestions = bank.totalSoal,
                    onOpenSettings = onOpenSettings,
                )
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showTkaInfo = !showTkaInfo }
                        .testTag("tka_info_banner"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Info TKA",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "TKA mengukur Bahasa Indonesia & Matematika",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        AnimatedVisibility(visible = showTkaInfo) {
                            Text(
                                text = bank.catatanTka,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            }

            // Retry missed questions CTA when available
            if (progress.missedIds.isNotEmpty()) {
                item {
                    ArcadeCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                        borderColor = CoralDanger.copy(alpha = 0.35f),
                        onClick = onRetryMissed,
                        modifier = Modifier.testTag("retry_missed_card"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CoralDanger),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = "Ulangi soal salah",
                                    tint = Color.White,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ulangi Soal Salah",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Text(
                                    text = "${progress.missedIds.size} soal siap ditaklukkan lagi!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Mulai",
                                tint = CoralDanger,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Pilih Mode Game",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ModeTile(
                            mode = GameMode.ARENA_TKA,
                            icon = Icons.Rounded.EmojiEvents,
                            startColor = Color(0xFF2563EB),
                            endColor = Color(0xFF1E40AF),
                            tag = "mode_arena_tka",
                            onClick = { onSelectMode(GameMode.ARENA_TKA) },
                            modifier = Modifier.weight(1f),
                        )
                        ModeTile(
                            mode = GameMode.SIMULASI_US,
                            icon = Icons.Rounded.School,
                            startColor = Color(0xFFEA580C),
                            endColor = Color(0xFFC2410C),
                            tag = "mode_simulasi_us",
                            onClick = { onSelectMode(GameMode.SIMULASI_US) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ModeTile(
                            mode = GameMode.TANTANGAN_KILAT,
                            icon = Icons.Rounded.Bolt,
                            startColor = Color(0xFFE11D48),
                            endColor = Color(0xFF9F1239),
                            badgeText = if (progress.bestSprintScore > 0) "Rekor ${progress.bestSprintScore}" else null,
                            tag = "mode_tantangan_kilat",
                            onClick = { onSelectMode(GameMode.TANTANGAN_KILAT) },
                            modifier = Modifier.weight(1f),
                        )
                        ModeTile(
                            mode = GameMode.LATIHAN_SANTAI,
                            icon = Icons.Rounded.Spa,
                            startColor = Color(0xFF059669),
                            endColor = Color(0xFF047857),
                            tag = "mode_latihan_santai",
                            onClick = { onSelectMode(GameMode.LATIHAN_SANTAI) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Main Cepat per Mapel",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    ExamPill(
                        label = "${bank.subjects.size} Mapel",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            items(bank.subjects, key = { it.name }) { subj ->
                val stats = progress.subjectStats[subj.name]
                SubjectQuickCard(
                    subject = subj,
                    stars = stats?.stars ?: 0,
                    bestAccuracy = stats?.bestAccuracy ?: 0,
                    onClick = { onQuickPlaySubject(subj) },
                )
            }
        }
    }
}

@Composable
private fun HeroPlayerHeader(
    progress: PlayerProgress,
    totalQuestions: Int,
    onOpenSettings: () -> Unit,
) {
    val xpFraction by animateFloatAsState(
        targetValue = (progress.xpInCurrentLevel.toFloat() / progress.xpForNextLevel).coerceIn(0f, 1f),
        label = "xp_progress",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8), Color(0xFF312E81))
                )
            ),
    ) {
        // Decorative sunlit geometric circles
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.height * 0.65f,
                center = Offset(size.width * 0.92f, size.height * 0.12f),
            )
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                radius = size.height * 0.35f,
                center = Offset(size.width * 0.08f, size.height * 0.95f),
            )
        }

        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MarigoldGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Kelas 6 SD/MI • $totalQuestions Soal",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Jagoan TKA & US",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    Text(
                        text = "Lv. ${progress.level} • ${progress.rankTitle}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFFEF3C7),
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Pengaturan",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // XP Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "XP Level ${progress.level}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    text = "${progress.xpInCurrentLevel} / ${progress.xpForNextLevel} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFDE68A),
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { xpFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = MarigoldGold,
                trackColor = Color.White.copy(alpha = 0.22f),
                strokeCap = StrokeCap.Round,
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniStatChip(
                    icon = Icons.Rounded.MonetizationOn,
                    value = "${progress.coins}",
                    label = "Koin",
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.weight(1f),
                )
                MiniStatChip(
                    icon = Icons.Rounded.LocalFireDepartment,
                    value = "${progress.bestStreak}",
                    label = "Combo",
                    tint = Color(0xFFFB7185),
                    modifier = Modifier.weight(1f),
                )
                MiniStatChip(
                    icon = Icons.Rounded.MenuBook,
                    value = "${progress.overallAccuracy}%",
                    label = "Akurasi",
                    tint = Color(0xFF34D399),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MiniStatChip(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
            )
        }
    }
}

@Composable
private fun ModeTile(
    mode: GameMode,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    tag: String,
    onClick: () -> Unit,
    badgeText: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = size.width * 0.4f,
                center = Offset(size.width * 0.9f, size.height * 0.15f),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (badgeText != null) {
                    ExamPill(
                        label = badgeText,
                        containerColor = Color.White.copy(alpha = 0.24f),
                        contentColor = Color.White,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = mode.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SubjectQuickCard(
    subject: SubjectSummary,
    stars: Int,
    bestAccuracy: Int,
    onClick: () -> Unit,
) {
    val accent = subjectColor(subject.name)
    ArcadeCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.name.lowercase().replace(" ", "_")}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subjectIcon(subject.name),
                    contentDescription = subject.name,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (subject.isTka) {
                        ExamPill(
                            label = "TKA",
                            containerColor = CobaltPrimary.copy(alpha = 0.14f),
                            contentColor = CobaltPrimary,
                        )
                    } else {
                        ExamPill(
                            label = "US",
                            containerColor = EmeraldWin.copy(alpha = 0.14f),
                            contentColor = EmeraldWin,
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (subject.uniqueCount == subject.totalInBank) {
                        "${subject.uniqueCount} soal • ${subject.materiList.size} materi"
                    } else {
                        "${subject.uniqueCount} soal unik (${subject.totalInBank} bank) • ${subject.materiList.size} materi"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                StarRow(stars = stars, starSize = 15.dp)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (bestAccuracy > 0) "Terbaik $bestAccuracy%" else "Mulai",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (bestAccuracy > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
