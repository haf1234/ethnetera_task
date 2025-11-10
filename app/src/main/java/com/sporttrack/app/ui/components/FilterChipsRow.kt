package com.sporttrack.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.R

@Composable
fun FilterChipsRow(
	selected: FilterType,
	onSelect: (FilterType) -> Unit,
	modifier: Modifier = Modifier
) {
	Row(
		modifier = modifier.padding(end = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		RoundedFilterChip(
			labelResId = R.string.filter_all,
			selected = selected == FilterType.All,
			onClick = { onSelect(FilterType.All) },
			cornerRadius = 20.dp
		)
		RoundedFilterChip(
			labelResId = R.string.filter_local,
			selected = selected == FilterType.Local,
			onClick = { onSelect(FilterType.Local) },
			cornerRadius = 20.dp
		)
		RoundedFilterChip(
			labelResId = R.string.filter_remote,
			selected = selected == FilterType.Remote,
			onClick = { onSelect(FilterType.Remote) },
			cornerRadius = 20.dp
		)
	}
}


