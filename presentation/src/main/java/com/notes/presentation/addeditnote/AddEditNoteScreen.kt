package com.notes.presentation.addeditnote

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notes.domain.model.Note
import com.notes.presentation.R
import com.notes.presentation.components.CategoryPicker
import com.notes.presentation.components.ChecklistSection
import com.notes.presentation.components.DateTimePickerDialog
import com.notes.presentation.components.FormattingToolbar
import com.notes.presentation.components.ImageAttachmentSection
import com.notes.presentation.util.asString
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditNoteScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddEditNoteViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDateTimePicker by remember { mutableStateOf(false) }

    val backgroundAnimColor by animateColorAsState(
        targetValue = Color(state.color),
        animationSpec = tween(durationMillis = 500),
        label = "bg_color",
    )

    val imagePickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { uri: Uri? ->
            uri?.let {
                viewModel.onEvent(AddEditNoteEvent.AddImage(it.toString()))
            }
        }

    val context = LocalContext.current
    LaunchedEffect(true) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is UiEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.asString(context))
                }
                is UiEffect.SaveNote -> {
                    onNavigateBack()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color.Black.copy(alpha = 0.7f),
                        )
                    }
                },
                actions = {
                    // Lock toggle
                    IconButton(onClick = { viewModel.onEvent(AddEditNoteEvent.ToggleLock) }) {
                        Icon(
                            imageVector = if (state.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription =
                                if (state.isLocked) {
                                    stringResource(R.string.unlock_note)
                                } else {
                                    stringResource(R.string.lock_note)
                                },
                            tint =
                                if (state.isLocked) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Black.copy(alpha = 0.5f)
                                },
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                    ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(AddEditNoteEvent.SaveNote) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.save_note),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(backgroundAnimColor)
                        .padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(backgroundAnimColor)
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
            ) {
                // Color picker row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Note.noteColors.forEach { color ->
                        val isSelected = color == state.color
                        Box(
                            modifier =
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(color))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color =
                                            if (isSelected) {
                                                Color.Black
                                            } else {
                                                Color.Black.copy(alpha = 0.2f)
                                            },
                                        shape = CircleShape,
                                    ).clickable {
                                        viewModel.onEvent(AddEditNoteEvent.ChangeColor(color))
                                    },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category picker
                CategoryPicker(
                    selectedCategory = state.category,
                    onCategorySelected = { viewModel.onEvent(AddEditNoteEvent.ChangeCategory(it)) },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Title field
                TransparentTextField(
                    text = state.title.text,
                    hint = stringResource(state.title.hintResId),
                    isHintVisible = state.title.isHintVisible,
                    onValueChange = { viewModel.onEvent(AddEditNoteEvent.EnteredTitle(it)) },
                    onFocusChange = { viewModel.onEvent(AddEditNoteEvent.ChangeTitleFocus(it)) },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(color = Color.Black),
                    singleLine = true,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Formatting toolbar
                FormattingToolbar(
                    isBold = state.formatting.isBold,
                    isItalic = state.formatting.isItalic,
                    isUnderline = state.formatting.isUnderline,
                    onBoldClick = { viewModel.onEvent(AddEditNoteEvent.ToggleBold) },
                    onItalicClick = { viewModel.onEvent(AddEditNoteEvent.ToggleItalic) },
                    onUnderlineClick = { viewModel.onEvent(AddEditNoteEvent.ToggleUnderline) },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Content field
                TransparentTextField(
                    text = state.content.text,
                    hint = stringResource(state.content.hintResId),
                    isHintVisible = state.content.isHintVisible,
                    onValueChange = { viewModel.onEvent(AddEditNoteEvent.EnteredContent(it)) },
                    onFocusChange = { viewModel.onEvent(AddEditNoteEvent.ChangeContentFocus(it)) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black.copy(alpha = 0.8f)),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Image attachments
                ImageAttachmentSection(
                    images = state.images,
                    onAddImage = { imagePickerLauncher.launch("image/*") },
                    onRemoveImage = { imageId ->
                        viewModel.onEvent(AddEditNoteEvent.RemoveImage(imageId))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Checklist section
                ChecklistSection(
                    items = state.checklistItems,
                    onAddItem = { viewModel.onEvent(AddEditNoteEvent.AddChecklistItem) },
                    onToggleItem = { viewModel.onEvent(AddEditNoteEvent.ToggleChecklistItem(it)) },
                    onUpdateItemText = { item, text ->
                        viewModel.onEvent(AddEditNoteEvent.UpdateChecklistItemText(item, text))
                    },
                    onRemoveItem = { viewModel.onEvent(AddEditNoteEvent.RemoveChecklistItem(it)) },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Reminder section
                ReminderSection(
                    reminderTime = state.reminderTime,
                    onSetReminder = { showDateTimePicker = true },
                    onClearReminder = { viewModel.onEvent(AddEditNoteEvent.ClearReminder) },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // DateTime picker dialog
    if (showDateTimePicker) {
        DateTimePickerDialog(
            onDismiss = { showDateTimePicker = false },
            onDateTimeSelected = { timeMillis ->
                viewModel.onEvent(AddEditNoteEvent.SetReminder(timeMillis))
                showDateTimePicker = false
            },
        )
    }
}

@Composable
private fun ReminderSection(
    reminderTime: Long?,
    onSetReminder: () -> Unit,
    onClearReminder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.reminder_label),
            style = MaterialTheme.typography.titleSmall,
            color = Color.Black.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (reminderTime != null) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF3E0))
                        .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = stringResource(R.string.reminder_set),
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFFE65100),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatReminderTime(reminderTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE65100),
                    )
                }
                IconButton(
                    onClick = onClearReminder,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.clear_reminder),
                        modifier = Modifier.size(18.dp),
                        tint = Color(0xFFE65100),
                    )
                }
            }
        } else {
            OutlinedButton(
                onClick = onSetReminder,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = stringResource(R.string.set_reminder),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.set_reminder))
            }
        }
    }
}

private fun formatReminderTime(timeMillis: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}

@Composable
private fun TransparentTextField(
    text: String,
    hint: String,
    isHintVisible: Boolean,
    onValueChange: (String) -> Unit,
    onFocusChange: (androidx.compose.ui.focus.FocusState) -> Unit,
    textStyle: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
) {
    Box(modifier = modifier) {
        TextField(
            value = text,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = textStyle,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .onFocusChanged { onFocusChange(it) },
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color.Black,
                ),
        )
        if (isHintVisible) {
            Text(
                text = hint,
                style = textStyle.copy(color = Color.Black.copy(alpha = 0.4f)),
                modifier = Modifier.padding(start = 16.dp, top = 16.dp),
            )
        }
    }
}
