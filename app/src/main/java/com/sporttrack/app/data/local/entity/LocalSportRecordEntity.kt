package com.sporttrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sport_records")
data class LocalSportRecordEntity(
	@PrimaryKey val id: String,
	val title: String,
	val location: String,
	val durationMinutes: Int,
	val intensityLevel: Int,
	val timestampUtcMillis: Long
)


