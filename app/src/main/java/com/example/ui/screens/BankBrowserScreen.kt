package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Question
import com.example.data.SubjectSummary
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ExamPill
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.difficultyColor
import com.example.ui.theme.subjectColor

@Composable
fun BankBrowserScreen(
    subject: SubjectSummary,
    questions: List<Question>,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var query by remember { mutableStateOf("") }
    var diffFilter by remember { mutableStateOf("Semua") }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var expandedIds by remember { mutableStateOf(setOf<String>()) }

    val filtered = remember(questions, query, diffFilter, onlyBookmarked, bookmarkedIds) {
        questions.filter { q ->
            val matchQuery = query.isBlank() ||
                q.rawSoal.contains(query, ignoreCase = true) ||
                q.materi.contains(query, ignoreCase = true)
            val matchDiff = diffFilter == "Semua" ||
                q.tingkatKesulitan.equals(diffFilter, ignoreCase = true)
            val matchBookmark = !onlyBookmarked || q.id in bookmarkedIds
            matchQuery && matchDiff && matchBookmark
        }
    }

    val accent = subjectColor(subject.name)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("bank_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bank Soal • ${subject.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${filtered.size} soal unik ditampilkan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari kata kunci atau materi...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .testTag("bank_search_input"),
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Semua", "Mudah", "Sedang", "Sulit").forEach { d ->
                    FilterChip(
                        selected = diffFilter == d,
                        onClick = { diffFilter = d },
                        label = { Text(d) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
                FilterChip(
                    selected = onlyBookmarked,
                    onClick = { onlyBookmarked = !onlyBookmarked },
                    leadingIcon = {
                        Icon(
                            imageVector = if (onlyBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("Tersimpan") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MarigoldGold,
                        selectedLabelColor = Color(0xFF3E2200),
                    ),
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Tidak ada soal yang cocok dengan filter ini.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { q ->
                    val expanded = q.id in expandedIds
                    val bookmarked = q.id in bookmarkedIds

                    ArcadeCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (expanded) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                ExamPill(
                                    label = "#${q.nomor} • ${q.materi}",
                                    containerColor = accent.copy(alpha = 0.14f),
                                    contentColor = accent,
                                )
                                ExamPill(
                                    label = q.tingkatKesulitan,
                                    containerColor = difficultyColor(q.tingkatKesulitan).copy(alpha = 0.14f),
                                    contentColor = difficultyColor(q.tingkatKesulitan),
                                )
                            }
                            IconButton(onClick = { onToggleBookmark(q.id) }) {
                                Icon(
                                    imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (bookmarked) "Hapus simpanan" else "Simpan soal",
                                    tint = if (bookmarked) MarigoldGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (q.passageText != null) {
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(10.dp),
                            ) {
                                Text(
                                    text = q.passageText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = q.promptText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Spacer(Modifier.height(8.dp))
                        q.orderedOptions.forEach { (k, v) ->
                            val isAnswer = expanded && k == q.jawaban
                            Text(
                                text = "$k. $v",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isAnswer) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isAnswer) EmeraldWin else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }

                        TextButton(
                            onClick = {
                                expandedIds = if (expanded) expandedIds - q.id else expandedIds + q.id
                            },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(
                                text = if (expanded) "Sembunyikan Kunci" else "Lihat Kunci & Bahas",
                                color = CobaltPrimary,
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = CobaltPrimary,
                            )
                        }

                        AnimatedVisibility(visible = expanded) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                                    .padding(10.dp),
                            ) {
                                Column {
                                    Text(
                                        text = "Kunci Jawaban: ${q.jawaban}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = q.pembahasan,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
