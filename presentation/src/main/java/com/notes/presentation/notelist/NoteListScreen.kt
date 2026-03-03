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
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notes.domain.model.NoteFilter
import com.notes.presentation.components.FilterSection
import com.notes.presentation.components.NoteCard
import com.notes.presentation.components.NoteSearchBar
import com.notes.presentation.components.OrderSection
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.notes.presentation.components.BiometricHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    onNavigateToAddNote: () -> Unit,
    onNavigateToEditNote: (Long, Int) -> Unit,
    onNavigateToTrash: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    viewModel: NoteListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val filteredNotes = if (state.searchQuery.isBlank()) {
        state.notes
    } else {
        state.notes.filter { note ->
            note.title.contains(state.searchQuery, ignoreCase = true) ||
                note.content.contains(state.searchQuery, ignoreCase = true)
        }
    }

    val pinnedNotes = filteredNotes.filter { it.isPinned }
    val unpinnedNotes = filteredNotes.filter { !it.isPinned }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "My Notes",
                        style = MaterialTheme.typography.headlineLarge
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(NoteListEvent.ToggleFilterSection) }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter notes"
                        )
                    }
                    IconButton(onClick = { viewModel.onEvent(NoteListEvent.ToggleOrderSection) }) {
                        Icon(
                            imageVector = Icons.Outlined.Sort,
                            contentDescription = "Sort notes"
                        )
                    }
                    IconButton(onClick = onNavigateToTrash) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Trash"
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddNote,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add note"
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            NoteSearchBar(
                query = state.searchQuery,
                onQueryChange = {
                    viewModel.onEvent(NoteListEvent.SearchQueryChanged(it))
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Filter Section
            AnimatedVisibility(
                visible = state.isFilterSectionVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                FilterSection(
                    activeFilter = state.activeFilter,
                    onFilterChange = { viewModel.onEvent(NoteListEvent.FilterChanged(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            // Order Section
            AnimatedVisibility(
                visible = state.isOrderSectionVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                OrderSection(
                    noteOrder = state.noteOrder,
                    onOrderChange = { viewModel.onEvent(NoteListEvent.Order(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredNotes.isEmpty()) {
                EmptyNotesContent(
                    isSearching = state.searchQuery.isNotBlank(),
                    isFiltering = state.activeFilter !is NoteFilter.All,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTag = "note_list" },
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    // Pinned section
                    if (pinnedNotes.isNotEmpty()) {
                        item(key = "pinned_header") {
                            Text(
                                text = "Pinned",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(
                            items = pinnedNotes,
                            key = { "pinned_${it.id}" }
                        ) { note ->
                            NoteCardItem(
                                note = note,
                                viewModel = viewModel,
                                snackbarHostState = snackbarHostState,
                                onNavigateToEditNote = onNavigateToEditNote,
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                    // Unpinned section
                    if (unpinnedNotes.isNotEmpty() && pinnedNotes.isNotEmpty()) {
                        item(key = "others_header") {
                            Text(
                                text = "Others",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                    }
                    items(
                        items = unpinnedNotes,
                        key = { "note_${it.id}" }
                    ) { note ->
                        NoteCardItem(
                            note = note,
                            viewModel = viewModel,
                            snackbarHostState = snackbarHostState,
                            onNavigateToEditNote = onNavigateToEditNote
                        )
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
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    NoteCard(
        note = note,
        onDeleteClick = {
            viewModel.onEvent(NoteListEvent.DeleteNote(note))
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Note moved to trash",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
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
                                    message = "Authentication failed: $errorMsg",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    )
                } else {
                    // Device doesn't support biometric — allow access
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
        modifier = modifier
    )
}

@Composable
private fun EmptyNotesContent(
    isSearching: Boolean,
    isFiltering: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.NoteAlt,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = when {
                    isSearching -> "No notes found"
                    isFiltering -> "No notes in this filter"
                    else -> "No notes yet"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when {
                    isSearching -> "Try a different search term"
                    isFiltering -> "Try a different filter or create a note"
                    else -> "Tap + to create your first note"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
        }
    }
}
