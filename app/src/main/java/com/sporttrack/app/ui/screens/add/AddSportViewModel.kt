package com.sporttrack.app.ui.screens.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.SavedStateHandle
import java.net.URLDecoder
import com.sporttrack.app.R
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import com.sporttrack.app.domain.usecase.SaveSportRecordUseCase
import com.sporttrack.app.domain.usecase.UpdateSportRecordUseCase
import com.sporttrack.app.domain.usecase.DeleteSportRecordUseCase
import com.sporttrack.app.domain.sports.SportsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddSportUiState(
	val title: String,
	val location: String,
	val durationMinutesText: String,
	val targetStorage: StorageType,
	val isSaving: Boolean,
	val errorMessageResId: Int?,
	val isEditing: Boolean,
	val availableSports: List<String>,
	val favoriteSports: Set<String>,
	val selectedSport: String?,
	val showAddSportDialog: Boolean,
	val newSportName: String,
	val durationSliderMinutes: Int,
	val intensityLevel: Int
)

@HiltViewModel
class AddSportViewModel @Inject constructor(
	private val saveUseCase: SaveSportRecordUseCase,
	private val updateUseCase: UpdateSportRecordUseCase,
	private val deleteUseCase: DeleteSportRecordUseCase,
	private val sportsRepository: SportsRepository,
	savedStateHandle: SavedStateHandle
) : ViewModel() {

	private var editingId: String? = null
	private var originalStorage: StorageType? = null
	private val _state: MutableStateFlow<AddSportUiState> = MutableStateFlow(
		AddSportUiState(
			title = "",
			location = "",
			durationMinutesText = "",
			targetStorage = StorageType.Local,
			isSaving = false,
			errorMessageResId = null,
			isEditing = false,
			availableSports = emptyList(),
			favoriteSports = emptySet(),
			selectedSport = null,
			showAddSportDialog = false,
			newSportName = "",
			durationSliderMinutes = 0,
			intensityLevel = 3
		)
	)
	val state = _state.asStateFlow()

	init {
		fun decode(value: String): String {
			return runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)
		}
		val idArg: String? = savedStateHandle.get<String>("id")
		val titleArg: String? = savedStateHandle.get<String>("title")?.let { decode(it) }
		val locationArg: String? = savedStateHandle.get<String>("location")?.let { decode(it) }
		val durationArg: String? = savedStateHandle.get<String>("duration")
		val intensityArg: String? = savedStateHandle.get<String>("intensity")
		val storageArg: String? = savedStateHandle.get<String>("storage")?.let { decode(it) }
		if (idArg != null && titleArg != null && locationArg != null && durationArg != null && storageArg != null) {
			val storageParsed: StorageType = runCatching { StorageType.valueOf(storageArg) }.getOrDefault(StorageType.Local)
			val durationParsed: Int = runCatching { durationArg.toInt() }.getOrDefault(0)
			val intensityParsed: Int = runCatching { (intensityArg ?: "3").toInt() }.getOrDefault(3)
			editingId = idArg
			originalStorage = storageParsed
			_state.value = _state.value.copy(
				title = titleArg,
				location = locationArg,
				durationMinutesText = durationArg,
				targetStorage = storageParsed,
				isEditing = true,
				selectedSport = titleArg,
				durationSliderMinutes = durationParsed,
				intensityLevel = intensityParsed
			)
		}

		// Observe sports and favorites
		viewModelScope.launch {
			sportsRepository.observeSports().collect { list ->
				_state.value = _state.value.copy(availableSports = list)
			}
		}
		viewModelScope.launch {
			sportsRepository.observeFavorites().collect { favs ->
				_state.value = _state.value.copy(favoriteSports = favs)
			}
		}
	}

	fun updateTitle(value: String) {
		_state.value = _state.value.copy(title = value)
	}

	fun updateLocation(value: String) {
		_state.value = _state.value.copy(location = value)
	}

	fun updateDurationText(value: String) {
		_state.value = _state.value.copy(durationMinutesText = value.filter { it.isDigit() }.take(5))
	}

	fun updateTargetStorage(storageType: StorageType) {
		val current: AddSportUiState = _state.value
		if (current.isEditing) return
		_state.value = current.copy(targetStorage = storageType)
	}

	fun updateSelectedSport(name: String) {
		val current: AddSportUiState = _state.value
		_state.value = current.copy(
			selectedSport = name,
			title = if (current.title.isBlank()) name else current.title
		)
	}

	fun openAddSportDialog() {
		_state.value = _state.value.copy(showAddSportDialog = true, newSportName = "")
	}

	fun closeAddSportDialog() {
		_state.value = _state.value.copy(showAddSportDialog = false, newSportName = "")
	}

	fun updateNewSportName(value: String) {
		_state.value = _state.value.copy(newSportName = value)
	}

	fun confirmAddSport() {
		val name: String = _state.value.newSportName.trim()
		if (name.isEmpty()) return
		viewModelScope.launch {
			sportsRepository.addCustomSport(name)
			updateSelectedSport(name)
			closeAddSportDialog()
		}
	}

	fun toggleFavoriteSport(name: String) {
		viewModelScope.launch { sportsRepository.toggleFavorite(name) }
	}

	fun updateDurationSlider(value: Int) {
		_state.value = _state.value.copy(durationSliderMinutes = value, durationMinutesText = value.toString())
	}

	fun updateIntensity(level: Int) {
		val clamped: Int = level.coerceIn(1, 5)
		_state.value = _state.value.copy(intensityLevel = clamped)
	}

	fun save(onSuccess: () -> Unit) {
		val current: AddSportUiState = _state.value
		if (current.title.isBlank() || current.location.isBlank()) {
			_state.value = _state.value.copy(errorMessageResId = R.string.error_fill_all_fields)
			return
		}
		val minutes: Int = current.durationSliderMinutes
		val record = SportRecord(
			id = editingId ?: UUID.randomUUID().toString(),
			title = current.title.trim(),
			location = current.location.trim(),
			durationMinutes = minutes,
			intensityLevel = current.intensityLevel,
			timestampUtcMillis = System.currentTimeMillis(),
			storage = current.targetStorage
		)
		_state.value = _state.value.copy(isSaving = true, errorMessageResId = null)
		// Optimistic navigation: go back immediately, persist in background
		onSuccess()
		viewModelScope.launch {
			val storageChanged: Boolean = current.isEditing && (originalStorage != null && originalStorage != current.targetStorage)
			// Storage change is disabled in edit UI and guarded here; keep path for safety.
			val result: Result<Unit> = if (storageChanged) {
				// Save to new storage first; if successful, delete from original storage.
				val saveResult: Result<Unit> = saveUseCase.execute(record, current.targetStorage)
				if (saveResult.isSuccess) {
					// Best-effort delete; ignore delete failure to avoid losing the newly saved record.
					runCatching {
						val from: StorageType = originalStorage ?: current.targetStorage
						deleteUseCase.execute(record.id, from).getOrThrow()
					}
					Result.success(Unit)
				} else {
					saveResult
				}
			} else {
				if (current.isEditing) {
				updateUseCase.execute(record, current.targetStorage)
			} else {
				saveUseCase.execute(record, current.targetStorage)
				}
			}
			if (result.isFailure) {
				_state.value = _state.value.copy(
					isSaving = false,
					errorMessageResId = R.string.error_save_failed
				)
			} else {
				_state.value = _state.value.copy(isSaving = false)
				if (current.isEditing) {
					originalStorage = current.targetStorage
				}
			}
		}
	}

	fun clearError() {
		_state.value = _state.value.copy(errorMessageResId = null)
	}
}


