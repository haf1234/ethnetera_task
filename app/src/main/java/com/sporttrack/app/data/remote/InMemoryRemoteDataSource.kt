package com.sporttrack.app.data.remote

import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryRemoteDataSource @Inject constructor() : RemoteSportRecordDataSource {
	private val records: MutableStateFlow<List<SportRecord>> = MutableStateFlow(emptyList())

	override suspend fun save(record: SportRecord) {
		val remoteRecord: SportRecord = record.copy(storage = StorageType.Remote)
		records.update { current -> listOf(remoteRecord) + current }
	}

	override suspend fun update(record: SportRecord) {
		records.update { current ->
			current.map { if (it.id == record.id) record.copy(storage = StorageType.Remote) else it }
		}
	}

	override suspend fun delete(id: String) {
		records.update { current -> current.filterNot { it.id == id } }
	}

	override fun observeAll(): Flow<List<SportRecord>> {
		return records.asStateFlow()
	}
}


