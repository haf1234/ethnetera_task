package com.sporttrack.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sporttrack.app.R

@Composable
fun DurationPicker(
	minutes: Int,
	onMinutesChange: (Int) -> Unit
) {
	Column {
		Text(text = stringResource(id = R.string.label_duration), style = MaterialTheme.typography.titleSmall)
		Slider(
			value = minutes.toFloat(),
			onValueChange = { onMinutesChange(it.toInt()) },
			valueRange = 0f..180f,
			steps = 179
		)
		LinearProgressIndicator(progress = { minutes / 180f })
		Text(text = "${minutes} ${stringResource(id = R.string.unit_min)}")
	}
}


