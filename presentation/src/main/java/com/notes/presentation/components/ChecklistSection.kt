package com.notes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.notes.domain.model.ChecklistItem
import com.notes.presentation.R

@Composable
fun ChecklistSection(
    items: List<ChecklistItem>,
    onAddItem: () -> Unit,
    onToggleItem: (ChecklistItem) -> Unit,
    onUpdateItemText: (ChecklistItem, String) -> Unit,
    onRemoveItem: (ChecklistItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val checkedCount = items.count { it.isChecked }
    val totalCount = items.size

    Column(modifier = modifier) {
        // Header with progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.checklist),
                style = MaterialTheme.typography.titleSmall,
                color = Color.Black.copy(alpha = 0.7f),
            )
            if (totalCount > 0) {
                Text(
                    text = stringResource(R.string.checklist_done, checkedCount, totalCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Black.copy(alpha = 0.5f),
                )
            }
        }

        if (totalCount > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { if (totalCount > 0) checkedCount.toFloat() / totalCount else 0f },
                modifier = Modifier.fillMaxWidth(),
                trackColor = Color.Black.copy(alpha = 0.1f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Checklist items
        items.forEach { item ->
            ChecklistItemRow(
                item = item,
                onToggle = { onToggleItem(item) },
                onTextChange = { text -> onUpdateItemText(item, text) },
                onRemove = { onRemoveItem(item) },
            )
        }

        // Add button
        OutlinedButton(
            onClick = onAddItem,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add_checklist_item),
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.add_item))
        }
    }
}

@Composable
private fun ChecklistItemRow(
    item: ChecklistItem,
    onToggle: () -> Unit,
    onTextChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = item.isChecked,
            onCheckedChange = { onToggle() },
        )
        TextField(
            value = item.text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            textStyle =
                MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isChecked) Color.Black.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.8f),
                ),
            placeholder = {
                Text(
                    stringResource(R.string.item_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black.copy(alpha = 0.3f),
                )
            },
            singleLine = true,
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(32.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.remove_item),
                modifier = Modifier.size(16.dp),
                tint = Color.Black.copy(alpha = 0.4f),
            )
        }
    }
}
