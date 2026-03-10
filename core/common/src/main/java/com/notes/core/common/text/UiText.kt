package com.notes.core.common.text

/**
 * Type-safe representation of text that can be resolved in a UI context.
 *
 * Allows domain and presentation layers to produce user-facing strings without
 * depending on Android's `Context`. The UI layer resolves the actual text when
 * rendering.
 *
 * - [DynamicString]: A plain string value, useful for server-provided or computed text.
 * - [StringResource]: An Android string resource ID with optional format arguments,
 *   resolved at display time via `context.getString(resId, *args)`.
 */
sealed class UiText {
    /** A hardcoded string value. */
    data class DynamicString(
        val value: String,
    ) : UiText()

    /** An Android string resource that is resolved at display time. */
    data class StringResource(
        val resId: Int,
        val args: List<Any> = emptyList(),
    ) : UiText()
}
