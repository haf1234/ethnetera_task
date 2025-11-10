package com.sporttrack.app.domain.usecase

import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import com.sporttrack.app.domain.repository.SportRecordRepository
import javax.inject.Inject

class UpdateSportRecordUseCase @Inject constructor(
	private val repository: SportRecordRepository
) {
	suspend fun execute(record: SportRecord, target: StorageType): Result<Unit> {
		return repository.updateSportRecord(record, target)
	}
}


