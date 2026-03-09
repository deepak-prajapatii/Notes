package com.notes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notes.domain.model.NoteCategory
import com.notes.presentation.R

@Composable
fun CategoryPicker(
    selectedCategory: NoteCategory,
    onCategorySelected: (NoteCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.category),
            style = MaterialTheme.typography.labelLarge,
            color = Color.Black.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(NoteCategory.entries) { category ->
                FilterChip(
                    selected = category == selectedCategory,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category.displayName) },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(category.colorHex),
                            selectedLabelColor = Color.White,
                        ),
                )
            }
        }
    }
}
