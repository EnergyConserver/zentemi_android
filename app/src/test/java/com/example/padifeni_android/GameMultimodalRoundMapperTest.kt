package com.example.padifeni_android

import com.example.padifeni_android.data.game.GameCatalogEntry
import com.example.padifeni_android.data.game.GameContentModality
import com.example.padifeni_android.data.game.GameDisplayMediaType
import com.example.padifeni_android.data.game.GameMultimodalRoundMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameMultimodalRoundMapperTest {

    private val fullCatalog = listOf(
        GameCatalogEntry("11111111-1111-1111-1111-111111111111", "Perro", "Yo", "animals"),
        GameCatalogEntry("22222222-2222-2222-2222-222222222222", "Gato", "Mixi", "animals"),
        GameCatalogEntry("33333333-3333-3333-3333-333333333333", "Pájaro", "Ts'its'i", "animals")
    )

    private val rawAnswers = listOf(
        Triple("a1", "11111111-1111-1111-1111-111111111111", "text"),
        Triple("a2", "22222222-2222-2222-2222-222222222222", "text"),
        Triple("a3", "33333333-3333-3333-3333-333333333333", "text")
    )

    @Test
    fun textYuhmuQuestionNeverMixesTextAndImageAnswers() {
        val mapper = GameMultimodalRoundMapper(
            catalog = fullCatalog,
            imageExists = { true },
            audioExists = { true }
        )

        var sawAllImages = false
        var sawAllSpanish = false

        for (round in 1..60) {
            val mapped = mapper.mapRound(
                sessionId = "session-yuhmu",
                roundNumber = round,
                questionContent = "11111111-1111-1111-1111-111111111111",
                questionBackendType = "text",
                answers = rawAnswers
            )

            if (mapped.question.modality == GameContentModality.TEXT_YUHMU) {
                val modalities = mapped.answers.map { it.modality }.toSet()
                val displayTypes = mapped.answers.map { it.displayType }.toSet()
                assertEquals("Round $round mixed answer modalities: $modalities", 1, modalities.size)
                assertEquals("Round $round mixed display types: $displayTypes", 1, displayTypes.size)

                val onlyModality = modalities.first()
                assertTrue(
                    "Unexpected modality $onlyModality for TEXT_YUHMU question",
                    onlyModality == GameContentModality.IMAGE || onlyModality == GameContentModality.TEXT_SPANISH
                )
                if (onlyModality == GameContentModality.IMAGE) sawAllImages = true
                if (onlyModality == GameContentModality.TEXT_SPANISH) sawAllSpanish = true
            }
        }

        assertTrue("Expected at least one all-IMAGE round", sawAllImages)
        assertTrue("Expected at least one all-TEXT_SPANISH round", sawAllSpanish)
    }

    @Test
    fun missingImageOnAnyAnswerForcesAllTextAnswers() {
        val idWithoutImage = "33333333-3333-3333-3333-333333333333"
        val mapper = GameMultimodalRoundMapper(
            catalog = fullCatalog,
            imageExists = { id -> id != idWithoutImage },
            audioExists = { true }
        )

        val imageBackendAnswers = rawAnswers.map { (id, content, _) ->
            Triple(id, content, "image")
        }

        for (round in 1..40) {
            val mapped = mapper.mapRound(
                sessionId = "session-partial-img",
                roundNumber = round,
                questionContent = "11111111-1111-1111-1111-111111111111",
                questionBackendType = "text",
                answers = imageBackendAnswers
            )

            val displayTypes = mapped.answers.map { it.displayType }.toSet()
            assertEquals(setOf(GameDisplayMediaType.TEXT), displayTypes)

            val modalities = mapped.answers.map { it.modality }.toSet()
            assertEquals(1, modalities.size)
            assertFalse(GameContentModality.IMAGE in modalities)
        }
    }

    @Test
    fun imageAndSpanishQuestionsAlwaysProduceAllYuhmuTextAnswers() {
        val mapper = GameMultimodalRoundMapper(
            catalog = fullCatalog,
            imageExists = { true },
            audioExists = { true }
        )

        for (round in 1..30) {
            val imageRound = mapper.mapRound(
                sessionId = "session-img",
                roundNumber = round,
                questionContent = "11111111-1111-1111-1111-111111111111",
                questionBackendType = "image",
                answers = rawAnswers
            )
            assertEquals(GameContentModality.IMAGE, imageRound.question.modality)
            assertTrue(imageRound.answers.all { it.modality == GameContentModality.TEXT_YUHMU })
            assertTrue(imageRound.answers.all { it.displayType == GameDisplayMediaType.TEXT })

            val textRound = mapper.mapRound(
                sessionId = "session-text",
                roundNumber = round,
                questionContent = "11111111-1111-1111-1111-111111111111",
                questionBackendType = "text",
                answers = rawAnswers
            )
            if (textRound.question.modality == GameContentModality.TEXT_SPANISH) {
                assertTrue(textRound.answers.all { it.modality == GameContentModality.TEXT_YUHMU })
                assertTrue(textRound.answers.all { it.displayType == GameDisplayMediaType.TEXT })
            }
        }
    }

    @Test
    fun audioQuestionNeverMixesAnswerModalitiesAndNeverUsesAudioAnswers() {
        val mapper = GameMultimodalRoundMapper(
            catalog = fullCatalog,
            imageExists = { true },
            audioExists = { true }
        )

        val seenModalities = mutableSetOf<GameContentModality>()

        for (round in 1..60) {
            val mapped = mapper.mapRound(
                sessionId = "session-audio",
                roundNumber = round,
                questionContent = "11111111-1111-1111-1111-111111111111",
                questionBackendType = "audio",
                answers = rawAnswers
            )
            assertEquals(GameContentModality.AUDIO, mapped.question.modality)

            val modalities = mapped.answers.map { it.modality }.toSet()
            val displayTypes = mapped.answers.map { it.displayType }.toSet()
            assertEquals("Round $round mixed answer modalities: $modalities", 1, modalities.size)
            assertEquals("Round $round mixed display types: $displayTypes", 1, displayTypes.size)
            assertFalse(GameContentModality.AUDIO in modalities)

            seenModalities.addAll(modalities)
        }

        assertTrue(GameContentModality.IMAGE in seenModalities)
        assertTrue(GameContentModality.TEXT_SPANISH in seenModalities)
        assertTrue(GameContentModality.TEXT_YUHMU in seenModalities)
    }
}
