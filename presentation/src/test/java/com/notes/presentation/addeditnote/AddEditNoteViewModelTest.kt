package com.notes.presentation.addeditnote

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.notes.domain.model.InvalidNoteException
import com.notes.domain.usecase.AddNoteUseCase
import com.notes.domain.usecase.NoteUseCases
import io.mockk.coEvery
import io.mockk.every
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
    private lateinit var context: Context

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = mockk(relaxed = true)
        every { context.getString(any()) } returns "mocked string"
        every { context.getString(any(), any()) } returns "mocked string"
        addNoteUseCase = mockk(relaxed = true)
        noteUseCases =
            NoteUseCases(
                getNotes = mockk(),
                getNoteById = mockk(relaxed = true),
                addNote = addNoteUseCase,
                deleteNote = mockk(),
                toggleFavorite = mockk(),
                togglePin = mockk(),
                toggleLock = mockk(),
                moveToTrash = mockk(),
                restoreFromTrash = mockk(),
                permanentDelete = mockk(),
                addNoteImage = mockk(),
                deleteNoteImage = mockk(),
                getNoteImages = mockk(),
                getChecklistItems = mockk(),
                saveChecklistItem = mockk(relaxed = true),
                deleteChecklistItem = mockk(relaxed = true),
                toggleChecklistItem = mockk(relaxed = true),
                setReminder = mockk(relaxed = true),
                cancelReminder = mockk(relaxed = true),
            )
        val savedStateHandle =
            SavedStateHandle().apply {
                set("noteId", -1L)
                set("noteColor", -1)
            }
        viewModel = AddEditNoteViewModel(noteUseCases, savedStateHandle, context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `entering title updates state`() =
        runTest {
            viewModel.onEvent(AddEditNoteEvent.EnteredTitle("My Title"))
            advanceUntilIdle()

            viewModel.state.test {
                assertThat(awaitItem().title.text).isEqualTo("My Title")
            }
        }

    @Test
    fun `entering content updates state`() =
        runTest {
            viewModel.onEvent(AddEditNoteEvent.EnteredContent("My Content"))
            advanceUntilIdle()

            viewModel.state.test {
                assertThat(awaitItem().content.text).isEqualTo("My Content")
            }
        }

    @Test
    fun `changing color updates state`() =
        runTest {
            viewModel.onEvent(AddEditNoteEvent.ChangeColor(0xFFFF0000.toInt()))
            advanceUntilIdle()

            viewModel.state.test {
                assertThat(awaitItem().color).isEqualTo(0xFFFF0000.toInt())
            }
        }

    @Test
    fun `save with blank title emits error snackbar`() =
        runTest {
            coEvery { addNoteUseCase(any()) } throws InvalidNoteException("The title of the note can't be empty.")

            viewModel.effect.test {
                viewModel.onEvent(AddEditNoteEvent.SaveNote)
                advanceUntilIdle()

                val effect = awaitItem()
                assertThat(effect).isInstanceOf(UiEffect.ShowSnackbar::class.java)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `save valid note emits SaveNote effect`() =
        runTest {
            viewModel.onEvent(AddEditNoteEvent.EnteredTitle("Title"))
            viewModel.onEvent(AddEditNoteEvent.EnteredContent("Content"))

            viewModel.effect.test {
                viewModel.onEvent(AddEditNoteEvent.SaveNote)
                advanceUntilIdle()

                assertThat(awaitItem()).isInstanceOf(UiEffect.SaveNote::class.java)
                cancelAndIgnoreRemainingEvents()
            }
        }
}
