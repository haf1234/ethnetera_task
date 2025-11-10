package com.sporttrack.app.domain.usecase

import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.repository.SportRecordRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSportRecordsUseCase @Inject constructor(
	private val repository: SportRecordRepository
) {
	fun execute(filter: FilterType): Flow<List<SportRecord>> {
		return repository.observeSportRecords(filter)
	}
}


