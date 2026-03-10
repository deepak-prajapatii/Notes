package com.notes.domain.model

/**
 * Sort configuration for the note list, combining a sort field ([Title] or [Date])
 * with a direction ([OrderType]).
 *
 * Declared as stable in `presentation/stability-config.txt` for Compose recomposition.
 */
sealed class NoteOrder(
    val orderType: OrderType,
) {
    class Title(
        orderType: OrderType,
    ) : NoteOrder(orderType)

    class Date(
        orderType: OrderType,
    ) : NoteOrder(orderType)

    fun copy(orderType: OrderType): NoteOrder =
        when (this) {
            is Title -> Title(orderType)
            is Date -> Date(orderType)
        }
}

/** Sort direction: ascending or descending. */
sealed class OrderType {
    data object Ascending : OrderType()

    data object Descending : OrderType()
}
