package com.notes.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.notes.data.local.NoteDao
import com.notes.data.local.NoteEntity
import com.notes.domain.model.Note
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class NoteRepositoryImplTest {
    private lateinit var repository: NoteRepositoryImpl
    private lateinit var dao: NoteDao

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        repository = NoteRepositoryImpl(dao)
    }

    @Test
    fun `getNotes returns mapped domain notes`() =
        runTest {
            val entities =
                listOf(
                    NoteEntity(id = 1, title = "Test", content = "Content", timestamp = 1000L, color = 0),
                )
            every { dao.getNotes() } returns flowOf(entities)

            repository.getNotes().test {
                val notes = awaitItem()
                assertThat(notes).hasSize(1)
                assertThat(notes[0].title).isEqualTo("Test")
                assertThat(notes[0]).isInstanceOf(Note::class.java)
                awaitComplete()
            }
        }

    @Test
    fun `getNoteById returns mapped domain note`() =
        runTest {
            val entity = NoteEntity(id = 1, title = "Test", content = "Content", timestamp = 1000L, color = 0)
            coEvery { dao.getNoteById(1) } returns entity

            val result = repository.getNoteById(1)
            assertThat(result).isNotNull()
            assertThat(result?.title).isEqualTo("Test")
        }

    @Test
    fun `getNoteById returns null when not found`() =
        runTest {
            coEvery { dao.getNoteById(99) } returns null

            val result = repository.getNoteById(99)
            assertThat(result).isNull()
        }

    @Test
    fun `insertNote calls dao`() =
        runTest {
            val note = Note(id = 1, title = "Test", content = "Content", timestamp = 1000L, color = 0)
            repository.insertNote(note)
            coVerify(exactly = 1) { dao.insertNote(any()) }
        }

    @Test
    fun `deleteNote calls dao`() =
        runTest {
            val note = Note(id = 1, title = "Test", content = "Content", timestamp = 1000L, color = 0)
            repository.deleteNote(note)
            coVerify(exactly = 1) { dao.deleteNote(any()) }
        }
}
