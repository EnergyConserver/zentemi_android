package com.example.padifeni_android

import com.example.padifeni_android.data.repository.AprendeRepositoryImpl
import com.example.padifeni_android.domain.model.GameSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AprendeSectionMappingTest {
    @Test
    fun animalsSectionMapsToAnimalesCategory() {
        assertEquals("Animales", AprendeRepositoryImpl.mapSectionToCategory("animals"))
        assertEquals("Animales", AprendeRepositoryImpl.mapSectionToCategory("ANIMALS"))
    }

    @Test
    fun gameSectionsMatchAprendeCategoriesWithoutRemovedSections() {
        val expectedLabels = listOf(
            "Todas",
            "Alimentos",
            "Animales",
            "Familia",
            "Adjetivos/Colores",
            "Números",
            "Objetos",
            "Cuerpo",
            "Clima"
        )
        assertEquals(expectedLabels, GameSection.availableUiLabels())
        assertFalse(GameSection.availableUiLabels().contains("Frutas y plantas"))
        assertFalse(GameSection.availableUiLabels().contains("Ropa y accesorios"))
        assertFalse(GameSection.availableUiLabels().contains("Artículos"))
        assertFalse(GameSection.availableUiLabels().contains("Verbos"))
    }

    @Test
    fun alimentosCombinesFoodAndFruitsVegetablesPlants() {
        assertEquals(
            listOf("food", "fruits_vegetables_plants"),
            GameSection.toBackendSlugs(listOf("Alimentos"))
        )
        assertEquals("Alimentos", AprendeRepositoryImpl.mapSectionToCategory("food"))
        assertEquals("Alimentos", AprendeRepositoryImpl.mapSectionToCategory("fruits_vegetables_plants"))
    }

    @Test
    fun todasIncludesOnlyActiveBackendSlugs() {
        val allSlugs = GameSection.toBackendSlugs(listOf("Todas"))
        assertEquals(
            listOf(
                "food",
                "fruits_vegetables_plants",
                "animals",
                "kinship",
                "adjectives_colors",
                "numbers",
                "objects",
                "body",
                "weather"
            ),
            allSlugs
        )
        assertFalse(allSlugs.contains("clothing_accessories"))
        assertFalse(allSlugs.contains("articles"))
        assertFalse(allSlugs.contains("verbs"))
        assertFalse(allSlugs.contains("greetings"))
    }

    @Test
    fun gameSectionsIncludeAnimales() {
        assertTrue(GameSection.availableUiLabels().contains("Animales"))
        assertEquals(listOf("animals"), GameSection.toBackendSlugs(listOf("Animales")))
    }
}
