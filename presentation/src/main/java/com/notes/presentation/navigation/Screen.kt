package com.notes.presentation.navigation

/** Navigation route definitions for the Compose NavGraph. */
sealed class Screen(
    val route: String,
) {
    data object NoteList : Screen("note_list")

    data object AddEditNote : Screen("add_edit_note")

    data object Trash : Screen("trash")

    data object Settings : Screen("settings")
}
