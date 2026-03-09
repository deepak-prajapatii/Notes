package com.notes.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notes.domain.model.Note
import com.notes.presentation.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteCard(
    note: Note,
    onDeleteClick: () -> Unit,
    onNoteClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onPinClick: () -> Unit,
    modifier: Modifier = Modifier,
    checklistTotal: Int = 0,
    checklistChecked: Int = 0,
) {
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDeleteClick()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val color by animateColorAsState(
                targetValue =
                    when (dismissState.targetValue) {
                        SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                        else -> Color.Transparent
                    },
                label = "swipe_bg",
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(color)
                        .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.onError,
                    )
                }
            }
        },
        enableDismissFromStartToEnd = false,
        modifier = modifier,
    ) {
        Card(
            onClick = onNoteClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor = Color(note.color),
                ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
            ) {
                // Title row with action icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (note.isPinned) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = stringResource(R.string.pinned_label),
                                modifier = Modifier.size(16.dp),
                                tint = Color.Black.copy(alpha = 0.7f),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        if (note.isLocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = stringResource(R.string.locked_label),
                                modifier = Modifier.size(16.dp),
                                tint = Color.Black.copy(alpha = 0.7f),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onPinClick,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector =
                                    if (note.isPinned) {
                                        Icons.Default.PushPin
                                    } else {
                                        Icons.Outlined.PushPin
                                    },
                                contentDescription = stringResource(R.string.pin_note),
                                modifier = Modifier.size(18.dp),
                                tint = Color.Black.copy(alpha = 0.6f),
                            )
                        }
                        IconButton(
                            onClick = onFavoriteClick,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector =
                                    if (note.isFavorite) {
                                        Icons.Default.Favorite
                                    } else {
                                        Icons.Outlined.FavoriteBorder
                                    },
                                contentDescription = stringResource(R.string.favorite),
                                modifier = Modifier.size(18.dp),
                                tint =
                                    if (note.isFavorite) {
                                        Color(0xFFE91E63)
                                    } else {
                                        Color.Black.copy(alpha = 0.6f)
                                    },
                            )
                        }
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete_note),
                                modifier = Modifier.size(18.dp),
                                tint = Color.Black.copy(alpha = 0.6f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Content preview (stripped of markdown for display)
                Text(
                    text =
                        if (note.isLocked) {
                            stringResource(R.string.this_note_is_locked)
                        } else {
                            stripMarkdown(note.content)
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black.copy(alpha = if (note.isLocked) 0.4f else 0.7f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom row: category chip + badges + timestamp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = note.category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(note.category.colorHex),
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(note.category.colorHex).copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                        // Checklist progress badge
                        if (checklistTotal > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.08f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckBox,
                                    contentDescription = stringResource(R.string.checklist),
                                    modifier = Modifier.size(12.dp),
                                    tint = Color.Black.copy(alpha = 0.5f),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.checklist_progress, checklistChecked, checklistTotal),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Black.copy(alpha = 0.5f),
                                )
                            }
                        }
                        // Reminder badge
                        if (note.reminderTime != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFFF3E0))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = stringResource(R.string.reminder_set),
                                    modifier = Modifier.size(12.dp),
                                    tint = Color(0xFFE65100),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatTimestamp(note.reminderTime!!),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE65100),
                                )
                            }
                        }
                    }
                    Text(
                        text = formatTimestamp(note.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black.copy(alpha = 0.5f),
                    )
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun stripMarkdown(text: String): String =
    text
        .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
        .replace(Regex("\\*(.+?)\\*"), "$1")
        .replace(Regex("<u>(.+?)</u>"), "$1")
