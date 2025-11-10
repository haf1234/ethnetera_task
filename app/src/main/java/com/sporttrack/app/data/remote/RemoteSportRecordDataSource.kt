package com.sporttrack.app.data.remote

import com.sporttrack.app.domain.model.SportRecord
import kotlinx.coroutines.flow.Flow

interface RemoteSportRecordDataSource {
	suspend fun save(record: SportRecord)
	suspend fun update(record: SportRecord)
	suspend fun delete(id: String)
	fun observeAll(): Flow<List<SportRecord>>
}


