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
    val labelEs: String,
    val hasContentInDb: Boolean = true
) {
    NUMBERS("numbers", "Números"),
    BODY("body", "Cuerpo"),
    KINSHIP("kinship", "Familia"),
    FRUITS_VEGETABLES_PLANTS("fruits_vegetables_plants", "Frutas y plantas"),
    FOOD("food", "Alimentos"),
    ANIMALS("animals", "Animales"),
    CLOTHING_ACCESSORIES("clothing_accessories", "Ropa y accesorios"),
    OBJECTS("objects", "Objetos"),
    GREETINGS("greetings", "Saludos", hasContentInDb = false),
    VERBS("verbs", "Verbos"),
    ADJECTIVES_COLORS("adjectives_colors", "Colores y adjetivos"),
    WEATHER("weather", "Clima"),
    ARTICLES("articles", "Artículos");

    companion object {
        fun availableUiLabels(): List<String> =
            listOf("Todas") + entries.filter { it.hasContentInDb }.map { it.labelEs }

        fun toBackendSlugs(selectedLabels: List<String>): List<String> {
            if (selectedLabels.any { it.equals("Todas", ignoreCase = true) }) {
                return entries.filter { it.hasContentInDb }.map { it.backendSlug }
            }
            return selectedLabels.mapNotNull { label ->
                entries.firstOrNull { it.labelEs.equals(label, ignoreCase = true) }?.backendSlug
            }.distinct()
        }
    }
}