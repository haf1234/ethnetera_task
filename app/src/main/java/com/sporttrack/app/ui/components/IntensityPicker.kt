package com.sporttrack.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sporttrack.app.R

@Composable
fun IntensityPicker(
	level: Int,
	onLevelChange: (Int) -> Unit
) {
	Column {
		Text(text = stringResource(id = R.string.label_intensity), style = MaterialTheme.typography.titleSmall)
		Slider(
			value = level.toFloat(),
			onValueChange = { onLevelChange(it.toInt()) },
			valueRange = 1f..5f,
			steps = 3,
			colors = SliderDefaults.colors(activeTrackColor = MaterialTheme.colorScheme.secondary)
		)
		Text(
			text = when (level) {
				1 -> stringResource(id = R.string.intensity_light)
				2 -> stringResource(id = R.string.intensity_easy)
				3 -> stringResource(id = R.string.intensity_moderate)
				4 -> stringResource(id = R.string.intensity_hard)
				5 -> stringResource(id = R.string.intensity_very_hard)
				else -> stringResource(id = R.string.intensity_moderate)
			}
		)
	}
}


