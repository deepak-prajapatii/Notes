package com.notes.domain.usecase

import com.notes.domain.model.InvalidNoteException
import com.notes.domain.model.Note
import com.notes.domain.repository.NoteRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class AddNoteUseCaseTest {
    private lateinit var addNote: AddNoteUseCase
    private lateinit var repository: NoteRepository

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        addNote = AddNoteUseCase(repository)
    }

    @Test(expected = InvalidNoteException::class)
    fun `blank title throws InvalidNoteException`() =
        runTest {
            val note = Note(title = "", content = "Some content", timestamp = 1000L, color = 0)
            addNote(note)
        }

    @Test(expected = InvalidNoteException::class)
    fun `blank content throws InvalidNoteException`() =
        runTest {
            val note = Note(title = "Title", content = "", timestamp = 1000L, color = 0)
            addNote(note)
        }

    @Test
    fun `valid note is inserted`() =
        runTest {
            val note = Note(title = "Title", content = "Content", timestamp = 1000L, color = 0)
            addNote(note)
            coVerify(exactly = 1) { repository.insertNote(note) }
        }
}
