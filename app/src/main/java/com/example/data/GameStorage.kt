package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProgress(): PlayerProgress {
        val raw = prefs.getString(KEY_PROGRESS, null) ?: return PlayerProgress()
        return runCatching {
            val obj = JSONObject(raw)
            val statsObj = obj.optJSONObject("subjectStats")
            val subjectStats = LinkedHashMap<String, SubjectStats>()
            if (statsObj != null) {
                val keys = statsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val s = statsObj.getJSONObject(k)
                    subjectStats[k] = SubjectStats(
                        answered = s.optInt("answered", 0),
                        correct = s.optInt("correct", 0),
                        bestAccuracy = s.optInt("bestAccuracy", 0),
                        sessionsPlayed = s.optInt("sessionsPlayed", 0),
                    )
                }
            }

            val historyArr = obj.optJSONArray("history")
            val history = buildList {
                if (historyArr != null) {
                    for (i in 0 until historyArr.length()) {
                        val h = historyArr.getJSONObject(i)
                        add(
                            SessionRecord(
                                id = h.optLong("id", i.toLong()),
                                modeName = h.optString("modeName", ""),
                                subjectLabel = h.optString("subjectLabel", ""),
                                correct = h.optInt("correct", 0),
                                total = h.optInt("total", 0),
                                score = h.optInt("score", 0),
                                xpEarned = h.optInt("xpEarned", 0),
                                durationSec = h.optInt("durationSec", 0),
                                timestampMillis = h.optLong("timestampMillis", 0L),
                            )
                        )
                    }
                }
            }

            val themeStr = obj.optString("themeMode", ThemeMode.LIGHT.name)
            val themeMode = ThemeMode.entries.find { it.name == themeStr } ?: ThemeMode.LIGHT

            PlayerProgress(
                xp = obj.optInt("xp", 0),
                coins = obj.optInt("coins", 60),
                bestStreak = obj.optInt("bestStreak", 0),
                currentDailyStreak = obj.optInt("currentDailyStreak", 1),
                lastPlayedDayEpoch = obj.optLong("lastPlayedDayEpoch", 0L),
                bestSprintScore = obj.optInt("bestSprintScore", 0),
                totalAnswered = obj.optInt("totalAnswered", 0),
                totalCorrect = obj.optInt("totalCorrect", 0),
                subjectStats = subjectStats,
                unlockedBadges = obj.optJSONArray("unlockedBadges").toStringSet(),
                bookmarkedIds = obj.optJSONArray("bookmarkedIds").toStringSet(),
                missedIds = obj.optJSONArray("missedIds").toStringSet(),
                history = history,
                soundEnabled = obj.optBoolean("soundEnabled", true),
                hapticEnabled = obj.optBoolean("hapticEnabled", true),
                themeMode = themeMode,
            )
        }.getOrDefault(PlayerProgress())
    }

    fun saveProgress(progress: PlayerProgress) {
        val obj = JSONObject().apply {
            put("xp", progress.xp)
            put("coins", progress.coins)
            put("bestStreak", progress.bestStreak)
            put("currentDailyStreak", progress.currentDailyStreak)
            put("lastPlayedDayEpoch", progress.lastPlayedDayEpoch)
            put("bestSprintScore", progress.bestSprintScore)
            put("totalAnswered", progress.totalAnswered)
            put("totalCorrect", progress.totalCorrect)
            put("soundEnabled", progress.soundEnabled)
            put("hapticEnabled", progress.hapticEnabled)
            put("themeMode", progress.themeMode.name)

            put(
                "subjectStats",
                JSONObject().apply {
                    progress.subjectStats.forEach { (k, v) ->
                        put(
                            k,
                            JSONObject().apply {
                                put("answered", v.answered)
                                put("correct", v.correct)
                                put("bestAccuracy", v.bestAccuracy)
                                put("sessionsPlayed", v.sessionsPlayed)
                            }
                        )
                    }
                }
            )
            put("unlockedBadges", JSONArray(progress.unlockedBadges.toList()))
            put("bookmarkedIds", JSONArray(progress.bookmarkedIds.toList()))
            put("missedIds", JSONArray(progress.missedIds.take(100)))

            put(
                "history",
                JSONArray().apply {
                    progress.history.take(25).forEach { h ->
                        put(
                            JSONObject().apply {
                                put("id", h.id)
                                put("modeName", h.modeName)
                                put("subjectLabel", h.subjectLabel)
                                put("correct", h.correct)
                                put("total", h.total)
                                put("score", h.score)
                                put("xpEarned", h.xpEarned)
                                put("durationSec", h.durationSec)
                                put("timestampMillis", h.timestampMillis)
                            }
                        )
                    }
                }
            )
        }
        prefs.edit().putString(KEY_PROGRESS, obj.toString()).apply()
    }

    fun resetProgress(keepTheme: ThemeMode): PlayerProgress {
        val fresh = PlayerProgress(themeMode = keepTheme)
        saveProgress(fresh)
        return fresh
    }

    private fun JSONArray?.toStringSet(): Set<String> {
        if (this == null) return emptySet()
        return buildSet {
            for (i in 0 until length()) {
                add(optString(i))
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "jagoan_tka_prefs"
        private const val KEY_PROGRESS = "player_progress_v1"
    }
}
