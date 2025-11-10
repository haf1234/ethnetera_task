package com.sporttrack.app.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import com.sporttrack.app.domain.usecase.ObserveSportRecordsUseCase
import com.sporttrack.app.domain.usecase.DeleteSportRecordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine

data class SportListUiState(
	val records: List<SportRecord>,
	val filter: FilterType,
	val isLoading: Boolean
)

@HiltViewModel
class SportListViewModel @Inject constructor(
	private val observeUseCase: ObserveSportRecordsUseCase,
	private val deleteUseCase: DeleteSportRecordUseCase
) : ViewModel() {

	private val _filter: MutableStateFlow<FilterType> = MutableStateFlow(FilterType.All)
	val filter: StateFlow<FilterType> = _filter.asStateFlow()

	private val refreshTick: MutableStateFlow<Long> = MutableStateFlow(0L)
	private val refreshHistory: ArrayDeque<Long> = ArrayDeque()
	private val oneMinuteMs: Long = 60_000
	private val refreshLimit: Int = 5

	val state: StateFlow<SportListUiState> = combine(filter, refreshTick) { f, _ -> f }
		.flatMapLatest { f ->
			observeUseCase.execute(f)
				.map { list -> SportListUiState(records = list, filter = f, isLoading = false) }
				.onStart { emit(SportListUiState(records = emptyList(), filter = f, isLoading = true)) }
		}
		.stateIn(
			viewModelScope,
			SharingStarted.WhileSubscribed(5000),
			SportListUiState(emptyList(), FilterType.All, true)
		)

	fun updateFilter(type: FilterType) {
		_filter.value = type
	}

	fun deleteRecord(record: SportRecord) {
		viewModelScope.launch {
			deleteUseCase.execute(record.id, record.storage)
		}
	}

	fun refresh() {
		val now: Long = System.currentTimeMillis()
		while (refreshHistory.isNotEmpty() && now - refreshHistory.first() > oneMinuteMs) {
			refreshHistory.removeFirst()
		}
		if (refreshHistory.size >= refreshLimit) {
			return
		}
		refreshHistory.addLast(now)
		refreshTick.value = now
	}
}


