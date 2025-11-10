package com.sporttrack.app.data.sports

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.sporttrack.app.domain.sports.SportsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import com.sporttrack.app.R

private const val STORE_NAME: String = "sports_prefs"
private val KEY_CUSTOM: String = "custom_sports"
private val KEY_FAVORITES: String = "favorite_sports"

class SportsRepositoryImpl(
	private val context: Context
) : SportsRepository {
	private val dataStore by lazy {
		PreferenceDataStoreFactory.create(
			produceFile = { context.preferencesDataStoreFile(STORE_NAME) },
			scope = CoroutineScope(Dispatchers.IO)
		)
	}

	private val defaultSports: List<String> = listOf(
		context.getString(R.string.sport_running),
		context.getString(R.string.sport_cycling),
		context.getString(R.string.sport_swimming),
		context.getString(R.string.sport_football),
		context.getString(R.string.sport_basketball),
		context.getString(R.string.sport_tennis),
		context.getString(R.string.sport_gym),
		context.getString(R.string.sport_yoga),
		context.getString(R.string.sport_hiking)
	)

	private val customKey = stringSetPreferencesKey(KEY_CUSTOM)
	private val favoritesKey = stringSetPreferencesKey(KEY_FAVORITES)

	override fun observeSports(): Flow<List<String>> {
		val customFlow: Flow<Set<String>> = dataStore.data.map { it[customKey] ?: emptySet() }
		return combine(customFlow) { custom ->
			val list: List<String> = (defaultSports + custom.first().toList()).distinct().sorted()
			list
		}
	}

	override fun observeFavorites(): Flow<Set<String>> {
		return dataStore.data.map { it[favoritesKey] ?: emptySet() }
	}

	override suspend fun addCustomSport(name: String) {
		val normalized: String = name.trim()
		if (normalized.isEmpty()) return
		dataStore.edit { prefs ->
			val set: MutableSet<String> = (prefs[customKey] ?: emptySet()).toMutableSet()
			set.add(normalized)
			prefs[customKey] = set
		}
	}

	override suspend fun toggleFavorite(name: String) {
		dataStore.edit { prefs ->
			val set: MutableSet<String> = (prefs[favoritesKey] ?: emptySet()).toMutableSet()
			if (!set.add(name)) {
				set.remove(name)
			}
			prefs[favoritesKey] = set
		}
	}
}


