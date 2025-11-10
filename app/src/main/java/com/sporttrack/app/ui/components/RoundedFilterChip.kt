package com.sporttrack.app.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RoundedFilterChip(
	labelResId: Int,
	selected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	cornerRadius: Dp = 16.dp
) {
	FilterChip(
		selected = selected,
		onClick = onClick,
		label = { Text(text = stringResource(id = labelResId)) },
		shape = RoundedCornerShape(cornerRadius),
		colors = FilterChipDefaults.filterChipColors(
			selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
			selectedLabelColor = MaterialTheme.colorScheme.onSurface
		),
		modifier = modifier
	)
}


