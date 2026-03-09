package com.notes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notes.presentation.R

@Composable
fun FormattingToolbar(
    isBold: Boolean = false,
    isItalic: Boolean = false,
    isUnderline: Boolean = false,
    onBoldClick: () -> Unit,
    onItalicClick: () -> Unit,
    onUnderlineClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(
            onClick = onBoldClick,
            colors =
                IconButtonDefaults.iconButtonColors(
                    containerColor =
                        if (isBold) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                ),
        ) {
            Icon(
                imageVector = Icons.Default.FormatBold,
                contentDescription = stringResource(R.string.bold),
                modifier = Modifier.size(20.dp),
                tint = Color.Black.copy(alpha = 0.7f),
            )
        }
        IconButton(
            onClick = onItalicClick,
            colors =
                IconButtonDefaults.iconButtonColors(
                    containerColor =
                        if (isItalic) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                ),
        ) {
            Icon(
                imageVector = Icons.Default.FormatItalic,
                contentDescription = stringResource(R.string.italic),
                modifier = Modifier.size(20.dp),
                tint = Color.Black.copy(alpha = 0.7f),
            )
        }
        IconButton(
            onClick = onUnderlineClick,
            colors =
                IconButtonDefaults.iconButtonColors(
                    containerColor =
                        if (isUnderline) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                ),
        ) {
            Icon(
                imageVector = Icons.Default.FormatUnderlined,
                contentDescription = stringResource(R.string.underline),
                modifier = Modifier.size(20.dp),
                tint = Color.Black.copy(alpha = 0.7f),
            )
        }
    }
}
