package com.sporttrack.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sporttrack.app.R
import com.sporttrack.app.domain.model.StorageType

@Composable
fun StorageIconSelector(
	value: StorageType,
	onValueChange: (StorageType) -> Unit,
	modifier: Modifier = Modifier
) {
	Row(
		modifier = modifier,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		FilterChip(
			selected = value == StorageType.Local,
			onClick = { onValueChange(StorageType.Local) },
			label = { Text(text = stringResource(id = R.string.storage_local)) },
			leadingIcon = { Icon(imageVector = Icons.Filled.Save, contentDescription = null) },
			colors = FilterChipDefaults.filterChipColors(
				selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
			)
		)
		FilterChip(
			selected = value == StorageType.Remote,
			onClick = { onValueChange(StorageType.Remote) },
			label = { Text(text = stringResource(id = R.string.storage_remote)) },
			leadingIcon = { Icon(imageVector = Icons.Filled.Cloud, contentDescription = null) },
			colors = FilterChipDefaults.filterChipColors(
				selectedContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
			)
		)
	}
}


