package com.sporttrack.app.domain.repository

import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import kotlinx.coroutines.flow.Flow

interface SportRecordRepository {
	suspend fun saveSportRecord(record: SportRecord, target: StorageType): Result<Unit>
	suspend fun updateSportRecord(record: SportRecord, target: StorageType): Result<Unit>
	suspend fun deleteSportRecord(id: String, target: StorageType): Result<Unit>
	fun observeSportRecords(filter: FilterType): Flow<List<SportRecord>>
}


