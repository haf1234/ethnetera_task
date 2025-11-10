package com.sporttrack.app.data.repository

import com.sporttrack.app.data.local.dao.SportRecordDao
import com.sporttrack.app.data.local.entity.LocalSportRecordEntity
import com.sporttrack.app.data.remote.RemoteSportRecordDataSource
import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import com.sporttrack.app.domain.repository.SportRecordRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SportRecordRepositoryImpl @Inject constructor(
	private val sportRecordDao: SportRecordDao,
	private val remoteDataSource: RemoteSportRecordDataSource,
	private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SportRecordRepository {

	override suspend fun saveSportRecord(record: SportRecord, target: StorageType): Result<Unit> = withContext(ioDispatcher) {
		runCatching {
			when (target) {
				StorageType.Local -> {
					val entity: LocalSportRecordEntity = LocalSportRecordEntity(
						id = record.id,
						title = record.title,
						location = record.location,
						durationMinutes = record.durationMinutes,
						intensityLevel = record.intensityLevel,
						timestampUtcMillis = record.timestampUtcMillis
					)
					sportRecordDao.insert(entity)
				}
				StorageType.Remote -> {
					withTimeout(10_000) {
						remoteDataSource.save(record)
					}
				}
			}
		}
	}

	override suspend fun updateSportRecord(record: SportRecord, target: StorageType): Result<Unit> = withContext(ioDispatcher) {
		runCatching {
			when (target) {
				StorageType.Local -> {
					val entity: LocalSportRecordEntity = LocalSportRecordEntity(
						id = record.id,
						title = record.title,
						location = record.location,
						durationMinutes = record.durationMinutes,
						intensityLevel = record.intensityLevel,
						timestampUtcMillis = record.timestampUtcMillis
					)
					sportRecordDao.update(entity)
				}
				StorageType.Remote -> {
					withTimeout(10_000) {
						remoteDataSource.update(record)
					}
				}
			}
		}
	}

	override suspend fun deleteSportRecord(id: String, target: StorageType): Result<Unit> = withContext(ioDispatcher) {
		runCatching {
			when (target) {
				StorageType.Local -> sportRecordDao.deleteById(id)
				StorageType.Remote -> {
					withTimeout(10_000) {
						remoteDataSource.delete(id)
					}
				}
			}
		}
	}

	override fun observeSportRecords(filter: FilterType): Flow<List<SportRecord>> {
		val localFlow: Flow<List<SportRecord>> = sportRecordDao.observeAll().map { list ->
			list.map {
				SportRecord(
					id = it.id,
					title = it.title,
					location = it.location,
					durationMinutes = it.durationMinutes,
					intensityLevel = it.intensityLevel,
					timestampUtcMillis = it.timestampUtcMillis,
					storage = StorageType.Local
				)
			}
		}
		val remoteFlow: Flow<List<SportRecord>> = remoteDataSource.observeAll()

		return when (filter) {
			FilterType.Local -> localFlow
			FilterType.Remote -> remoteFlow
			FilterType.All -> combine(localFlow, remoteFlow) { local, remote ->
				(local + remote).sortedByDescending { it.timestampUtcMillis }
			}
		}
	}
}


