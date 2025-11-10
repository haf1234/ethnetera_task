package com.sporttrack.app.ui.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sporttrack.app.R
import com.sporttrack.app.domain.model.StorageType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageSelector(
	value: StorageType,
	onValueChange: (StorageType) -> Unit,
	modifier: Modifier = Modifier
) {
	var expanded by remember { mutableStateOf(false) }
	ExposedDropdownMenuBox(
		expanded = expanded,
		onExpandedChange = { expanded = !expanded }
	) {
		OutlinedTextField(
			readOnly = true,
			value = if (value == StorageType.Local) stringResource(id = R.string.storage_local) else stringResource(id = R.string.storage_remote),
			onValueChange = {},
			label = { Text(stringResource(id = R.string.label_storage)) },
			trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
			modifier = modifier.menuAnchor()
		)
		DropdownMenu(
			expanded = expanded,
			onDismissRequest = { expanded = false }
		) {
			DropdownMenuItem(
				text = { Text(stringResource(id = R.string.storage_local)) },
				onClick = {
					onValueChange(StorageType.Local)
					expanded = false
				}
			)
			DropdownMenuItem(
				text = { Text(stringResource(id = R.string.storage_remote)) },
				onClick = {
					onValueChange(StorageType.Remote)
					expanded = false
				}
			)
		}
	}
}


