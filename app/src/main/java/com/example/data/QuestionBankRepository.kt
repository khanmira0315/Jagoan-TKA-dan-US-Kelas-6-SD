package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class QuestionBankRepository(private val context: Context) {

    suspend fun loadBank(): QuestionBank = withContext(Dispatchers.IO) {
        val rawJson = context.assets.open("bank_soal.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        parseBank(rawJson)
    }

    private fun parseBank(rawJson: String): QuestionBank {
        val root = JSONObject(rawJson)
        val judul = root.optString("judul", "Bank Soal Kelas 6 SD/MI")
        val kelas = root.optInt("kelas", 6)
        val jenjang = root.optString("jenjang", "SD/MI")
        val kurikulum = root.optString("kurikulum_acuan", "Kurikulum Merdeka")
        val catatanTka = root.optString(
            "catatan_tka",
            "TKA jenjang SD mengukur kemampuan Bahasa Indonesia dan Matematika."
        )
        val totalSoal = root.optInt("total_soal", 0)

        val mpObj = root.getJSONObject("mata_pelajaran")
        val subjectKeys = mutableListOf<String>()
        val keysIter = mpObj.keys()
        while (keysIter.hasNext()) {
            subjectKeys.add(keysIter.next())
        }

        val orderedSubjects = preferredOrder.filter { it in subjectKeys } +
            subjectKeys.filter { it !in preferredOrder }

        val questionsBySubject = LinkedHashMap<String, List<Question>>()
        val uniqueBySubject = LinkedHashMap<String, List<Question>>()
        val summaries = mutableListOf<SubjectSummary>()

        for (subj in orderedSubjects) {
            val arr = mpObj.getJSONArray(subj)
            val list = mutableListOf<Question>()
            val seenPrompts = HashSet<String>()
            val uniqueList = mutableListOf<Question>()

            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val q = parseQuestion(subj, obj)
                list.add(q)
                val normalized = q.rawSoal.trim().lowercase()
                if (seenPrompts.add(normalized)) {
                    uniqueList.add(q)
                }
            }

            questionsBySubject[subj] = list
            uniqueBySubject[subj] = uniqueList

            val diffCounts = list.groupingBy { it.tingkatKesulitan }.eachCount()
            val materiList = list.map { it.materi }.distinct()
            summaries.add(
                SubjectSummary(
                    name = subj,
                    isTka = list.any { it.isTka },
                    totalInBank = list.size,
                    uniqueCount = uniqueList.size,
                    materiList = materiList,
                    difficultyCounts = diffCounts,
                )
            )
        }

        return QuestionBank(
            judul = judul,
            kelas = kelas,
            jenjang = jenjang,
            kurikulumAcuan = kurikulum,
            catatanTka = catatanTka,
            totalSoal = totalSoal,
            subjects = summaries,
            questionsBySubject = questionsBySubject,
            uniqueQuestionsBySubject = uniqueBySubject,
        )
    }

    private fun parseQuestion(subject: String, obj: JSONObject): Question {
        val nomor = obj.optInt("nomor", 0)
        val kelas = obj.optInt("kelas", 6)
        val mataPelajaran = obj.optString("mata_pelajaran", subject)
        val materi = obj.optString("materi", "Umum")
        val jenisUjian = obj.optJSONArray("jenis_ujian").toStringList()
        val tingkatKesulitan = obj.optString("tingkat_kesulitan", "Sedang")
        val jenisSoal = obj.optString("jenis_soal", "Umum")
        val rawSoal = obj.optString("soal", "").trim()
        val jawaban = obj.optString("jawaban", "A").trim().uppercase()

        val pilihanObj = obj.getJSONObject("pilihan")
        val rawChoices = LinkedHashMap<String, String>()
        for (k in listOf("A", "B", "C", "D")) {
            if (pilihanObj.has(k)) {
                rawChoices[k] = pilihanObj.optString(k, "").trim()
            }
        }
        val cleanChoices = sanitizeDuplicateChoices(mataPelajaran, nomor, rawChoices, jawaban)

        val rawPembahasan = obj.optString("pembahasan", "").trim()
        val cleanPembahasan = sanitizeExplanation(rawPembahasan, jawaban)

        val (intro, passage, prompt) = splitReadingPassage(rawSoal)
        val id = "${mataPelajaran}_$nomor"

        return Question(
            id = id,
            nomor = nomor,
            kelas = kelas,
            mataPelajaran = mataPelajaran,
            materi = materi,
            jenisUjian = jenisUjian,
            tingkatKesulitan = tingkatKesulitan,
            jenisSoal = jenisSoal,
            rawSoal = rawSoal,
            introText = intro,
            passageText = passage,
            promptText = prompt,
            pilihan = cleanChoices,
            jawaban = jawaban,
            pembahasan = cleanPembahasan,
        )
    }

    private fun sanitizeDuplicateChoices(
        subject: String,
        nomor: Int,
        choices: Map<String, String>,
        answerKey: String,
    ): Map<String, String> {
        val result = LinkedHashMap(choices)
        val answerValue = result[answerKey] ?: return result
        val seen = HashSet<String>()
        seen.add(answerValue)
        for ((k, v) in result.toMap()) {
            if (k == answerKey) continue
            if (!seen.add(v)) {
                // Known duplicates in Matematika #37 ("2/8") and #47 ("1/1")
                val replacement = when {
                    subject == "Matematika" && nomor == 37 && v == "2/8" -> "3/8"
                    subject == "Matematika" && nomor == 47 && v == "1/1" -> "3/4"
                    v.contains("/") -> {
                        val parts = v.split("/")
                        val num = parts.getOrNull(0)?.toIntOrNull()
                        val den = parts.getOrNull(1)?.toIntOrNull()
                        if (num != null && den != null) "${num + 1}/$den" else "$v "
                    }
                    else -> "$v (lain)"
                }
                result[k] = replacement
                seen.add(replacement)
            }
        }
        return result
    }

    private fun sanitizeExplanation(explanation: String, answerKey: String): String {
        return optionRefRegex.replace(explanation) { match ->
            val word = match.groupValues[1]
            "$word $answerKey"
        }
    }

    private fun splitReadingPassage(rawSoal: String): Triple<String?, String?, String> {
        val lines = rawSoal.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.size >= 3) {
            // Pattern: intro line -> passage line -> question prompt line
            val intro = lines.first()
            val prompt = lines.last()
            val passage = lines.subList(1, lines.lastIndex).joinToString("\n")
            return Triple(intro, passage, prompt)
        }
        if (lines.size == 2) {
            // e.g., "Berdasarkan teks berikut...\nSetiap Jumat..."
            return if (lines[0].endsWith("...") || lines[0].endsWith(":")) {
                Triple(null, lines[1], lines[0])
            } else {
                Triple(null, lines[0], lines[1])
            }
        }
        // Inline English reading passage: Read: '...' Question?
        val readMatch = englishReadRegex.find(rawSoal)
        if (readMatch != null) {
            val passage = readMatch.groupValues[1].trim()
            val prompt = readMatch.groupValues[2].trim()
            return Triple("Read the text carefully:", passage, prompt)
        }
        return Triple(null, null, rawSoal)
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList(length()) {
            for (i in 0 until length()) {
                add(optString(i))
            }
        }
    }

    fun buildSessionQuestions(
        bank: QuestionBank,
        config: QuizConfig,
        missedIds: Set<String>,
    ): List<Question> {
        if (config.onlyMissed) {
            val missed = bank.findByIds(missedIds)
            val filtered = if (config.subjectFilter != null) {
                missed.filter { it.mataPelajaran == config.subjectFilter }
            } else missed
            return filtered.shuffled().take(config.questionCount.coerceAtLeast(1))
        }

        val pool: List<Question> = when {
            config.subjectFilter != null -> {
                bank.uniqueQuestionsBySubject[config.subjectFilter].orEmpty()
            }
            config.mode == GameMode.ARENA_TKA -> {
                bank.allUniqueQuestions.filter { it.isTka }
            }
            else -> {
                bank.allUniqueQuestions
            }
        }

        var filtered = pool
        if (config.materiFilter != null) {
            filtered = filtered.filter { it.materi == config.materiFilter }
        }
        if (config.difficultyFilter != null) {
            filtered = filtered.filter {
                it.tingkatKesulitan.equals(config.difficultyFilter, ignoreCase = true)
            }
        }
        if (filtered.isEmpty()) {
            filtered = pool
        }

        // For Tantangan Kilat, give a generous shuffled deck up to 40 unique questions
        if (config.mode == GameMode.TANTANGAN_KILAT) {
            return filtered.shuffled().take(40)
        }

        // For Simulasi US mixed all subjects, balance proportionally across all 8 subjects
        if (config.mode == GameMode.SIMULASI_US && config.subjectFilter == null && config.materiFilter == null) {
            val bySubj = filtered.groupBy { it.mataPelajaran }
            val balanced = mutableListOf<Question>()
            val perSubj = (config.questionCount / bySubj.size.coerceAtLeast(1)).coerceAtLeast(1)
            bySubj.values.forEach { qs ->
                balanced.addAll(qs.shuffled().take(perSubj))
            }
            val remaining = filtered.filter { it !in balanced }.shuffled()
            balanced.addAll(remaining.take((config.questionCount - balanced.size).coerceAtLeast(0)))
            return balanced.shuffled().take(config.questionCount)
        }

        return filtered.shuffled().take(config.questionCount.coerceAtMost(filtered.size))
    }

    companion object {
        private val preferredOrder = listOf(
            "Bahasa Indonesia",
            "Matematika",
            "IPAS",
            "Pendidikan Pancasila",
            "Bahasa Inggris",
            "PJOK",
            "Seni Budaya",
            "Muatan Lokal",
        )
        private val optionRefRegex = Regex("\\b([Pp]ilihan)\\s+[A-D]\\b")
        private val englishReadRegex = Regex("^Read:\\s*['\"](.+?)['\"]\\s*(.+)$")
    }
}
