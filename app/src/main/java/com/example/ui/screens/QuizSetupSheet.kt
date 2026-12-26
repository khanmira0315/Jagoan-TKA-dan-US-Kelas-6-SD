package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.GameMode
import com.example.data.QuestionBank
import com.example.data.QuizConfig
import com.example.ui.components.TactileButton
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizSetupSheet(
    bank: QuestionBank,
    mode: GameMode,
    initialSubject: String? = null,
    initialMateri: String? = null,
    onDismiss: () -> Unit,
    onStart: (QuizConfig) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val availableSubjects = remember(bank, mode) {
        when (mode) {
            GameMode.ARENA_TKA -> listOf("Campuran TKA") + bank.subjects.filter { it.isTka }.map { it.name }
            else -> listOf("Semua Mapel") + bank.subjects.map { it.name }
        }
    }

    var selectedSubjectLabel by remember(mode, initialSubject) {
        mutableStateOf(
            when {
                initialSubject != null && initialSubject in availableSubjects -> initialSubject
                else -> availableSubjects.first()
            }
        )
    }
    var selectedDifficulty by remember { mutableStateOf("Semua") }
    var selectedCount by remember(mode) {
        mutableIntStateOf(
            when (mode) {
                GameMode.SIMULASI_US -> 20
                GameMode.TANTANGAN_KILAT -> 40
                else -> 10
            }
        )
    }

    val difficulties = listOf("Semua", "Mudah", "Sedang", "Sulit")
    val counts = if (mode == GameMode.TANTANGAN_KILAT) listOf(60) else listOf(5, 10, 20, 40)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (initialMateri != null) {
                        "Fokus materi: $initialMateri"
                    } else {
                        mode.subtitle
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (initialMateri == null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pilih Mata Pelajaran",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        availableSubjects.forEach { label ->
                            FilterChip(
                                selected = selectedSubjectLabel == label,
                                onClick = { selectedSubjectLabel = label },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CobaltPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tingkat Kesulitan",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    difficulties.forEach { diff ->
                        FilterChip(
                            selected = selectedDifficulty == diff,
                            onClick = { selectedDifficulty = diff },
                            label = { Text(diff) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CobaltPrimary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            if (mode != GameMode.TANTANGAN_KILAT) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Jumlah Soal",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        counts.forEach { count ->
                            FilterChip(
                                selected = selectedCount == count,
                                onClick = { selectedCount = count },
                                label = { Text("$count Soal") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CobaltPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            TactileButton(
                text = "Mulai Main!",
                icon = Icons.Rounded.PlayArrow,
                containerColor = CobaltPrimary,
                shadowColor = CobaltDark,
                tag = "setup_start_button",
                onClick = {
                    val subjectFilter = when {
                        selectedSubjectLabel == "Campuran TKA" || selectedSubjectLabel == "Semua Mapel" -> null
                        else -> selectedSubjectLabel
                    }
                    onStart(
                        QuizConfig(
                            mode = mode,
                            subjectFilter = subjectFilter,
                            materiFilter = initialMateri,
                            difficultyFilter = if (selectedDifficulty == "Semua") null else selectedDifficulty,
                            questionCount = selectedCount,
                        )
                    )
                },
            )
        }
    }
}
