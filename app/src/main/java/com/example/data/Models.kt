package com.example.data

enum class GameMode(
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val isTimed: Boolean,
    val hasHearts: Boolean,
    val instantFeedback: Boolean,
) {
    ARENA_TKA(
        title = "Arena TKA",
        shortLabel = "TKA",
        subtitle = "Bahasa Indonesia & Matematika dengan timer & combo",
        isTimed = true,
        hasHearts = true,
        instantFeedback = true,
    ),
    SIMULASI_US(
        title = "Simulasi US",
        shortLabel = "US",
        subtitle = "Mode ujian nyata dengan navigasi nomor & evaluasi akhir",
        isTimed = true,
        hasHearts = false,
        instantFeedback = false,
    ),
    TANTANGAN_KILAT(
        title = "Tantangan Kilat",
        shortLabel = "Kilat",
        subtitle = "60 detik adu cepat dengan 3 nyawa untuk rekor tertinggi",
        isTimed = true,
        hasHearts = true,
        instantFeedback = true,
    ),
    LATIHAN_SANTAI(
        title = "Latihan Santai",
        shortLabel = "Santai",
        subtitle = "Tanpa batas waktu, langsung tampilkan pembahasan",
        isTimed = false,
        hasHearts = false,
        instantFeedback = true,
    ),
}

enum class ThemeMode(val label: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Terang"),
    DARK("Gelap"),
}

enum class AppTab(val label: String) {
    HOME("Beranda"),
    MAP("Peta Level"),
    TROPHY("Prestasi"),
}

data class Question(
    val id: String,
    val nomor: Int,
    val kelas: Int,
    val mataPelajaran: String,
    val materi: String,
    val jenisUjian: List<String>,
    val tingkatKesulitan: String,
    val jenisSoal: String,
    val rawSoal: String,
    val introText: String?,
    val passageText: String?,
    val promptText: String,
    val pilihan: Map<String, String>,
    val jawaban: String,
    val pembahasan: String,
) {
    val isTka: Boolean get() = jenisUjian.contains("TKA")
    val orderedOptions: List<Pair<String, String>>
        get() = listOf("A", "B", "C", "D").mapNotNull { key -> pilihan[key]?.let { key to it } }
}

data class SubjectSummary(
    val name: String,
    val isTka: Boolean,
    val totalInBank: Int,
    val uniqueCount: Int,
    val materiList: List<String>,
    val difficultyCounts: Map<String, Int>,
)

data class QuestionBank(
    val judul: String,
    val kelas: Int,
    val jenjang: String,
    val kurikulumAcuan: String,
    val catatanTka: String,
    val totalSoal: Int,
    val subjects: List<SubjectSummary>,
    val questionsBySubject: Map<String, List<Question>>,
    val uniqueQuestionsBySubject: Map<String, List<Question>>,
) {
    val allQuestions: List<Question>
        get() = questionsBySubject.values.flatten()

    val allUniqueQuestions: List<Question>
        get() = uniqueQuestionsBySubject.values.flatten()

    fun findByIds(ids: Set<String>): List<Question> =
        allQuestions.filter { it.id in ids }
}

data class SubjectStats(
    val answered: Int = 0,
    val correct: Int = 0,
    val bestAccuracy: Int = 0,
    val sessionsPlayed: Int = 0,
) {
    val accuracy: Int get() = if (answered == 0) 0 else (correct * 100) / answered
    val stars: Int
        get() = when {
            bestAccuracy >= 90 -> 3
            bestAccuracy >= 75 -> 2
            bestAccuracy >= 50 -> 1
            else -> 0
        }
}

data class SessionRecord(
    val id: Long,
    val modeName: String,
    val subjectLabel: String,
    val correct: Int,
    val total: Int,
    val score: Int,
    val xpEarned: Int,
    val durationSec: Int,
    val timestampMillis: Long,
) {
    val accuracy: Int get() = if (total == 0) 0 else (correct * 100) / total
}

enum class BadgeId(
    val title: String,
    val description: String,
    val rewardCoins: Int,
) {
    FIRST_STEP("Langkah Pertama", "Selesaikan 1 sesi kuis pertamamu", 20),
    COMBO_5("Raja Combo", "Raih 5 jawaban benar beruntun", 40),
    BAHASA_PRO("Jagoan Bahasa", "Akurasi ≥ 85% di Bahasa Indonesia", 50),
    MATH_PRO("Master Numerasi", "Akurasi ≥ 85% di Matematika", 50),
    US_HERO("Penakluk US", "Selesaikan 1 sesi Simulasi US", 60),
    SPRINT_STAR("Pelari Kilat", "Jawab ≥ 8 benar di Tantangan Kilat", 60),
    PERFECT_SCORE("Tanpa Cacat", "Raih nilai 100% dalam 1 sesi (≥ 5 soal)", 80),
    ALL_SUBJECTS("Kolektor 8 Mapel", "Mainkan semua 8 mata pelajaran", 100),
}

data class PlayerProgress(
    val xp: Int = 0,
    val coins: Int = 60,
    val bestStreak: Int = 0,
    val currentDailyStreak: Int = 1,
    val lastPlayedDayEpoch: Long = 0L,
    val bestSprintScore: Int = 0,
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val subjectStats: Map<String, SubjectStats> = emptyMap(),
    val unlockedBadges: Set<String> = emptySet(),
    val bookmarkedIds: Set<String> = emptySet(),
    val missedIds: Set<String> = emptySet(),
    val history: List<SessionRecord> = emptyList(),
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
) {
    val level: Int get() = (xp / 250) + 1
    val xpInCurrentLevel: Int get() = xp % 250
    val xpForNextLevel: Int get() = 250
    val overallAccuracy: Int get() = if (totalAnswered == 0) 0 else (totalCorrect * 100) / totalAnswered
    val rankTitle: String
        get() = when {
            level >= 15 -> "Legenda SD"
            level >= 10 -> "Master TKA"
            level >= 7 -> "Jagoan US"
            level >= 5 -> "Bintang Kelas"
            level >= 3 -> "Penjelajah Ilmu"
            else -> "Pelajar Hebat"
        }
}

data class SessionAnswer(
    val question: Question,
    val selectedKey: String?,
    val isCorrect: Boolean,
    val timeSpentSec: Int = 0,
)

data class QuizConfig(
    val mode: GameMode,
    val subjectFilter: String? = null, // null = Semua / TKA campuran
    val materiFilter: String? = null,
    val difficultyFilter: String? = null, // null = Semua
    val questionCount: Int = 10,
    val onlyMissed: Boolean = false,
)

data class QuizSession(
    val config: QuizConfig,
    val questions: List<Question>,
    val currentIndex: Int = 0,
    val answers: Map<Int, SessionAnswer> = emptyMap(),
    val eliminatedOptionsByIndex: Map<Int, Set<String>> = emptyMap(),
    val hintShownByIndex: Set<Int> = emptySet(),
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val heartsRemaining: Int = 3,
    val timeRemainingSec: Int = 0,
    val totalTimeSec: Int = 0,
    val elapsedSec: Int = 0,
    val score: Int = 0,
    val fiftyFiftyLeft: Int = 2,
    val extraTimeLeft: Int = 2,
    val hintLeft: Int = 3,
    val lastFeedbackCorrect: Boolean? = null,
    val showFeedback: Boolean = false,
    val endedReason: String? = null,
) {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val currentAnswer: SessionAnswer? get() = answers[currentIndex]
    val answeredCount: Int get() = answers.size
    val correctCount: Int get() = answers.values.count { it.isCorrect }
    val wrongCount: Int get() = answers.values.count { !it.isCorrect }
    val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
    val titleLabel: String
        get() = when {
            config.onlyMissed -> "Ulangi Soal Salah"
            config.subjectFilter != null -> config.subjectFilter
            config.mode == GameMode.ARENA_TKA -> "Campuran TKA"
            else -> "Semua Mapel (US)"
        }
}

data class QuizResult(
    val session: QuizSession,
    val correct: Int,
    val total: Int,
    val accuracy: Int,
    val score: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val stars: Int,
    val leveledUp: Boolean,
    val newLevel: Int,
    val newlyUnlockedBadges: List<BadgeId>,
    val isNewSprintBest: Boolean,
    val missedQuestions: List<Question>,
)

sealed interface BankUiState {
    data object Loading : BankUiState
    data class Ready(val bank: QuestionBank) : BankUiState
    data class Error(val message: String) : BankUiState
}
