package com.notes.presentation.notelist

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.notes.domain.model.Note
import com.notes.domain.usecase.AddNoteUseCase
import com.notes.domain.usecase.DeleteNoteUseCase
import com.notes.domain.usecase.GetNotesUseCase
import com.notes.domain.usecase.NoteUseCases
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: NoteListViewModel
    private lateinit var noteUseCases: NoteUseCases
    private lateinit var getNotesUseCase: GetNotesUseCase
    private lateinit var deleteNoteUseCase: DeleteNoteUseCase
    private lateinit var addNoteUseCase: AddNoteUseCase

    private val testNotes = listOf(
        Note(id = 1, title = "Note 1", content = "Content 1", timestamp = 3000L, color = 0),
        Note(id = 2, title = "Note 2", content = "Content 2", timestamp = 1000L, color = 1)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getNotesUseCase = mockk()
        deleteNoteUseCase = mockk(relaxed = true)
        addNoteUseCase = mockk(relaxed = true)

        every { getNotesUseCase(any()) } returns flowOf(testNotes)

        noteUseCases = NoteUseCases(
            getNotes = getNotesUseCase,
            getNoteById = mockk(),
            addNote = addNoteUseCase,
            deleteNote = deleteNoteUseCase
        )
        viewModel = NoteListViewModel(noteUseCases)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state loads notes`() = runTest {
        advanceUntilIdle()
        viewModel.state.test {
            val state = awaitItem()
            assertThat(state.notes).hasSize(2)
        }
    }

    @Test
    fun `toggle order section visibility`() = runTest {
        advanceUntilIdle()
        viewModel.onEvent(NoteListEvent.ToggleOrderSection)
        advanceUntilIdle()

        viewModel.state.test {
            assertThat(awaitItem().isOrderSectionVisible).isTrue()
        }
    }

    @Test
    fun `search query updates state`() = runTest {
        advanceUntilIdle()
        viewModel.onEvent(NoteListEvent.SearchQueryChanged("test"))
        advanceUntilIdle()

        viewModel.state.test {
            assertThat(awaitItem().searchQuery).isEqualTo("test")
        }
    }

    @Test
    fun `delete note calls use case`() = runTest {
        advanceUntilIdle()
        viewModel.onEvent(NoteListEvent.DeleteNote(testNotes[0]))
        advanceUntilIdle()

        coVerify { deleteNoteUseCase(testNotes[0]) }
    }

    @Test
    fun `restore note calls add use case`() = runTest {
        advanceUntilIdle()
        viewModel.onEvent(NoteListEvent.DeleteNote(testNotes[0]))
        advanceUntilIdle()
        viewModel.onEvent(NoteListEvent.RestoreNote)
        advanceUntilIdle()

        coVerify { addNoteUseCase(testNotes[0]) }
    }
}
