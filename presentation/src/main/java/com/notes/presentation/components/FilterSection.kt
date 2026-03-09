package com.notes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notes.domain.model.NoteCategory
import com.notes.domain.model.NoteFilter
import com.notes.presentation.R

@Composable
fun FilterSection(
    activeFilter: NoteFilter,
    onFilterChange: (NoteFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = activeFilter is NoteFilter.All,
                onClick = { onFilterChange(NoteFilter.All) },
                label = { Text(stringResource(R.string.all)) },
                leadingIcon =
                    if (activeFilter is NoteFilter.All) {
                        { Icon(Icons.Default.SelectAll, contentDescription = null, tint = Color.White) }
                    } else {
                        null
                    },
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                    ),
            )
        }
        item {
            FilterChip(
                selected = activeFilter is NoteFilter.Favorites,
                onClick = { onFilterChange(NoteFilter.Favorites) },
                label = { Text(stringResource(R.string.favorites)) },
                leadingIcon =
                    if (activeFilter is NoteFilter.Favorites) {
                        { Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White) }
                    } else {
                        null
                    },
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFE91E63),
                        selectedLabelColor = Color.White,
                    ),
            )
        }
        items(NoteCategory.entries) { category ->
            val isSelected =
                activeFilter is NoteFilter.ByCategory &&
                    (activeFilter as NoteFilter.ByCategory).category == category
            FilterChip(
                selected = isSelected,
                onClick = { onFilterChange(NoteFilter.ByCategory(category)) },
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
