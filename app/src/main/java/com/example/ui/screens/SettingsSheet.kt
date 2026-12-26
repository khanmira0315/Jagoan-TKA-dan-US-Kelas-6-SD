package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProgress
import com.example.data.QuestionBank
import com.example.data.ThemeMode
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralDanger

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    bank: QuestionBank,
    progress: PlayerProgress,
    onToggleSound: () -> Unit,
    onToggleHaptic: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = CobaltPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Efek Suara", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Nada saat benar, salah, & combo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(
                    checked = progress.soundEnabled,
                    onCheckedChange = { onToggleSound() },
                    modifier = Modifier.testTag("toggle_sound"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Vibration, contentDescription = null, tint = CobaltPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Getaran", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Umpan balik sentuh saat memilih jawaban",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(
                    checked = progress.hapticEnabled,
                    onCheckedChange = { onToggleHaptic() },
                    modifier = Modifier.testTag("toggle_haptic"),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tampilan Tema", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = progress.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CobaltPrimary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(bank.judul, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = bank.kurikulumAcuan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = bank.catatanTka,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedButton(
                onClick = { confirmReset = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_progress_button"),
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CoralDanger)
                Spacer(Modifier.width(8.dp))
                Text("Reset Semua Progres", color = CoralDanger)
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Semua Progres?") },
            text = { Text("XP, level, koin, lencana, dan riwayat kuis akan dihapus dari perangkat ini.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetProgress()
                    onDismiss()
                }) { Text("Reset", color = CoralDanger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Batal") }
            },
        )
    }
}
