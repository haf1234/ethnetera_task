package com.sporttrack.app.domain.sports

import kotlinx.coroutines.flow.Flow

interface SportsRepository {
	fun observeSports(): Flow<List<String>>
	fun observeFavorites(): Flow<Set<String>>
	suspend fun addCustomSport(name: String)
	suspend fun toggleFavorite(name: String)
}


