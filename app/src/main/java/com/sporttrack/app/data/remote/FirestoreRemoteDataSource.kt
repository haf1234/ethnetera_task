package com.sporttrack.app.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRemoteDataSource @Inject constructor() : RemoteSportRecordDataSource {
	private val collectionName: String = "sport_records"
	private val db: FirebaseFirestore by lazy {
		try {
			Firebase.firestore
		} catch (e: Exception) {
			Log.w("FirestoreRemote", "Firebase not initialized, rethrow to let DI fallback.", e)
			throw e
		}
	}

	override suspend fun save(record: SportRecord) {
		val payload: Map<String, Any> = mapOf(
			"id" to record.id,
			"title" to record.title,
			"location" to record.location,
			"durationMinutes" to record.durationMinutes,
			"intensity" to record.intensityLevel,
			"timestampUtcMillis" to record.timestampUtcMillis,
			"storage" to StorageType.Remote.name
		)
		db.collection(collectionName).document(record.id).set(payload).await()
	}

	override suspend fun update(record: SportRecord) {
		val payload: Map<String, Any> = mapOf(
			"title" to record.title,
			"location" to record.location,
			"durationMinutes" to record.durationMinutes,
			"intensity" to record.intensityLevel,
			"timestampUtcMillis" to record.timestampUtcMillis
		)
		db.collection(collectionName).document(record.id).update(payload).await()
	}

	override suspend fun delete(id: String) {
		db.collection(collectionName).document(id).delete().await()
	}

	override fun observeAll(): Flow<List<SportRecord>> {
		return callbackFlow {
			val registration = db.collection(collectionName)
				.orderBy("timestampUtcMillis", Query.Direction.DESCENDING)
				.addSnapshotListener { value, error ->
					if (error != null) {
						trySend(emptyList())
						return@addSnapshotListener
					}
					val list: List<SportRecord> = value?.documents?.mapNotNull { doc ->
						val id: String? = doc.getString("id")
						val title: String? = doc.getString("title")
						val location: String? = doc.getString("location")
						val duration: Long? = doc.getLong("durationMinutes")
						val intensity: Long? = doc.getLong("intensity")
						val ts: Long? = doc.getLong("timestampUtcMillis")
						if (id == null || title == null || location == null || duration == null || ts == null) {
							null
						} else {
							SportRecord(
								id = id,
								title = title,
								location = location,
								durationMinutes = duration.toInt(),
								intensityLevel = (intensity ?: 3L).toInt(),
								timestampUtcMillis = ts,
								StorageType.Remote
							)
						}
					} ?: emptyList()
					trySend(list)
				}
			awaitClose { registration.remove() }
		}
	}
}


