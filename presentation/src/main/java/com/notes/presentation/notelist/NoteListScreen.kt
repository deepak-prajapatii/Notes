package com.notes.presentation.notelist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notes.domain.model.NoteFilter
import com.notes.presentation.R
import com.notes.presentation.components.BiometricHelper
import com.notes.presentation.components.FilterSection
import com.notes.presentation.components.NoteCard
import com.notes.presentation.components.NoteSearchBar
import com.notes.presentation.components.OrderSection
import com.notes.presentation.util.asString
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    onNavigateToAddNote: () -> Unit,
    onNavigateToEditNote: (Long, Int) -> Unit,
    onNavigateToTrash: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    viewModel: NoteListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current

    val filteredNotes =
        if (state.searchQuery.isBlank()) {
            state.notes
        } else {
            state.notes.filter { note ->
                note.title.contains(state.searchQuery, ignoreCase = true) ||
                    note.content.contains(state.searchQuery, ignoreCase = true)
            }
        }

    val pinnedNotes = filteredNotes.filter { it.isPinned }
    val unpinnedNotes = filteredNotes.filter { !it.isPinned }

    val noteMovedToTrash = stringResource(R.string.note_moved_to_trash)
    val undoLabel = stringResource(R.string.undo)
    val authFailedTemplate = stringResource(R.string.authentication_failed)

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.my_notes),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(NoteListEvent.ToggleFilterSection) }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = stringResource(R.string.filter_notes),
                        )
                    }
                    IconButton(onClick = { viewModel.onEvent(NoteListEvent.ToggleOrderSection) }) {
                        Icon(
                            imageVector = Icons.Outlined.Sort,
                            contentDescription = stringResource(R.string.sort_notes),
                        )
                    }
                    IconButton(onClick = onNavigateToTrash) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = stringResource(R.string.trash),
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors =
                    TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddNote,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_note),
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
        ) {
            NoteSearchBar(
                query = state.searchQuery,
                onQueryChange = {
                    viewModel.onEvent(NoteListEvent.SearchQueryChanged(it))
                },
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Filter Section
            AnimatedVisibility(
                visible = state.isFilterSectionVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                FilterSection(
                    activeFilter = state.activeFilter,
                    onFilterChange = { viewModel.onEvent(NoteListEvent.FilterChanged(it)) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                )
            }

            // Order Section
            AnimatedVisibility(
                visible = state.isOrderSectionVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                OrderSection(
                    noteOrder = state.noteOrder,
                    onOrderChange = { viewModel.onEvent(NoteListEvent.Order(it)) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null -> {
                    ErrorContent(
                        error = state.error!!.asString(),
                        onRetry = { viewModel.onEvent(NoteListEvent.Retry) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                filteredNotes.isEmpty() -> {
                    EmptyNotesContent(
                        isSearching = state.searchQuery.isNotBlank(),
                        isFiltering = state.activeFilter !is NoteFilter.All,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .semantics { testTag = "note_list" },
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp),
                    ) {
                        // Pinned section
                        if (pinnedNotes.isNotEmpty()) {
                            item(key = "pinned_header") {
                                Text(
                                    text = stringResource(R.string.pinned),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                )
                            }
                            items(
                                items = pinnedNotes,
                                key = { "pinned_${it.id}" },
                            ) { note ->
                                NoteCardItem(
                                    note = note,
                                    viewModel = viewModel,
                                    snackbarHostState = snackbarHostState,
                                    onNavigateToEditNote = onNavigateToEditNote,
                                    noteMovedToTrash = noteMovedToTrash,
                                    undoLabel = undoLabel,
                                    authFailedTemplate = authFailedTemplate,
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }

                        // Unpinned section
                        if (unpinnedNotes.isNotEmpty() && pinnedNotes.isNotEmpty()) {
                            item(key = "others_header") {
                                Text(
                                    text = stringResource(R.string.others),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                                )
                            }
                        }
                        items(
                            items = unpinnedNotes,
                            key = { "note_${it.id}" },
                        ) { note ->
                            NoteCardItem(
                                note = note,
                                viewModel = viewModel,
                                snackbarHostState = snackbarHostState,
                                onNavigateToEditNote = onNavigateToEditNote,
                                noteMovedToTrash = noteMovedToTrash,
                                undoLabel = undoLabel,
                                authFailedTemplate = authFailedTemplate,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteCardItem(
    note: com.notes.domain.model.Note,
    viewModel: NoteListViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateToEditNote: (Long, Int) -> Unit,
    noteMovedToTrash: String,
    undoLabel: String,
    authFailedTemplate: String,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    NoteCard(
        note = note,
        onDeleteClick = {
            viewModel.onEvent(NoteListEvent.DeleteNote(note))
            scope.launch {
                val result =
                    snackbarHostState.showSnackbar(
                        message = noteMovedToTrash,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short,
                    )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.onEvent(NoteListEvent.RestoreNote)
                }
            }
        },
        onNoteClick = {
            if (note.isLocked) {
                val activity = context as? FragmentActivity
                if (activity != null && BiometricHelper.canAuthenticate(activity)) {
                    BiometricHelper.authenticate(
                        activity = activity,
                        onSuccess = { onNavigateToEditNote(note.id, note.color) },
                        onError = { errorMsg ->
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = String.format(authFailedTemplate, errorMsg),
                                    duration = SnackbarDuration.Short,
                                )
                            }
                        },
                    )
                } else {
                    onNavigateToEditNote(note.id, note.color)
                }
            } else {
                onNavigateToEditNote(note.id, note.color)
            }
        },
        onFavoriteClick = {
            viewModel.onEvent(NoteListEvent.ToggleFavorite(note))
        },
        onPinClick = {
            viewModel.onEvent(NoteListEvent.TogglePin(note))
        },
        modifier = modifier,
    )
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = onRetry) {
                Text(text = stringResource(R.string.retry))
            }
        }
    }
}

@Composable
private fun EmptyNotesContent(
    isSearching: Boolean,
    isFiltering: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.NoteAlt,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text =
                    when {
                        isSearching -> stringResource(R.string.no_notes_found)
                        isFiltering -> stringResource(R.string.no_notes_in_filter)
                        else -> stringResource(R.string.no_notes_yet)
                    },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text =
                    when {
                        isSearching -> stringResource(R.string.try_different_search)
                        isFiltering -> stringResource(R.string.try_different_filter)
                        else -> stringResource(R.string.tap_to_create)
                    },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
