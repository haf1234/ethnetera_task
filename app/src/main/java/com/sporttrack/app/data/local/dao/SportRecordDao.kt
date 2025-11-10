package com.sporttrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sporttrack.app.data.local.entity.LocalSportRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SportRecordDao {
	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insert(entity: LocalSportRecordEntity)

	@Query("SELECT * FROM sport_records ORDER BY timestampUtcMillis DESC")
	fun observeAll(): Flow<List<LocalSportRecordEntity>>

	@Update
	suspend fun update(entity: LocalSportRecordEntity)

	@Query("DELETE FROM sport_records WHERE id = :id")
	suspend fun deleteById(id: String)
}


