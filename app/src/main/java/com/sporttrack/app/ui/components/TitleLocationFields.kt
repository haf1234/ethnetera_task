package com.sporttrack.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sporttrack.app.R

@Composable
fun TitleLocationFields(
	title: String,
	location: String,
	onTitleChange: (String) -> Unit,
	onLocationChange: (String) -> Unit
) {
	Column {
		OutlinedTextField(
			value = title,
			onValueChange = onTitleChange,
			label = { Text(stringResource(id = R.string.label_title)) },
			modifier = Modifier.fillMaxWidth()
		)
		OutlinedTextField(
			value = location,
			onValueChange = onLocationChange,
			label = { Text(stringResource(id = R.string.label_location)) },
			modifier = Modifier.fillMaxWidth()
		)
	}
}


