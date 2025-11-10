package com.sporttrack.app.domain.model

data class SportRecord(
	val id: String,
	val title: String,
	val location: String,
	val durationMinutes: Int,
	val intensityLevel: Int,
	val timestampUtcMillis: Long,
	val storage: StorageType
)


