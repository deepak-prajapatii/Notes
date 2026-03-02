package com.notes.presentation.addeditnote

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.notes.domain.model.InvalidNoteException
import com.notes.domain.usecase.AddNoteUseCase
import com.notes.domain.usecase.NoteUseCases
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddEditNoteViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: AddEditNoteViewModel
    private lateinit var noteUseCases: NoteUseCases
    private lateinit var addNoteUseCase: AddNoteUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        addNoteUseCase = mockk(relaxed = true)
        noteUseCases = NoteUseCases(
            getNotes = mockk(),
            getNoteById = mockk(relaxed = true),
            addNote = addNoteUseCase,
            deleteNote = mockk()
        )
        val savedStateHandle = SavedStateHandle(mapOf("noteId" to -1L, "noteColor" to -1))
        viewModel = AddEditNoteViewModel(noteUseCases, savedStateHandle)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `entering title updates state`() = runTest {
        viewModel.onEvent(AddEditNoteEvent.EnteredTitle("My Title"))
        advanceUntilIdle()

        viewModel.noteTitle.test {
            assertThat(awaitItem().text).isEqualTo("My Title")
        }
    }

    @Test
    fun `entering content updates state`() = runTest {
        viewModel.onEvent(AddEditNoteEvent.EnteredContent("My Content"))
        advanceUntilIdle()

        viewModel.noteContent.test {
            assertThat(awaitItem().text).isEqualTo("My Content")
        }
    }

    @Test
    fun `changing color updates state`() = runTest {
        viewModel.onEvent(AddEditNoteEvent.ChangeColor(0xFFFF0000.toInt()))
        advanceUntilIdle()

        viewModel.noteColor.test {
            assertThat(awaitItem()).isEqualTo(0xFFFF0000.toInt())
        }
    }

    @Test
    fun `save with blank title emits error snackbar`() = runTest {
        coEvery { addNoteUseCase(any()) } throws InvalidNoteException("The title of the note can't be empty.")

        viewModel.onEvent(AddEditNoteEvent.SaveNote)
        advanceUntilIdle()

        viewModel.eventFlow.test {
            val event = awaitItem()
            assertThat(event).isInstanceOf(UiEvent.ShowSnackbar::class.java)
        }
    }

    @Test
    fun `save valid note emits SaveNote event`() = runTest {
        viewModel.onEvent(AddEditNoteEvent.EnteredTitle("Title"))
        viewModel.onEvent(AddEditNoteEvent.EnteredContent("Content"))
        viewModel.onEvent(AddEditNoteEvent.SaveNote)
        advanceUntilIdle()

        viewModel.eventFlow.test {
            assertThat(awaitItem()).isInstanceOf(UiEvent.SaveNote::class.java)
        }
    }
}
