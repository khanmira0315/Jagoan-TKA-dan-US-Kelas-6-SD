package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProgress
import com.example.data.QuestionBank
import com.example.data.SubjectSummary
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ExamPill
import com.example.ui.components.StarRow
import com.example.ui.components.TactileButton
import com.example.ui.components.subjectIcon
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.subjectColor
import com.example.ui.theme.subjectDarkColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectMapScreen(
    bank: QuestionBank,
    progress: PlayerProgress,
    onPlaySubject: (SubjectSummary, String?) -> Unit,
    onBrowseBank: (SubjectSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf("Semua") }
    val filters = listOf("Semua", "TKA", "Ujian Sekolah")

    val filteredSubjects = remember(bank.subjects, filter) {
        when (filter) {
            "TKA" -> bank.subjects.filter { it.isTka }
            "Ujian Sekolah" -> bank.subjects.filter { !it.isTka }
            else -> bank.subjects
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Peta Level & Mapel",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Taklukkan 8 mata pelajaran kelas 6 SD/MI dan raih 3 bintang di setiap mapel!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        filters.forEach { label ->
                            FilterChip(
                                selected = filter == label,
                                onClick = { filter = label },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CobaltPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                                modifier = Modifier.testTag("map_filter_${label.lowercase().replace(" ", "_")}"),
                            )
                        }
                    }
                }
            }

            items(filteredSubjects, key = { it.name }) { subj ->
                val stats = progress.subjectStats[subj.name]
                val accent = subjectColor(subj.name)
                val darkAccent = subjectDarkColor(subj.name)
                val accuracy = stats?.bestAccuracy ?: 0

                ArcadeCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = accent.copy(alpha = 0.3f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = subjectIcon(subj.name),
                                contentDescription = subj.name,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = subj.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                ExamPill(
                                    label = if (subj.isTka) "TKA + US" else "US",
                                    containerColor = if (subj.isTka) CobaltPrimary.copy(alpha = 0.14f) else EmeraldWin.copy(alpha = 0.14f),
                                    contentColor = if (subj.isTka) CobaltPrimary else EmeraldWin,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${subj.uniqueCount} soal unik • ${stats?.sessionsPlayed ?: 0} sesi selesai",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StarRow(stars = stats?.stars ?: 0, starSize = 18.dp)
                    }

                    Spacer(Modifier.height(12.dp))

                    // Mastery bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Penguasaan terbaik",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "$accuracy%",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (accuracy / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = accent,
                        trackColor = accent.copy(alpha = 0.14f),
                        strokeCap = StrokeCap.Round,
                    )

                    Spacer(Modifier.height(12.dp))

                    // Topic chips (tap to drill specific materi!)
                    Text(
                        text = "Fokus Materi (${subj.materiList.size}):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        subj.materiList.take(5).forEach { materi ->
                            androidx.compose.material3.AssistChip(
                                onClick = { onPlaySubject(subj, materi) },
                                label = {
                                    Text(
                                        text = materi,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TactileButton(
                            text = "Mainkan",
                            icon = Icons.Rounded.PlayArrow,
                            containerColor = accent,
                            shadowColor = darkAccent,
                            height = 48.dp,
                            onClick = { onPlaySubject(subj, null) },
                            tag = "map_play_${subj.name.lowercase().replace(" ", "_")}",
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = { onBrowseBank(subj) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("map_bank_${subj.name.lowercase().replace(" ", "_")}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = "Bank Soal",
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Bank",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        }
    }
}
