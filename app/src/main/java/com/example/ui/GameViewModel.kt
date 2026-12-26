package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BadgeId
import com.example.data.BankUiState
import com.example.data.GameMode
import com.example.data.GameStorage
import com.example.data.PlayerProgress
import com.example.data.Question
import com.example.data.QuestionBank
import com.example.data.QuestionBankRepository
import com.example.data.QuizConfig
import com.example.data.QuizResult
import com.example.data.QuizSession
import com.example.data.SessionAnswer
import com.example.data.SessionRecord
import com.example.data.SubjectStats
import com.example.data.ThemeMode
import com.example.util.SoundHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuestionBankRepository(application)
    private val storage = GameStorage(application)
    private val sound = SoundHelper()

    private val _bankState = MutableStateFlow<BankUiState>(BankUiState.Loading)
    val bankState: StateFlow<BankUiState> = _bankState.asStateFlow()

    private val _progress = MutableStateFlow(storage.loadProgress())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private val _activeSession = MutableStateFlow<QuizSession?>(null)
    val activeSession: StateFlow<QuizSession?> = _activeSession.asStateFlow()

    private val _lastResult = MutableStateFlow<QuizResult?>(null)
    val lastResult: StateFlow<QuizResult?> = _lastResult.asStateFlow()

    private val _soundEvent = MutableStateFlow(0L to SoundCue.NONE)
    val soundEvent: StateFlow<Pair<Long, SoundCue>> = _soundEvent.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadQuestionBank()
    }

    fun loadQuestionBank() {
        viewModelScope.launch {
            _bankState.value = BankUiState.Loading
            runCatching { repository.loadBank() }
                .onSuccess { bank -> _bankState.value = BankUiState.Ready(bank) }
                .onFailure { err ->
                    _bankState.value = BankUiState.Error(
                        err.localizedMessage ?: "Gagal memuat bank soal."
                    )
                }
        }
    }

    private fun currentBank(): QuestionBank? = (_bankState.value as? BankUiState.Ready)?.bank

    fun startQuiz(config: QuizConfig): Boolean {
        val bank = currentBank() ?: return false
        val questions = repository.buildSessionQuestions(bank, config, _progress.value.missedIds)
        if (questions.isEmpty()) return false

        val totalTimeSec = when (config.mode) {
            GameMode.TANTANGAN_KILAT -> 60
            GameMode.ARENA_TKA -> questions.size * 30
            GameMode.SIMULASI_US -> questions.size * 45
            GameMode.LATIHAN_SANTAI -> 0
        }

        _lastResult.value = null
        _activeSession.value = QuizSession(
            config = config,
            questions = questions,
            timeRemainingSec = totalTimeSec,
            totalTimeSec = totalTimeSec,
            heartsRemaining = if (config.mode.hasHearts) 3 else 0,
            fiftyFiftyLeft = if (config.mode == GameMode.SIMULASI_US) 1 else 2,
            extraTimeLeft = if (config.mode.isTimed) 2 else 0,
            hintLeft = if (config.mode == GameMode.SIMULASI_US) 0 else 3,
        )

        startTimerIfNeeded()
        return true
    }

    private fun startTimerIfNeeded() {
        timerJob?.cancel()
        val session = _activeSession.value ?: return
        if (!session.config.mode.isTimed) return

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _activeSession.value ?: break
                // Pause timer while reading feedback in Arena TKA (not Sprint!)
                if (cur.showFeedback && cur.config.mode != GameMode.TANTANGAN_KILAT) continue

                val nextRemaining = (cur.timeRemainingSec - 1).coerceAtLeast(0)
                val updated = cur.copy(
                    timeRemainingSec = nextRemaining,
                    elapsedSec = cur.elapsedSec + 1,
                )
                _activeSession.value = updated
                if (nextRemaining == 0) {
                    finishSession(reason = "Waktu habis!")
                    break
                }
            }
        }
    }

    fun selectAnswer(optionKey: String) {
        val cur = _activeSession.value ?: return
        val q = cur.currentQuestion ?: return

        // In instant feedback modes, ignore taps once feedback is visible
        if (cur.config.mode.instantFeedback && cur.showFeedback) return

        val isCorrect = optionKey == q.jawaban
        val newAnswer = SessionAnswer(question = q, selectedKey = optionKey, isCorrect = isCorrect)
        val updatedAnswers = cur.answers + (cur.currentIndex to newAnswer)

        // Exam simulation mode: record quietly without revealing answer
        if (!cur.config.mode.instantFeedback) {
            _activeSession.value = cur.copy(answers = updatedAnswers)
            return
        }

        val newCombo = if (isCorrect) cur.combo + 1 else 0
        val newMaxCombo = maxOf(cur.maxCombo, newCombo)
        val basePoints = when (q.tingkatKesulitan.lowercase()) {
            "sulit" -> 150
            "sedang" -> 120
            else -> 100
        }
        val comboBonus = if (isCorrect) (newCombo - 1).coerceAtMost(5) * 20 else 0
        val newScore = if (isCorrect) cur.score + basePoints + comboBonus else cur.score
        val newHearts = if (cur.config.mode.hasHearts && !isCorrect) {
            (cur.heartsRemaining - 1).coerceAtLeast(0)
        } else {
            cur.heartsRemaining
        }

        if (isCorrect) {
            if (newCombo >= 3) {
                sound.playCombo(_progress.value.soundEnabled)
                emitCue(SoundCue.COMBO)
            } else {
                sound.playCorrect(_progress.value.soundEnabled)
                emitCue(SoundCue.CORRECT)
            }
        } else {
            sound.playWrong(_progress.value.soundEnabled)
            emitCue(SoundCue.WRONG)
        }

        val outOfHearts = cur.config.mode.hasHearts && newHearts == 0

        _activeSession.value = cur.copy(
            answers = updatedAnswers,
            combo = newCombo,
            maxCombo = newMaxCombo,
            score = newScore,
            heartsRemaining = newHearts,
            lastFeedbackCorrect = isCorrect,
            showFeedback = true,
            endedReason = if (outOfHearts) "Nyawa habis!" else null,
        )
    }

    fun nextQuestion() {
        val cur = _activeSession.value ?: return
        if (cur.endedReason != null || cur.isLastQuestion) {
            finishSession(cur.endedReason)
            return
        }
        _activeSession.value = cur.copy(
            currentIndex = cur.currentIndex + 1,
            showFeedback = false,
            lastFeedbackCorrect = null,
        )
    }

    fun previousQuestion() {
        val cur = _activeSession.value ?: return
        if (cur.currentIndex > 0) {
            _activeSession.value = cur.copy(
                currentIndex = cur.currentIndex - 1,
                showFeedback = false,
                lastFeedbackCorrect = null,
            )
        }
    }

    fun jumpToQuestion(index: Int) {
        val cur = _activeSession.value ?: return
        if (index in cur.questions.indices) {
            _activeSession.value = cur.copy(
                currentIndex = index,
                showFeedback = false,
                lastFeedbackCorrect = null,
            )
        }
    }

    fun useFiftyFifty() {
        val cur = _activeSession.value ?: return
        val q = cur.currentQuestion ?: return
        if (cur.fiftyFiftyLeft <= 0 || cur.showFeedback) return
        if (cur.eliminatedOptionsByIndex[cur.currentIndex].orEmpty().isNotEmpty()) return

        val wrongKeys = q.pilihan.keys.filter { it != q.jawaban }.shuffled().take(2).toSet()
        _activeSession.value = cur.copy(
            fiftyFiftyLeft = cur.fiftyFiftyLeft - 1,
            eliminatedOptionsByIndex = cur.eliminatedOptionsByIndex + (cur.currentIndex to wrongKeys),
        )
    }

    fun useExtraTime() {
        val cur = _activeSession.value ?: return
        if (!cur.config.mode.isTimed || cur.extraTimeLeft <= 0) return
        _activeSession.value = cur.copy(
            extraTimeLeft = cur.extraTimeLeft - 1,
            timeRemainingSec = cur.timeRemainingSec + 15,
            totalTimeSec = cur.totalTimeSec + 15,
        )
    }

    fun useHint() {
        val cur = _activeSession.value ?: return
        if (cur.hintLeft <= 0 || cur.showFeedback || cur.currentIndex in cur.hintShownByIndex) return
        _activeSession.value = cur.copy(
            hintLeft = cur.hintLeft - 1,
            hintShownByIndex = cur.hintShownByIndex + cur.currentIndex,
        )
    }

    fun finishSession(reason: String? = null) {
        timerJob?.cancel()
        val session = _activeSession.value ?: return

        val totalAnsweredInSession = if (session.config.mode == GameMode.TANTANGAN_KILAT) {
            session.answers.size.coerceAtLeast(1)
        } else {
            session.questions.size
        }

        // Compute final score / combo for Simulasi US (quiet mode)
        var maxCombo = session.maxCombo
        var finalScore = session.score
        if (!session.config.mode.instantFeedback) {
            var streak = 0
            finalScore = 0
            for (i in session.questions.indices) {
                val ans = session.answers[i]
                if (ans?.isCorrect == true) {
                    streak++
                    maxCombo = maxOf(maxCombo, streak)
                    finalScore += when (ans.question.tingkatKesulitan.lowercase()) {
                        "sulit" -> 150
                        "sedang" -> 120
                        else -> 100
                    }
                } else {
                    streak = 0
                }
            }
        }

        val correct = session.answers.values.count { it.isCorrect }
        val total = if (session.config.mode == GameMode.TANTANGAN_KILAT) {
            session.answers.size.coerceAtLeast(0)
        } else {
            session.questions.size
        }
        val accuracy = if (total == 0) 0 else (correct * 100) / total
        val stars = when {
            accuracy >= 90 -> 3
            accuracy >= 70 -> 2
            accuracy >= 45 -> 1
            else -> 0
        }

        val xpEarned = correct * 25 + maxCombo * 10 + (if (accuracy >= 80) 40 else 0)
        val coinsEarned = correct * 4 + stars * 10

        val prev = _progress.value
        val prevLevel = prev.level
        val newXp = prev.xp + xpEarned

        // Update per-subject stats
        val newSubjectStats = prev.subjectStats.toMutableMap()
        val sessionBySubject = session.answers.values.groupBy { it.question.mataPelajaran }
        sessionBySubject.forEach { (subj, list) ->
            val old = newSubjectStats[subj] ?: SubjectStats()
            val subjCorrect = list.count { it.isCorrect }
            val sessionAcc = (subjCorrect * 100) / list.size.coerceAtLeast(1)
            newSubjectStats[subj] = old.copy(
                answered = old.answered + list.size,
                correct = old.correct + subjCorrect,
                bestAccuracy = maxOf(old.bestAccuracy, sessionAcc),
                sessionsPlayed = old.sessionsPlayed + 1,
            )
        }

        // Update missed questions bank
        val newMissed = prev.missedIds.toMutableSet()
        val answeredIds = session.answers.values.associateBy { it.question.id }
        answeredIds.forEach { (id, ans) ->
            if (ans.isCorrect) newMissed.remove(id) else newMissed.add(id)
        }

        val todayEpoch = System.currentTimeMillis() / 86_400_000L
        val nextDailyStreak = when {
            prev.lastPlayedDayEpoch == 0L -> 1
            prev.lastPlayedDayEpoch == todayEpoch -> prev.currentDailyStreak
            prev.lastPlayedDayEpoch == todayEpoch - 1 -> prev.currentDailyStreak + 1
            else -> 1
        }

        val isSprint = session.config.mode == GameMode.TANTANGAN_KILAT
        val isNewSprintBest = isSprint && correct > prev.bestSprintScore

        // Check badge unlocks
        val badges = prev.unlockedBadges.toMutableSet()
        val newlyUnlocked = mutableListOf<BadgeId>()
        fun tryUnlock(badge: BadgeId, condition: Boolean) {
            if (condition && badges.add(badge.name)) {
                newlyUnlocked.add(badge)
            }
        }

        val nextBestStreak = maxOf(prev.bestStreak, maxCombo)
        tryUnlock(BadgeId.FIRST_STEP, true)
        tryUnlock(BadgeId.COMBO_5, nextBestStreak >= 5)
        tryUnlock(
            BadgeId.BAHASA_PRO,
            (newSubjectStats["Bahasa Indonesia"]?.bestAccuracy ?: 0) >= 85 &&
                (newSubjectStats["Bahasa Indonesia"]?.answered ?: 0) >= 5
        )
        tryUnlock(
            BadgeId.MATH_PRO,
            (newSubjectStats["Matematika"]?.bestAccuracy ?: 0) >= 85 &&
                (newSubjectStats["Matematika"]?.answered ?: 0) >= 5
        )
        tryUnlock(BadgeId.US_HERO, session.config.mode == GameMode.SIMULASI_US)
        tryUnlock(BadgeId.SPRINT_STAR, isSprint && correct >= 8)
        tryUnlock(BadgeId.PERFECT_SCORE, total >= 5 && correct == total)
        tryUnlock(BadgeId.ALL_SUBJECTS, newSubjectStats.keys.size >= 8)

        val bonusCoins = newlyUnlocked.sumOf { it.rewardCoins }

        val record = SessionRecord(
            id = System.currentTimeMillis(),
            modeName = session.config.mode.shortLabel,
            subjectLabel = session.titleLabel,
            correct = correct,
            total = total,
            score = finalScore,
            xpEarned = xpEarned,
            durationSec = session.elapsedSec,
            timestampMillis = System.currentTimeMillis(),
        )

        val updatedProgress = prev.copy(
            xp = newXp,
            coins = prev.coins + coinsEarned + bonusCoins,
            bestStreak = nextBestStreak,
            currentDailyStreak = nextDailyStreak,
            lastPlayedDayEpoch = todayEpoch,
            bestSprintScore = if (isNewSprintBest) correct else prev.bestSprintScore,
            totalAnswered = prev.totalAnswered + session.answers.size,
            totalCorrect = prev.totalCorrect + correct,
            subjectStats = newSubjectStats,
            unlockedBadges = badges,
            missedIds = newMissed,
            history = listOf(record) + prev.history.take(24),
        )
        _progress.value = updatedProgress
        storage.saveProgress(updatedProgress)

        val missedQuestions = session.questions.mapIndexedNotNull { idx, q ->
            val ans = session.answers[idx]
            if (ans == null || !ans.isCorrect) q else null
        }

        if (accuracy >= 70) {
            sound.playVictory(updatedProgress.soundEnabled)
            emitCue(SoundCue.VICTORY)
        }

        _lastResult.value = QuizResult(
            session = session.copy(maxCombo = maxCombo, score = finalScore, endedReason = reason),
            correct = correct,
            total = totalAnsweredInSession.let { if (total == 0) 0 else total },
            accuracy = accuracy,
            score = finalScore,
            xpEarned = xpEarned,
            coinsEarned = coinsEarned + bonusCoins,
            stars = stars,
            leveledUp = updatedProgress.level > prevLevel,
            newLevel = updatedProgress.level,
            newlyUnlockedBadges = newlyUnlocked,
            isNewSprintBest = isNewSprintBest,
            missedQuestions = missedQuestions,
        )
        _activeSession.value = null
    }

    fun abandonSession() {
        timerJob?.cancel()
        _activeSession.value = null
    }

    fun clearResult() {
        _lastResult.value = null
    }

    fun toggleBookmark(questionId: String) {
        _progress.update { prev ->
            val updated = prev.bookmarkedIds.toMutableSet()
            if (!updated.add(questionId)) updated.remove(questionId)
            val next = prev.copy(bookmarkedIds = updated)
            storage.saveProgress(next)
            next
        }
    }

    fun toggleSound() {
        _progress.update { prev ->
            val next = prev.copy(soundEnabled = !prev.soundEnabled)
            storage.saveProgress(next)
            next
        }
    }

    fun toggleHaptic() {
        _progress.update { prev ->
            val next = prev.copy(hapticEnabled = !prev.hapticEnabled)
            storage.saveProgress(next)
            next
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _progress.update { prev ->
            val next = prev.copy(themeMode = mode)
            storage.saveProgress(next)
            next
        }
    }

    fun resetProgress() {
        val currentTheme = _progress.value.themeMode
        _progress.value = storage.resetProgress(currentTheme)
    }

    fun getMissedQuestions(): List<Question> {
        val bank = currentBank() ?: return emptyList()
        return bank.findByIds(_progress.value.missedIds)
    }

    private fun emitCue(cue: SoundCue) {
        _soundEvent.value = System.currentTimeMillis() to cue
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        sound.release()
    }
}

enum class SoundCue { NONE, CORRECT, WRONG, COMBO, VICTORY }
