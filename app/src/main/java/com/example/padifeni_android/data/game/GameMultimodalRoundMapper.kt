package com.example.padifeni_android.data.game

import com.example.padifeni_android.data.local.LocalMediaRepository
import java.text.Normalizer
import java.util.Locale

/**
 * Entrada simplificada del catálogo local de vocabulario usada para resolver rondas multimodales.
 */
data class GameCatalogEntry(
    val id: String,
    val spanish: String,
    val yuhmu: String,
    val contentSection: String
)

/** Tipo de recurso gráfico o textual final que renderizará la UI de partida. */
enum class GameDisplayMediaType {
    TEXT,
    IMAGE,
    AUDIO
}

/** Modalidad semántica interna asignada a una pregunta o carta durante el mapeo de ronda. */
enum class GameContentModality {
    IMAGE,
    AUDIO,
    TEXT_SPANISH,
    TEXT_YUHMU
}

/** Pregunta enriquecida tras resolver su entrada en el catálogo local. */
data class MappedRoundQuestion(
    val content: String,
    val displayType: GameDisplayMediaType,
    val modality: GameContentModality
)

/** Carta de respuesta enriquecida tras aplicar el contrato de modalidades permitidas. */
data class MappedRoundAnswer(
    val id: String,
    val content: String,
    val displayType: GameDisplayMediaType,
    val modality: GameContentModality
)

/** Resultado completo del mapeo multimodal de una ronda de juego. */
data class MappedGameRound(
    val question: MappedRoundQuestion,
    val answers: List<MappedRoundAnswer>
)

/**
 * Motor determinista que enriquece las rondas recibidas por WebSocket cruzándolas con el catálogo
 * local de Aprende y con los recursos multimedia empaquetados en el APK.
 *
 * @property mediaRepository Resolutor de imágenes (`img_<uuid>`) y audios (`audio_<uuid>`).
 */
class GameMultimodalRoundMapper internal constructor(
    catalog: List<GameCatalogEntry>,
    private val imageExists: (String) -> Boolean,
    private val audioExists: (String) -> Boolean
) {
    constructor(
        catalog: List<GameCatalogEntry>,
        mediaRepository: LocalMediaRepository
    ) : this(
        catalog = catalog,
        imageExists = { itemId -> mediaRepository.imageId(itemId) != null },
        audioExists = { itemId -> mediaRepository.audioId(itemId) != null }
    )
    private val byId: Map<String, GameCatalogEntry> =
        catalog.filter { it.id.isNotBlank() }.associateBy { it.id.trim().lowercase(Locale.ROOT) }

    private val byNormalizedSpanish: Map<String, List<GameCatalogEntry>> =
        catalog.groupBy { normalizeText(it.spanish) }.filterKeys { it.isNotBlank() }

    private val byNormalizedYuhmu: Map<String, List<GameCatalogEntry>> =
        catalog.groupBy { normalizeText(it.yuhmu) }.filterKeys { it.isNotBlank() }

    /**
     * Transforma la pregunta y opciones crudas de la ronda [roundNumber] en [MappedGameRound].
     * Usa una semilla FNV-1a derivada de `"$sessionId:$roundNumber"` para garantizar determinismo.
     */
    fun mapRound(
        sessionId: String,
        roundNumber: Int,
        questionContent: String,
        questionBackendType: String,
        answers: List<Triple<String, String, String>>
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

        val resolvedAnswers = answers.mapIndexed { index, (answerId, answerContent, answerBackendType) ->
            val entry = resolvedAnswersEntries.getOrNull(index)
                ?: resolveEntry(answerContent, preferredSection = questionEntry?.contentSection)
            AnswerResolution(
                id = answerId,
                rawContent = answerContent,
                backendType = answerBackendType,
                entry = entry
            )
        }

        val answerModality = pickRoundAnswerModality(
            resolvedAnswers = resolvedAnswers,
            questionModality = mappedQuestion.modality,
            rng = rng
        )

        val mappedAnswers = resolvedAnswers.map { resolved ->
            buildAnswer(
                id = resolved.id,
                entry = resolved.entry,
                rawContent = resolved.rawContent,
                modality = answerModality
            )
        }

        return MappedGameRound(
            question = mappedQuestion,
            answers = mappedAnswers
        )
    }

    private fun allowedAnswerModalitiesFor(questionModality: GameContentModality): List<GameContentModality> {
        return when (questionModality) {
            GameContentModality.IMAGE -> listOf(GameContentModality.TEXT_YUHMU)
            GameContentModality.TEXT_YUHMU -> listOf(
                GameContentModality.TEXT_SPANISH,
                GameContentModality.IMAGE
            )
            GameContentModality.TEXT_SPANISH -> listOf(GameContentModality.TEXT_YUHMU)
            GameContentModality.AUDIO -> listOf(
                GameContentModality.IMAGE,
                GameContentModality.TEXT_SPANISH,
                GameContentModality.TEXT_YUHMU
            )
        }
    }

    private fun isModalityUsableForEntry(
        modality: GameContentModality,
        entry: GameCatalogEntry?,
        rawContent: String
    ): Boolean {
        return when (modality) {
            GameContentModality.IMAGE -> entry != null && hasImage(entry.id)
            GameContentModality.AUDIO -> entry != null && hasAudio(entry.id)
            GameContentModality.TEXT_SPANISH ->
                (entry?.spanish?.isNotBlank() == true) ||
                        (entry == null && safeTextOrFallback(rawContent, null).isNotBlank())
            GameContentModality.TEXT_YUHMU ->
                (entry?.yuhmu?.isNotBlank() == true) ||
                        (entry == null && safeTextOrFallback(rawContent, null).isNotBlank())
        }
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
        val normalizedBackend = backendType.trim().lowercase(Locale.ROOT)

        when (normalizedBackend) {
            "audio" -> {
                if (entry != null && hasAudio(entry.id)) {
                    return GameContentModality.AUDIO
                }
            }
            "image" -> {
                if (entry != null && hasImage(entry.id)) {
                    return GameContentModality.IMAGE
                }
            }
            "text" -> {
                val textPool = buildList {
                    if (entry?.yuhmu?.isNotBlank() == true) add(GameContentModality.TEXT_YUHMU to 2)
                    if (entry?.spanish?.isNotBlank() == true) add(GameContentModality.TEXT_SPANISH to 2)
                }
                if (textPool.isNotEmpty()) {
                    return rng.weightedPick(textPool)
                }
            }
        }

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

        return if (weightedPool.isNotEmpty()) {
            rng.weightedPick(weightedPool)
        } else {
            GameContentModality.TEXT_SPANISH
        }
    }

    private data class AnswerResolution(
        val id: String,
        val rawContent: String,
        val backendType: String,
        val entry: GameCatalogEntry?
    )

    private fun pickRoundAnswerModality(
        resolvedAnswers: List<AnswerResolution>,
        questionModality: GameContentModality,
        rng: SeededRandom
    ): GameContentModality {
        val contractAllowed = allowedAnswerModalitiesFor(questionModality)
            .filter { it != GameContentModality.AUDIO }

        val usableForAll = contractAllowed.filter { modality ->
            resolvedAnswers.isNotEmpty() && resolvedAnswers.all { resolved ->
                isModalityUsableForEntry(modality, resolved.entry, resolved.rawContent)
            }
        }

        val pool = usableForAll
            .ifEmpty { contractAllowed.filter { it != GameContentModality.IMAGE } }
            .ifEmpty { contractAllowed }

        val allBackendImage = resolvedAnswers.isNotEmpty() &&
            resolvedAnswers.all { resolved ->
                resolved.backendType.trim().lowercase(Locale.ROOT) == "image"
            }
        if (allBackendImage &&
            GameContentModality.IMAGE in pool &&
            rng.nextInt(100) < 75
        ) {
            return GameContentModality.IMAGE
        }

        return pool[rng.nextInt(pool.size)]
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

    private fun hasImage(itemId: String): Boolean = imageExists(itemId)
    private fun hasAudio(itemId: String): Boolean = audioExists(itemId)

    private fun normalizeText(value: String): String {
        val lower = value.trim().lowercase(Locale.ROOT)
        val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("\\s+"), " ")
    }

    private fun seedFor(sessionId: String, roundNumber: Int): Long {
        val input = "$sessionId:$roundNumber".toByteArray(Charsets.UTF_8)
        var hash = -0x340d631b7bdaddeL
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