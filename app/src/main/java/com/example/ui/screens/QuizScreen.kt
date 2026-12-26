package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Filter2
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameMode
import com.example.data.Question
import com.example.data.QuizSession
import com.example.ui.components.ArcadeCard
import com.example.ui.components.ExamPill
import com.example.ui.components.TactileButton
import com.example.ui.components.formatDuration
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CoralDark
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.difficultyColor
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    session: QuizSession,
    bookmarkedIds: Set<String>,
    hapticEnabled: Boolean,
    onSelectAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseExtraTime: () -> Unit,
    onUseHint: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onFinishExam: () -> Unit,
    onExit: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var showExitDialog by remember { mutableStateOf(false) }
    var showNavSheet by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    val question = session.currentQuestion ?: return
    val eliminated = session.eliminatedOptionsByIndex[session.currentIndex].orEmpty()
    val hintVisible = session.currentIndex in session.hintShownByIndex
    val selectedAnswer = session.currentAnswer
    val isBookmarked = question.id in bookmarkedIds

    val progressFraction by animateFloatAsState(
        targetValue = if (session.config.mode == GameMode.TANTANGAN_KILAT) {
            (session.timeRemainingSec.toFloat() / session.totalTimeSec.coerceAtLeast(1)).coerceIn(0f, 1f)
        } else {
            ((session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)).coerceIn(0f, 1f)
        },
        label = "quiz_progress",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top HUD bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = { showExitDialog = true },
                    modifier = Modifier.testTag("quiz_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Keluar kuis",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(CircleShape),
                    color = if (session.config.mode == GameMode.TANTANGAN_KILAT && session.timeRemainingSec <= 15) {
                        CoralDanger
                    } else {
                        subjectColor(question.mataPelajaran)
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )

                if (session.config.mode.isTimed) {
                    val urgent = session.timeRemainingSec <= 15
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (urgent) CoralDanger.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Sisa waktu",
                            tint = if (urgent) CoralDanger else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatDuration(session.timeRemainingSec),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (urgent) CoralDanger else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                } else {
                    Text(
                        text = "${session.currentIndex + 1}/${session.questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Game stats & hearts strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExamPill(
                        label = if (session.config.mode == GameMode.TANTANGAN_KILAT) {
                            "Benar: ${session.correctCount}"
                        } else {
                            "Soal ${session.currentIndex + 1}/${session.questions.size}"
                        },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    if (session.config.mode.instantFeedback && session.combo >= 2) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFFFEDD5))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Combo",
                                tint = Color(0xFFEA580C),
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Combo x${session.combo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9A3412),
                            )
                        }
                    }
                }

                if (session.config.mode.hasHearts) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= session.heartsRemaining) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Nyawa",
                                tint = if (i <= session.heartsRemaining) CoralDanger else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                } else if (session.config.mode == GameMode.SIMULASI_US) {
                    OutlinedButton(
                        onClick = { showNavSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("exam_nav_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = "Daftar nomor soal",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${session.answeredCount}/${session.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                } else {
                    Text(
                        text = "${session.score} poin",
                        style = MaterialTheme.typography.titleSmall,
                        color = CobaltPrimary,
                    )
                }
            }
        }

        // Scrollable Question & Options Body
        AnimatedContent(
            targetState = session.currentIndex to question.id,
            transitionSpec = {
                (fadeIn() + scaleIn(initialScale = 0.96f, animationSpec = spring(dampingRatio = 0.8f)))
                    .togetherWith(fadeOut())
            },
            label = "question_transition",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp),
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Question Card
                ArcadeCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = subjectColor(question.mataPelajaran).copy(alpha = 0.35f),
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
                                label = question.mataPelajaran,
                                containerColor = subjectColor(question.mataPelajaran).copy(alpha = 0.14f),
                                contentColor = subjectColor(question.mataPelajaran),
                            )
                            ExamPill(
                                label = question.tingkatKesulitan,
                                containerColor = difficultyColor(question.tingkatKesulitan).copy(alpha = 0.14f),
                                contentColor = difficultyColor(question.tingkatKesulitan),
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(question.id) },
                            modifier = Modifier.testTag("bookmark_button"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Hapus simpanan" else "Simpan soal",
                                tint = if (isBookmarked) MarigoldGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (question.introText != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = question.introText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (question.passageText != null) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = question.passageText,
                                style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Normal),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = question.promptText,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    AnimatedVisibility(visible = hintVisible) {
                        Row(
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "Petunjuk",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Topik: ${question.materi} • Jenis: ${question.jenisSoal}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }

                // Power-Ups row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PowerUpChip(
                        icon = Icons.Rounded.Filter2,
                        label = "50:50 (${session.fiftyFiftyLeft})",
                        enabled = session.fiftyFiftyLeft > 0 && !session.showFeedback && eliminated.isEmpty(),
                        tag = "powerup_5050",
                        onClick = onUseFiftyFifty,
                        modifier = Modifier.weight(1f),
                    )
                    if (session.config.mode.isTimed) {
                        PowerUpChip(
                            icon = Icons.Rounded.MoreTime,
                            label = "+15d (${session.extraTimeLeft})",
                            enabled = session.extraTimeLeft > 0,
                            tag = "powerup_time",
                            onClick = onUseExtraTime,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (session.config.mode != GameMode.SIMULASI_US) {
                        PowerUpChip(
                            icon = Icons.Rounded.Lightbulb,
                            label = "Hint (${session.hintLeft})",
                            enabled = session.hintLeft > 0 && !session.showFeedback && !hintVisible,
                            tag = "powerup_hint",
                            onClick = onUseHint,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Answer Options A, B, C, D
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.orderedOptions.forEach { (key, text) ->
                        val isEliminated = key in eliminated
                        val isSelected = selectedAnswer?.selectedKey == key
                        val isCorrectOption = key == question.jawaban
                        val showState = session.config.mode.instantFeedback && session.showFeedback

                        OptionButton(
                            optionKey = key,
                            text = text,
                            isEliminated = isEliminated,
                            isSelected = isSelected,
                            isCorrectOption = isCorrectOption,
                            showFeedback = showState,
                            isExamMode = !session.config.mode.instantFeedback,
                            onClick = {
                                if (!isEliminated) {
                                    if (hapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSelectAnswer(key)
                                }
                            },
                        )
                    }
                }

                // Instant Feedback & Sanitized Pembahasan Card
                AnimatedVisibility(
                    visible = session.config.mode.instantFeedback && session.showFeedback,
                    enter = fadeIn() + slideInVertically { it / 3 },
                ) {
                    val correct = session.lastFeedbackCorrect == true
                    FeedbackCard(
                        isCorrect = correct,
                        question = question,
                        combo = session.combo,
                        endedReason = session.endedReason,
                    )
                }

                Spacer(Modifier.height(8.dp))
            }
        }

        // Bottom action bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                if (session.config.mode == GameMode.SIMULASI_US) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPrevious,
                            enabled = session.currentIndex > 0,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("exam_prev_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Sebelumnya")
                        }
                        if (session.isLastQuestion) {
                            TactileButton(
                                text = "Kumpulkan (${session.answeredCount}/${session.questions.size})",
                                containerColor = EmeraldWin,
                                shadowColor = EmeraldDark,
                                tag = "exam_submit_button",
                                onClick = { showFinishDialog = true },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            TactileButton(
                                text = "Soal Berikutnya",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                containerColor = CobaltPrimary,
                                shadowColor = CobaltDark,
                                tag = "exam_next_button",
                                onClick = onNext,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else if (session.showFeedback) {
                    val finishing = session.endedReason != null || session.isLastQuestion
                    TactileButton(
                        text = if (finishing) "Lihat Hasil" else "Lanjut",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        containerColor = if (session.lastFeedbackCorrect == true) EmeraldWin else CobaltPrimary,
                        shadowColor = if (session.lastFeedbackCorrect == true) EmeraldDark else CobaltDark,
                        tag = "quiz_next_button",
                        onClick = onNext,
                    )
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Keluar dari Kuis?") },
            text = { Text("Progres sesi ini tidak akan disimpan jika kamu keluar sekarang.") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onExit()
                }) { Text("Keluar", color = CoralDanger) }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Lanjut Main") }
            },
        )
    }

    if (showFinishDialog) {
        val unanswered = session.questions.size - session.answeredCount
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Kumpulkan Jawaban?") },
            text = {
                Text(
                    if (unanswered > 0) {
                        "Masih ada $unanswered soal yang belum dijawab. Yakin ingin mengumpulkan sekarang?"
                    } else {
                        "Semua soal sudah terjawab! Siap melihat nilaimu?"
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showFinishDialog = false
                    onFinishExam()
                }) { Text("Kumpulkan") }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Cek Lagi") }
            },
        )
    }

    if (showNavSheet) {
        ModalBottomSheet(onDismissRequest = { showNavSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            ) {
                Text(
                    text = "Navigasi Nomor Soal",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    session.questions.indices.forEach { idx ->
                        val answered = session.answers.containsKey(idx)
                        val current = idx == session.currentIndex
                        val bg = when {
                            current -> CobaltPrimary
                            answered -> EmeraldWin.copy(alpha = 0.2f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = when {
                            current -> Color.White
                            answered -> EmeraldDark
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onJumpTo(idx)
                                    showNavSheet = false
                                },
                            color = bg,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = fg,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                TactileButton(
                    text = "Kumpulkan Ujian",
                    containerColor = EmeraldWin,
                    shadowColor = EmeraldDark,
                    onClick = {
                        showNavSheet = false
                        showFinishDialog = true
                    },
                )
            }
        }
    }
}

@Composable
private fun PowerUpChip(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.45f)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = CobaltPrimary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun OptionButton(
    optionKey: String,
    text: String,
    isEliminated: Boolean,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    showFeedback: Boolean,
    isExamMode: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = when {
        showFeedback && isCorrectOption -> EmeraldWin.copy(alpha = 0.16f)
        showFeedback && isSelected && !isCorrectOption -> CoralDanger.copy(alpha = 0.16f)
        isExamMode && isSelected -> CobaltPrimary.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        showFeedback && isCorrectOption -> EmeraldWin
        showFeedback && isSelected && !isCorrectOption -> CoralDanger
        isExamMode && isSelected -> CobaltPrimary
        else -> MaterialTheme.colorScheme.outline
    }
    val badgeBg = when {
        showFeedback && isCorrectOption -> EmeraldWin
        showFeedback && isSelected && !isCorrectOption -> CoralDanger
        isExamMode && isSelected -> CobaltPrimary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = when {
        (showFeedback && (isCorrectOption || isSelected)) || (isExamMode && isSelected) -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isEliminated) 0.35f else 1f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = !isEliminated && !showFeedback, onClick = onClick)
            .testTag("option_$optionKey"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (borderColor != MaterialTheme.colorScheme.outline) 2.5.dp else 1.5.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = optionKey,
                    style = MaterialTheme.typography.titleSmall,
                    color = badgeFg,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (showFeedback && isCorrectOption) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Benar",
                    tint = EmeraldWin,
                    modifier = Modifier.size(22.dp),
                )
            } else if (showFeedback && isSelected && !isCorrectOption) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "Salah",
                    tint = CoralDanger,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedbackCard(
    isCorrect: Boolean,
    question: Question,
    combo: Int,
    endedReason: String?,
) {
    val bg = if (isCorrect) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
    val fg = if (isCorrect) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
    val accent = if (isCorrect) EmeraldDark else CoralDark

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.4f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = when {
                        isCorrect && combo >= 3 -> "Mantap! Combo x$combo!"
                        isCorrect -> "Hebat! Jawabanmu Benar"
                        endedReason != null -> "$endedReason Jawaban: ${question.jawaban}"
                        else -> "Kurang Tepat • Jawaban: ${question.jawaban}"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = fg,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = question.pembahasan,
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.92f),
            )
        }
    }
}
