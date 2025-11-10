package com.sporttrack.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sporttrack.app.R

@Composable
fun SportsPickerRow(
	availableSports: List<String>,
	favorites: Set<String>,
	selectedSport: String?,
	onSelect: (String) -> Unit,
	onToggleFavorite: (String) -> Unit,
	onAddSportClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	LazyRow(
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		modifier = modifier.padding(bottom = 4.dp)
	) {
		val fav = favorites
		val nonFav = (availableSports.sorted() - fav)
		val ordered = fav.toList() + nonFav

		items(ordered, key = { it }) { sport ->
			val isFavorite = fav.contains(sport)
			val isSelected = selectedSport == sport
			ElevatedAssistChip(
				onClick = { onSelect(sport) },
				label = { Text(text = sport, maxLines = 1, overflow = TextOverflow.Ellipsis) },
				leadingIcon = {
					IconButton(onClick = { onToggleFavorite(sport) }) {
						Icon(
							imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
							contentDescription = null,
							tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color.Gray
						)
					}
				},
				colors = AssistChipDefaults.elevatedAssistChipColors(
					containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
				)
			)
		}
		item {
			AssistChip(
				onClick = onAddSportClick,
				label = { Text(text = stringResource(id = R.string.action_add)) },
				leadingIcon = { Icon(imageVector = Icons.Outlined.Add, contentDescription = null) },
				colors = AssistChipDefaults.assistChipColors(
					containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
				)
			)
		}
	}
}


