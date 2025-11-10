package com.sporttrack.app.domain.usecase

import com.sporttrack.app.domain.model.StorageType
import com.sporttrack.app.domain.repository.SportRecordRepository
import javax.inject.Inject

class DeleteSportRecordUseCase @Inject constructor(
	private val repository: SportRecordRepository
) {
	suspend fun execute(id: String, target: StorageType): Result<Unit> {
		return repository.deleteSportRecord(id, target)
	}
}


