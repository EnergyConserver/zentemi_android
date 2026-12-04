package com.example.padifeni_android.domain.model

/**
 * Niveles de dificultad disponibles al crear una sesión de juego.
 *
 * @property backendSlug Identificador enviado en `POST v1/gamesession/`.
 * @property labelEs Etiqueta mostrada en la interfaz en español.
 */
enum class GameDifficulty(val backendSlug: String, val labelEs: String) {
    EASY("easy", "Fácil"),
    MEDIUM("medium", "Medio"),
    HARD("hard", "Difícil"),
    EXTREME("extreme", "Extremo");

    companion object {
        /** Resuelve la dificultad a partir de su etiqueta en español; usa [MEDIUM] por defecto. */
        fun fromLabel(label: String): GameDifficulty =
            entries.firstOrNull { it.labelEs.equals(label, ignoreCase = true) } ?: MEDIUM
    }
}

/**
 * Secciones temáticas de vocabulario válidas para filtrar rondas de una partida.
 *
 * @property backendSlug Slug esperado por el backend en `selected_sections`.
 * @property labelEs Nombre de categoría mostrado al usuario en la UI.
 */
enum class GameSection(
    val backendSlug: String,
    val labelEs: String
) {
    FOOD("food", "Alimentos"),
    FRUITS_VEGETABLES_PLANTS("fruits_vegetables_plants", "Frutas y plantas"),
    ANIMALS("animals", "Animales"),
    KINSHIP("kinship", "Familia"),
    ADJECTIVES_COLORS("adjectives_colors", "Adjetivos/Colores"),
    NUMBERS("numbers", "Números"),
    OBJECTS("objects", "Objetos"),
    BODY("body", "Cuerpo"),
    WEATHER("weather", "Clima");

    companion object {
        /** Devuelve las etiquetas únicas disponibles en UI anteponiendo `"Todas"`. */
        fun availableUiLabels(): List<String> =
            listOf("Todas") + entries.map { it.labelEs }.distinct()

        /**
         * Convierte las etiquetas seleccionadas en UI a la lista única de slugs del backend.
         * Si incluye `"Todas"`, devuelve todos los slugs activos.
         */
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