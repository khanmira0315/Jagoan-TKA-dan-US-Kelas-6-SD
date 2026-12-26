package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.data.BankUiState
import com.example.data.GameMode
import com.example.data.QuizConfig
import com.example.data.SubjectSummary
import com.example.data.ThemeMode
import com.example.ui.GameViewModel
import com.example.ui.screens.BankBrowserScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.QuizSetupSheet
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.SubjectMapScreen
import com.example.ui.screens.TrophyScreen
import com.example.ui.theme.JagoanTkaTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val progress by viewModel.progress.collectAsStateWithLifecycle()
            val darkTheme = when (progress.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            JagoanTkaTheme(darkTheme = darkTheme) {
                JagoanTkaApp(viewModel = viewModel)
            }
        }
    }
}

private data class SetupRequest(
    val mode: GameMode,
    val subject: String? = null,
    val materi: String? = null,
)

@Composable
private fun JagoanTkaApp(viewModel: GameViewModel) {
    val bankState by viewModel.bankState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val lastResult by viewModel.lastResult.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var setupRequest by remember { mutableStateOf<SetupRequest?>(null) }
    var browsingSubject by remember { mutableStateOf<SubjectSummary?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    when (val state = bankState) {
        BankUiState.Loading -> {
            Scaffold(modifier = Modifier.fillMaxSize()) { inner ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(inner),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Menyiapkan 800 soal Jagoan TKA...",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }

        is BankUiState.Error -> {
            Scaffold(modifier = Modifier.fillMaxSize()) { inner ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(inner)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.loadQuestionBank() }) {
                        Text("Coba Lagi")
                    }
                }
            }
        }

        is BankUiState.Ready -> {
            val bank = state.bank

            // Priority full-screen views: Active Quiz -> Results -> Bank Browser -> Main Tabs
            val session = activeSession
            val result = lastResult
            val browse = browsingSubject

            when {
                session != null -> {
                    QuizScreen(
                        session = session,
                        bookmarkedIds = progress.bookmarkedIds,
                        hapticEnabled = progress.hapticEnabled,
                        onSelectAnswer = viewModel::selectAnswer,
                        onNext = viewModel::nextQuestion,
                        onPrevious = viewModel::previousQuestion,
                        onJumpTo = viewModel::jumpToQuestion,
                        onUseFiftyFifty = viewModel::useFiftyFifty,
                        onUseExtraTime = viewModel::useExtraTime,
                        onUseHint = viewModel::useHint,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onFinishExam = { viewModel.finishSession() },
                        onExit = viewModel::abandonSession,
                    )
                }

                result != null -> {
                    ResultScreen(
                        result = result,
                        onPlayAgain = {
                            val cfg = result.session.config
                            viewModel.clearResult()
                            viewModel.startQuiz(cfg)
                        },
                        onRetryWrong = {
                            viewModel.clearResult()
                            viewModel.startQuiz(
                                QuizConfig(
                                    mode = GameMode.LATIHAN_SANTAI,
                                    questionCount = progress.missedIds.size.coerceIn(1, 20),
                                    onlyMissed = true,
                                )
                            )
                        },
                        onBackHome = {
                            viewModel.clearResult()
                        },
                    )
                }

                browse != null -> {
                    BankBrowserScreen(
                        subject = browse,
                        questions = bank.uniqueQuestionsBySubject[browse.name].orEmpty(),
                        bookmarkedIds = progress.bookmarkedIds,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onBack = { browsingSubject = null },
                    )
                }

                else -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp

                        if (useRail) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.safeDrawing),
                            ) {
                                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                    Spacer(Modifier.weight(1f))
                                    AppTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = tabIcon(tab, selected),
                                                    contentDescription = tab.label,
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    TabContent(
                                        tab = currentTab,
                                        bank = bank,
                                        progress = progress,
                                        onSelectMode = { mode -> setupRequest = SetupRequest(mode) },
                                        onQuickPlaySubject = { subj ->
                                            val defaultMode = if (subj.isTka) GameMode.ARENA_TKA else GameMode.LATIHAN_SANTAI
                                            setupRequest = SetupRequest(defaultMode, subject = subj.name)
                                        },
                                        onRetryMissed = {
                                            viewModel.startQuiz(
                                                QuizConfig(
                                                    mode = GameMode.LATIHAN_SANTAI,
                                                    questionCount = progress.missedIds.size.coerceIn(1, 20),
                                                    onlyMissed = true,
                                                )
                                            )
                                        },
                                        onPlaySubject = { subj, materi ->
                                            val mode = if (subj.isTka) GameMode.ARENA_TKA else GameMode.LATIHAN_SANTAI
                                            setupRequest = SetupRequest(mode, subject = subj.name, materi = materi)
                                        },
                                        onBrowseBank = { subj -> browsingSubject = subj },
                                        onOpenSettings = { showSettings = true },
                                    )
                                }
                            }
                        } else {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                contentWindowInsets = WindowInsets.safeDrawing,
                                bottomBar = {
                                    NavigationBar(
                                        windowInsets = WindowInsets.navigationBars,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                    ) {
                                        AppTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { currentTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = tabIcon(tab, selected),
                                                        contentDescription = tab.label,
                                                    )
                                                },
                                                label = { Text(tab.label) },
                                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                            )
                                        }
                                    }
                                },
                            ) { innerPadding ->
                                TabContent(
                                    tab = currentTab,
                                    bank = bank,
                                    progress = progress,
                                    onSelectMode = { mode -> setupRequest = SetupRequest(mode) },
                                    onQuickPlaySubject = { subj ->
                                        val defaultMode = if (subj.isTka) GameMode.ARENA_TKA else GameMode.LATIHAN_SANTAI
                                        setupRequest = SetupRequest(defaultMode, subject = subj.name)
                                    },
                                    onRetryMissed = {
                                        viewModel.startQuiz(
                                            QuizConfig(
                                                mode = GameMode.LATIHAN_SANTAI,
                                                questionCount = progress.missedIds.size.coerceIn(1, 20),
                                                onlyMissed = true,
                                            )
                                        )
                                    },
                                    onPlaySubject = { subj, materi ->
                                        val mode = if (subj.isTka) GameMode.ARENA_TKA else GameMode.LATIHAN_SANTAI
                                        setupRequest = SetupRequest(mode, subject = subj.name, materi = materi)
                                    },
                                    onBrowseBank = { subj -> browsingSubject = subj },
                                    onOpenSettings = { showSettings = true },
                                    modifier = Modifier.padding(innerPadding),
                                )
                            }
                        }
                    }

                    val req = setupRequest
                    if (req != null) {
                        QuizSetupSheet(
                            bank = bank,
                            mode = req.mode,
                            initialSubject = req.subject,
                            initialMateri = req.materi,
                            onDismiss = { setupRequest = null },
                            onStart = { config ->
                                setupRequest = null
                                viewModel.startQuiz(config)
                            },
                        )
                    }

                    if (showSettings) {
                        SettingsSheet(
                            bank = bank,
                            progress = progress,
                            onToggleSound = viewModel::toggleSound,
                            onToggleHaptic = viewModel::toggleHaptic,
                            onSelectTheme = viewModel::setThemeMode,
                            onResetProgress = viewModel::resetProgress,
                            onDismiss = { showSettings = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    tab: AppTab,
    bank: com.example.data.QuestionBank,
    progress: com.example.data.PlayerProgress,
    onSelectMode: (GameMode) -> Unit,
    onQuickPlaySubject: (SubjectSummary) -> Unit,
    onRetryMissed: () -> Unit,
    onPlaySubject: (SubjectSummary, String?) -> Unit,
    onBrowseBank: (SubjectSummary) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (tab) {
        AppTab.HOME -> HomeScreen(
            bank = bank,
            progress = progress,
            onSelectMode = onSelectMode,
            onQuickPlaySubject = onQuickPlaySubject,
            onRetryMissed = onRetryMissed,
            onOpenSettings = onOpenSettings,
            modifier = modifier,
        )
        AppTab.MAP -> SubjectMapScreen(
            bank = bank,
            progress = progress,
            onPlaySubject = onPlaySubject,
            onBrowseBank = onBrowseBank,
            modifier = modifier,
        )
        AppTab.TROPHY -> TrophyScreen(
            bank = bank,
            progress = progress,
            modifier = modifier,
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.MAP -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
    AppTab.TROPHY -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
}
