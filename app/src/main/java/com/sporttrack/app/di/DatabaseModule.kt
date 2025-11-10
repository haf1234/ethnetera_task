package com.sporttrack.app.di

import android.content.Context
import androidx.room.Room
import com.sporttrack.app.data.local.dao.SportRecordDao
import com.sporttrack.app.data.local.db.SportTrackDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
	@Provides
	@Singleton
	fun provideDatabase(@ApplicationContext context: Context): SportTrackDatabase {
		return Room.databaseBuilder(
			context,
			SportTrackDatabase::class.java,
			"sport_track.db"
		).fallbackToDestructiveMigration().build()
	}

	@Provides
	fun provideSportRecordDao(db: SportTrackDatabase): SportRecordDao {
		return db.sportRecordDao()
	}
}


