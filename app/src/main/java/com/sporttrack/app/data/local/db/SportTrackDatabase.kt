package com.sporttrack.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sporttrack.app.data.local.dao.SportRecordDao
import com.sporttrack.app.data.local.entity.LocalSportRecordEntity

@Database(
	entities = [LocalSportRecordEntity::class],
	version = 2,
	exportSchema = false
)
abstract class SportTrackDatabase : RoomDatabase() {
	abstract fun sportRecordDao(): SportRecordDao
}


