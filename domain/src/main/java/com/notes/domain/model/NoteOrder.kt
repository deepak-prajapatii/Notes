package com.notes.domain.model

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

sealed class OrderType {
    data object Ascending : OrderType()

    data object Descending : OrderType()
}
