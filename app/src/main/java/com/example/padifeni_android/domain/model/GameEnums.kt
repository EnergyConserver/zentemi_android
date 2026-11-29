package com.example.padifeni_android.domain.model

enum class GameDifficulty(val backendSlug: String, val labelEs: String) {
    EASY("easy", "Fácil"),
    MEDIUM("medium", "Medio"),
    HARD("hard", "Difícil"),
    EXTREME("extreme", "Extremo");

    companion object {
        fun fromLabel(label: String): GameDifficulty =
            entries.firstOrNull { it.labelEs.equals(label, ignoreCase = true) } ?: MEDIUM
    }
}

enum class GameSection(
    val backendSlug: String,
    val labelEs: String
) {
    FOOD("food", "Alimentos"),
    FRUITS_VEGETABLES_PLANTS("fruits_vegetables_plants", "Alimentos"),
    ANIMALS("animals", "Animales"),
    KINSHIP("kinship", "Familia"),
    ADJECTIVES_COLORS("adjectives_colors", "Adjetivos/Colores"),
    NUMBERS("numbers", "Números"),
    OBJECTS("objects", "Objetos"),
    BODY("body", "Cuerpo"),
    WEATHER("weather", "Clima");

    companion object {
        fun availableUiLabels(): List<String> =
            listOf("Todas") + entries.map { it.labelEs }.distinct()

        fun toBackendSlugs(selectedLabels: List<String>): List<String> {
            if (selectedLabels.any { it.equals("Todas", ignoreCase = true) }) {
                return entries.map { it.backendSlug }.distinct()
            }
            return selectedLabels.flatMap { label ->
                entries
                    .filter { it.labelEs.equals(label, ignoreCase = true) }
                    .map { it.backendSlug }
            }.distinct()
        }
    }
}