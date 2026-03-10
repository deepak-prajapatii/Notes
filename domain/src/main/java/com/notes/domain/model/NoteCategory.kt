package com.notes.domain.model

/**
 * Categories used to organize notes. Each category has a user-facing [displayName]
 * and a [colorHex] used as the category chip background in the UI.
 *
 * Declared as stable in `presentation/stability-config.txt` for Compose recomposition.
 */
enum class NoteCategory(
    val displayName: String,
    val colorHex: Long,
) {
    PERSONAL("Personal", 0xFF42A5F5),
    WORK("Work", 0xFFEF5350),
    IDEAS("Ideas", 0xFFAB47BC),
    TODO("To-Do", 0xFF66BB6A),
    FINANCE("Finance", 0xFFFFA726),
    HEALTH("Health", 0xFF26C6DA),
    OTHER("Other", 0xFF8D6E63),
    ;

    companion object {
        /** Resolves a category by its [name]. Falls back to [OTHER] if not found. */
        fun fromName(name: String): NoteCategory = entries.find { it.name == name } ?: OTHER
    }
}
