package com.notes.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.notes.domain.model.Note
import com.notes.domain.model.NoteOrder
import com.notes.domain.model.OrderType
import com.notes.domain.repository.NoteRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetNotesUseCaseTest {
    private lateinit var getNotes: GetNotesUseCase
    private lateinit var repository: NoteRepository

    private val testNotes =
        listOf(
            Note(id = 1, title = "Banana", content = "Content A", timestamp = 1000L, color = 0),
            Note(id = 2, title = "Apple", content = "Content B", timestamp = 3000L, color = 1),
            Note(id = 3, title = "Cherry", content = "Content C", timestamp = 2000L, color = 2),
        )

    @Before
    fun setUp() {
        repository = mockk()
        every { repository.getNotes() } returns flowOf(testNotes)
        getNotes = GetNotesUseCase(repository)
    }

    @Test
    fun `order by title ascending, correct order`() =
        runTest {
            getNotes(NoteOrder.Title(OrderType.Ascending)).test {
                val notes = awaitItem()
                assertThat(notes).hasSize(3)
                assertThat(notes[0].title).isEqualTo("Apple")
                assertThat(notes[1].title).isEqualTo("Banana")
                assertThat(notes[2].title).isEqualTo("Cherry")
                awaitComplete()
            }
        }

    @Test
    fun `order by title descending, correct order`() =
        runTest {
            getNotes(NoteOrder.Title(OrderType.Descending)).test {
                val notes = awaitItem()
                assertThat(notes[0].title).isEqualTo("Cherry")
                assertThat(notes[1].title).isEqualTo("Banana")
                assertThat(notes[2].title).isEqualTo("Apple")
                awaitComplete()
            }
        }

    @Test
    fun `order by date ascending, correct order`() =
        runTest {
            getNotes(NoteOrder.Date(OrderType.Ascending)).test {
                val notes = awaitItem()
                assertThat(notes[0].timestamp).isEqualTo(1000L)
                assertThat(notes[1].timestamp).isEqualTo(2000L)
                assertThat(notes[2].timestamp).isEqualTo(3000L)
                awaitComplete()
            }
        }

    @Test
    fun `order by date descending, correct order`() =
        runTest {
            getNotes(NoteOrder.Date(OrderType.Descending)).test {
                val notes = awaitItem()
                assertThat(notes[0].timestamp).isEqualTo(3000L)
                assertThat(notes[1].timestamp).isEqualTo(2000L)
                assertThat(notes[2].timestamp).isEqualTo(1000L)
                awaitComplete()
            }
        }
}
