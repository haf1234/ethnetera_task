package com.sporttrack.app.di

import android.content.Context
import com.sporttrack.app.data.sports.SportsRepositoryImpl
import com.sporttrack.app.domain.sports.SportsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SportsModule {
	@Provides
	@Singleton
	fun provideSportsRepository(@ApplicationContext context: Context): SportsRepository {
		return SportsRepositoryImpl(context)
	}
}


