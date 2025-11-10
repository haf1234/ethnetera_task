package com.sporttrack.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sporttrack.app.R

@Composable
fun AddSportDialog(
	visible: Boolean,
	name: String,
	onNameChange: (String) -> Unit,
	onConfirm: () -> Unit,
	onDismiss: () -> Unit
) {
	if (!visible) return
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(text = stringResource(id = R.string.dialog_add_sport_title)) },
		text = {
			OutlinedTextField(
				value = name,
				onValueChange = onNameChange,
				label = { Text(text = stringResource(id = R.string.hint_sport_name)) },
				modifier = Modifier.fillMaxWidth()
			)
		},
		confirmButton = {
			Button(onClick = onConfirm) { Text(text = stringResource(id = R.string.action_save)) }
		},
		dismissButton = {
			Button(onClick = onDismiss) { Text(text = stringResource(id = R.string.action_cancel)) }
		}
	)
}


