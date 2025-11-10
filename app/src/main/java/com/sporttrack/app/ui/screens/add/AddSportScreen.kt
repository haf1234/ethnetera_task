package com.sporttrack.app.ui.screens.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sporttrack.app.R
import com.sporttrack.app.ui.components.StorageIconSelector
import com.sporttrack.app.ui.components.TitleLocationFields
import com.sporttrack.app.ui.components.SportsPickerRow
import com.sporttrack.app.ui.components.DurationPicker
import com.sporttrack.app.ui.components.IntensityPicker
import com.sporttrack.app.ui.components.AddSportDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSportScreen(
	viewModel: AddSportViewModel,
	onSaved: () -> Unit,
	onCancel: () -> Unit
) {
	val ui by viewModel.state.collectAsState()
	val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(text = stringResource(id = R.string.screen_add_title)) }
			)
		},
		snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
	) { padding ->
		Box(
			modifier = Modifier
				.fillMaxSize()
				.padding(padding)
		) {
			Column(
				modifier = Modifier
					.fillMaxSize()
					.padding(16.dp),
				verticalArrangement = Arrangement.spacedBy(12.dp)
			) {
			// Top: Title and Location first
			TitleLocationFields(
				title = ui.title,
				location = ui.location,
				onTitleChange = viewModel::updateTitle,
				onLocationChange = viewModel::updateLocation
			)

			// Sports row: favorites first, then others, plus "Add"
			Text(text = stringResource(id = R.string.label_sport), style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
			SportsPickerRow(
				availableSports = ui.availableSports,
				favorites = ui.favoriteSports,
				selectedSport = ui.selectedSport,
				onSelect = viewModel::updateSelectedSport,
				onToggleFavorite = viewModel::toggleFavoriteSport,
				onAddSportClick = viewModel::openAddSportDialog
			)

			// Duration with slider and progress
			DurationPicker(
				minutes = ui.durationSliderMinutes,
				onMinutesChange = viewModel::updateDurationSlider
			)

			// Intensity 1..5
			IntensityPicker(
				level = ui.intensityLevel,
				onLevelChange = viewModel::updateIntensity
			)

			// Bottom: storage selector with icons
			if (ui.isEditing) {
				Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically
				) {
					Text(text = stringResource(id = R.string.label_storage), style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
					val storageText: String = if (ui.targetStorage == com.sporttrack.app.domain.model.StorageType.Local) {
						stringResource(id = R.string.storage_local)
					} else {
						stringResource(id = R.string.storage_remote)
					}
					Text(text = storageText, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
				}
			} else {
			StorageIconSelector(
				value = ui.targetStorage,
				onValueChange = viewModel::updateTargetStorage,
				modifier = Modifier.fillMaxWidth()
			)
			}

			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(12.dp),
				verticalAlignment = Alignment.CenterVertically
			) {
				Button(
					onClick = {
						viewModel.save(onSuccess = onSaved)
					},
					enabled = !ui.isSaving
				) {
					Text(stringResource(id = R.string.action_save))
				}
				Button(
					onClick = onCancel,
					enabled = !ui.isSaving
				) {
					Text(stringResource(id = R.string.action_cancel))
				}
			}
			}
		}
	}

	// Add sport dialog
	AddSportDialog(
		visible = ui.showAddSportDialog,
		name = ui.newSportName,
		onNameChange = viewModel::updateNewSportName,
		onConfirm = viewModel::confirmAddSport,
		onDismiss = viewModel::closeAddSportDialog
	)

	// Error dialog
	val errRes = ui.errorMessageResId
	if (errRes != null) {
		androidx.compose.material3.AlertDialog(
			onDismissRequest = { viewModel.clearError() },
			title = { Text(text = stringResource(id = R.string.dialog_error_title)) },
			text = { Text(text = stringResource(id = errRes)) },
			confirmButton = {
				Button(onClick = { viewModel.clearError() }) {
					Text(text = stringResource(id = android.R.string.ok))
				}
			}
		)
	}
}


