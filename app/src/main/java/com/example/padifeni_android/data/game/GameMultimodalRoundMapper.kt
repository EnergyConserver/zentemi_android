package com.example.padifeni_android.data.game

import com.example.padifeni_android.data.local.LocalMediaRepository
import java.text.Normalizer
import java.util.Locale

data class GameCatalogEntry(
    val id: String,
    val spanish: String,
    val yuhmu: String,
    val contentSection: String
)

enum class GameDisplayMediaType {
    TEXT,
    IMAGE,
    AUDIO
}

enum class GameContentModality {
    IMAGE,
    AUDIO,
    TEXT_SPANISH,
    TEXT_YUHMU
}

data class MappedRoundQuestion(
    val content: String,
    val displayType: GameDisplayMediaType,
    val modality: GameContentModality
)

data class MappedRoundAnswer(
    val id: String,
    val content: String,
    val displayType: GameDisplayMediaType,
    val modality: GameContentModality
)

data class MappedGameRound(
    val question: MappedRoundQuestion,
    val answers: List<MappedRoundAnswer>
)

class GameMultimodalRoundMapper(
    catalog: List<GameCatalogEntry>,
    private val mediaRepository: LocalMediaRepository
) {
    private val byId: Map<String, GameCatalogEntry> =
        catalog.filter { it.id.isNotBlank() }.associateBy { it.id.trim().lowercase(Locale.ROOT) }

    private val byNormalizedSpanish: Map<String, List<GameCatalogEntry>> =
        catalog.groupBy { normalizeText(it.spanish) }.filterKeys { it.isNotBlank() }

    private val byNormalizedYuhmu: Map<String, List<GameCatalogEntry>> =
        catalog.groupBy { normalizeText(it.yuhmu) }.filterKeys { it.isNotBlank() }

    fun mapRound(
        sessionId: String,
        roundNumber: Int,
        questionContent: String,
        questionBackendType: String,
        answers: List<Triple<String, String, String>> // (id, content, backendType)
    ): MappedGameRound {
        val rng = SeededRandom(seedFor(sessionId, roundNumber))

        val resolvedAnswersEntries = answers.map { (_, content, _) ->
            resolveEntry(rawValue = content, preferredSection = null)
        }

        val questionEntry = resolveQuestionEntry(
            rawValue = questionContent,
            answerEntries = resolvedAnswersEntries
        )

        val questionModality = pickQuestionModality(
            entry = questionEntry,
            backendType = questionBackendType,
            rawContent = questionContent,
            rng = rng
        )

        val mappedQuestion = buildQuestion(
            entry = questionEntry,
            rawContent = questionContent,
            modality = questionModality
        )

        val usedAnswerModalities = mutableSetOf<GameContentModality>()
        val mappedAnswers = answers.mapIndexed { index, (answerId, answerContent, answerBackendType) ->
            val entry = resolvedAnswersEntries.getOrNull(index)
                ?: resolveEntry(answerContent, preferredSection = questionEntry?.contentSection)

            val modality = pickAnswerModality(
                entry = entry,
                backendType = answerBackendType,
                rawContent = answerContent,
                questionModality = questionModality,
                usedModalities = usedAnswerModalities,
                rng = rng
            )
            usedAnswerModalities.add(modality)

            buildAnswer(
                id = answerId,
                entry = entry,
                rawContent = answerContent,
                modality = modality
            )
        }

        return MappedGameRound(
            question = mappedQuestion,
            answers = mappedAnswers
        )
    }

    private fun resolveEntry(
        rawValue: String,
        preferredSection: String?
    ): GameCatalogEntry? {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty()) return null

        byId[trimmed.lowercase(Locale.ROOT)]?.let { return it }

        val norm = normalizeText(trimmed)
        val candidates = (byNormalizedYuhmu[norm].orEmpty() + byNormalizedSpanish[norm].orEmpty())
            .distinctBy { it.id }

        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates.first()

        return candidates.maxWithOrNull { a, b ->
            scoreCandidate(a, preferredSection).compareTo(scoreCandidate(b, preferredSection))
        }
    }

    private fun resolveQuestionEntry(
        rawValue: String,
        answerEntries: List<GameCatalogEntry?>
    ): GameCatalogEntry? {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty()) return null

        byId[trimmed.lowercase(Locale.ROOT)]?.let { return it }

        val norm = normalizeText(trimmed)
        val candidates = (byNormalizedYuhmu[norm].orEmpty() + byNormalizedSpanish[norm].orEmpty())
            .distinctBy { it.id }

        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates.first()

        val preferredSection = answerEntries.firstNotNullOfOrNull { it?.contentSection?.takeIf(String::isNotBlank) }
        return candidates.maxWithOrNull { a, b ->
            scoreCandidate(a, preferredSection).compareTo(scoreCandidate(b, preferredSection))
        }
    }

    private fun scoreCandidate(entry: GameCatalogEntry, preferredSection: String?): Int {
        var score = 0
        if (!preferredSection.isNullOrBlank() &&
            entry.contentSection.equals(preferredSection, ignoreCase = true)
        ) {
            score += 10
        }
        if (hasImage(entry.id)) score += 3
        if (hasAudio(entry.id)) score += 2
        return score
    }

    private fun pickQuestionModality(
        entry: GameCatalogEntry?,
        backendType: String,
        rawContent: String,
        rng: SeededRandom
    ): GameContentModality {
        val weightedPool = mutableListOf<Pair<GameContentModality, Int>>()

        if (entry != null && hasAudio(entry.id)) {
            weightedPool.add(GameContentModality.AUDIO to 3)
        }
        if (entry != null && hasImage(entry.id)) {
            weightedPool.add(GameContentModality.IMAGE to 3)
        }
        if (entry != null) {
            if (entry.spanish.isNotBlank()) weightedPool.add(GameContentModality.TEXT_SPANISH to 1)
            if (entry.yuhmu.isNotBlank()) weightedPool.add(GameContentModality.TEXT_YUHMU to 1)
        } else if (rawContent.isNotBlank()) {
            weightedPool.add(GameContentModality.TEXT_SPANISH to 1)
        }

        if (weightedPool.isEmpty()) {
            return GameContentModality.TEXT_SPANISH
        }

        // Si el backend pidió explícitamente audio o imagen y el ítem SÍ tiene el recurso local,
        // respetamos el recurso disponible o sorteamos dentro del pool válido.
        val normalizedBackend = backendType.trim().lowercase(Locale.ROOT)
        if (normalizedBackend == "audio" && entry != null && hasAudio(entry.id) && rng.nextInt(100) < 70) {
            return GameContentModality.AUDIO
        }
        if (normalizedBackend == "image" && entry != null && hasImage(entry.id) && rng.nextInt(100) < 70) {
            return GameContentModality.IMAGE
        }

        return rng.weightedPick(weightedPool)
    }

    /**
     * Regla estricta para Android: NUNCA devolver GameContentModality.AUDIO en cartas de respuesta.
     */
    private fun pickAnswerModality(
        entry: GameCatalogEntry?,
        backendType: String,
        rawContent: String,
        questionModality: GameContentModality,
        usedModalities: Set<GameContentModality>,
        rng: SeededRandom
    ): GameContentModality {
        val allowed = mutableListOf<GameContentModality>()

        if (entry != null && hasImage(entry.id) && questionModality != GameContentModality.IMAGE) {
            allowed.add(GameContentModality.IMAGE)
        }
        if (entry != null && entry.spanish.isNotBlank()) {
            allowed.add(GameContentModality.TEXT_SPANISH)
        }
        if (entry != null && entry.yuhmu.isNotBlank()) {
            allowed.add(GameContentModality.TEXT_YUHMU)
        }

        // Nunca permitir AUDIO en cartas de respuesta
        allowed.remove(GameContentModality.AUDIO)

        val distinctFromQuestion = allowed.filter { it != questionModality }
        val pool = if (distinctFromQuestion.isNotEmpty()) distinctFromQuestion else allowed

        if (pool.isEmpty()) {
            return if (questionModality == GameContentModality.TEXT_SPANISH) {
                GameContentModality.TEXT_YUHMU
            } else {
                GameContentModality.TEXT_SPANISH
            }
        }

        val normalizedBackend = backendType.trim().lowercase(Locale.ROOT)
        if (normalizedBackend == "image" &&
            entry != null &&
            hasImage(entry.id) &&
            questionModality != GameContentModality.IMAGE &&
            GameContentModality.IMAGE in pool &&
            rng.nextInt(100) < 75
        ) {
            return GameContentModality.IMAGE
        }

        val unusedPool = pool.filter { it !in usedModalities }
        val finalCandidates = if (unusedPool.isNotEmpty()) unusedPool else pool
        return finalCandidates[rng.nextInt(finalCandidates.size)]
    }

    private fun buildQuestion(
        entry: GameCatalogEntry?,
        rawContent: String,
        modality: GameContentModality
    ): MappedRoundQuestion {
        return when (modality) {
            GameContentModality.AUDIO -> {
                val id = entry?.id.orEmpty()
                if (id.isNotBlank() && hasAudio(id)) {
                    MappedRoundQuestion(
                        content = id,
                        displayType = GameDisplayMediaType.AUDIO,
                        modality = GameContentModality.AUDIO
                    )
                } else {
                    fallbackQuestionText(entry, rawContent)
                }
            }
            GameContentModality.IMAGE -> {
                val id = entry?.id.orEmpty()
                if (id.isNotBlank() && hasImage(id)) {
                    MappedRoundQuestion(
                        content = id,
                        displayType = GameDisplayMediaType.IMAGE,
                        modality = GameContentModality.IMAGE
                    )
                } else {
                    fallbackQuestionText(entry, rawContent)
                }
            }
            GameContentModality.TEXT_SPANISH -> {
                val text = entry?.spanish?.takeIf { it.isNotBlank() }
                    ?: safeTextOrFallback(rawContent, entry)
                MappedRoundQuestion(
                    content = text,
                    displayType = GameDisplayMediaType.TEXT,
                    modality = GameContentModality.TEXT_SPANISH
                )
            }
            GameContentModality.TEXT_YUHMU -> {
                val text = entry?.yuhmu?.takeIf { it.isNotBlank() }
                    ?: entry?.spanish?.takeIf { it.isNotBlank() }
                    ?: safeTextOrFallback(rawContent, entry)
                MappedRoundQuestion(
                    content = text,
                    displayType = GameDisplayMediaType.TEXT,
                    modality = GameContentModality.TEXT_YUHMU
                )
            }
        }
    }

    private fun buildAnswer(
        id: String,
        entry: GameCatalogEntry?,
        rawContent: String,
        modality: GameContentModality
    ): MappedRoundAnswer {
        return when (modality) {
            GameContentModality.IMAGE -> {
                val itemId = entry?.id.orEmpty()
                if (itemId.isNotBlank() && hasImage(itemId)) {
                    MappedRoundAnswer(
                        id = id,
                        content = itemId,
                        displayType = GameDisplayMediaType.IMAGE,
                        modality = GameContentModality.IMAGE
                    )
                } else {
                    fallbackAnswerText(id, entry, rawContent, GameContentModality.TEXT_SPANISH)
                }
            }
            GameContentModality.TEXT_SPANISH -> {
                fallbackAnswerText(id, entry, rawContent, GameContentModality.TEXT_SPANISH)
            }
            GameContentModality.TEXT_YUHMU,
            GameContentModality.AUDIO -> {
                // AUDIO nunca se emite en respuestas; si llegara aquí, cae a texto yuhmu/español
                fallbackAnswerText(id, entry, rawContent, GameContentModality.TEXT_YUHMU)
            }
        }
    }

    private fun fallbackQuestionText(
        entry: GameCatalogEntry?,
        rawContent: String
    ): MappedRoundQuestion {
        val text = entry?.spanish?.takeIf { it.isNotBlank() }
            ?: entry?.yuhmu?.takeIf { it.isNotBlank() }
            ?: safeTextOrFallback(rawContent, entry)
        return MappedRoundQuestion(
            content = text,
            displayType = GameDisplayMediaType.TEXT,
            modality = GameContentModality.TEXT_SPANISH
        )
    }

    private fun fallbackAnswerText(
        id: String,
        entry: GameCatalogEntry?,
        rawContent: String,
        preferredModality: GameContentModality
    ): MappedRoundAnswer {
        val text = when (preferredModality) {
            GameContentModality.TEXT_YUHMU ->
                entry?.yuhmu?.takeIf { it.isNotBlank() }
                    ?: entry?.spanish?.takeIf { it.isNotBlank() }
                    ?: safeTextOrFallback(rawContent, entry)
            else ->
                entry?.spanish?.takeIf { it.isNotBlank() }
                    ?: entry?.yuhmu?.takeIf { it.isNotBlank() }
                    ?: safeTextOrFallback(rawContent, entry)
        }
        return MappedRoundAnswer(
            id = id,
            content = text,
            displayType = GameDisplayMediaType.TEXT,
            modality = preferredModality
        )
    }

    /**
     * Evita mostrar un UUID crudo como texto si el backend envió un ID de un ítem sin imagen/audio.
     */
    private fun safeTextOrFallback(rawContent: String, entry: GameCatalogEntry?): String {
        val trimmed = rawContent.trim()
        val looksLikeUuid = trimmed.matches(
            Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
        )
        if (!looksLikeUuid && trimmed.isNotEmpty()) return trimmed
        return entry?.spanish?.takeIf { it.isNotBlank() }
            ?: entry?.yuhmu?.takeIf { it.isNotBlank() }
            ?: trimmed
    }

    private fun hasImage(itemId: String): Boolean = mediaRepository.imageId(itemId) != null
    private fun hasAudio(itemId: String): Boolean = mediaRepository.audioId(itemId) != null

    private fun normalizeText(value: String): String {
        val lower = value.trim().lowercase(Locale.ROOT)
        val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("\\s+"), " ")
    }

    private fun seedFor(sessionId: String, roundNumber: Int): Long {
        val input = "$sessionId:$roundNumber".toByteArray(Charsets.UTF_8)
        var hash = -0x340d631b7bdaddeL // FNV-1a 64-bit offset basis
        for (b in input) {
            hash = hash xor (b.toLong() and 0xFFL)
            hash *= 0x100000001b3L
        }
        return hash
    }

    private class SeededRandom(initialSeed: Long) {
        private var state: Long = initialSeed

        fun nextLong(): Long {
            state += -0x61c8864680b583ebL
            var z = state
            z = (z xor (z ushr 30)) * -0x41e76d50840202e3L
            z = (z xor (z ushr 27)) * -0x6c42423c37564549L
            return z xor (z ushr 31)
        }

        fun nextInt(bound: Int): Int {
            if (bound <= 0) return 0
            val r = nextLong() ushr 1
            return (r % bound.toLong()).toInt()
        }

        fun <T> weightedPick(items: List<Pair<T, Int>>): T {
            val total = items.sumOf { it.second.coerceAtLeast(0) }
            if (total <= 0) return items.first().first
            var roll = nextInt(total)
            for ((item, weight) in items) {
                val w = weight.coerceAtLeast(0)
                if (roll < w) return item
                roll -= w
            }
            return items.last().first
        }
    }
}