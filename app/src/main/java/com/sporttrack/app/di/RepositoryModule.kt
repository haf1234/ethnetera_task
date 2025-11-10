package com.sporttrack.app.di

import com.sporttrack.app.data.local.dao.SportRecordDao
import com.sporttrack.app.data.remote.RemoteSportRecordDataSource
import com.sporttrack.app.data.repository.SportRecordRepositoryImpl
import com.sporttrack.app.domain.repository.SportRecordRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
	@Provides
	@Singleton
	fun provideSportRecordRepository(
		dao: SportRecordDao,
		remote: RemoteSportRecordDataSource
	): SportRecordRepository {
		return SportRecordRepositoryImpl(dao, remote)
	}
}


