package com.sporttrack.app.di

import android.content.Context
import android.content.pm.PackageManager
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.firestore
import com.sporttrack.app.data.remote.FirestoreRemoteDataSource
import com.sporttrack.app.data.remote.InMemoryRemoteDataSource
import com.sporttrack.app.data.remote.RemoteSportRecordDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RemoteModule {

	@Provides
	@Singleton
	fun provideRemoteDataSource(
		@ApplicationContext context: Context
	): RemoteSportRecordDataSource {
		// Extra safety: ensure Google Play services package exists and is enabled.
		val hasGmsPackage: Boolean = try {
			val ai = context.packageManager.getApplicationInfo("com.google.android.gms", 0)
			ai.enabled
		} catch (e: PackageManager.NameNotFoundException) {
			false
		}
		if (!hasGmsPackage) {
			return InMemoryRemoteDataSource()
		}
		// If Google Play services are missing or outdated, use in-memory remote.
		val gmsStatus: Int = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
		if (gmsStatus != ConnectionResult.SUCCESS) {
			return InMemoryRemoteDataSource()
		}
		return try {
			// Try initialize or get existing FirebaseApp and touch Firestore to validate availability.
			FirebaseApp.initializeApp(context) ?: FirebaseApp.getInstance()
			com.google.firebase.Firebase.firestore
			FirestoreRemoteDataSource()
		} catch (e: Exception) {
			InMemoryRemoteDataSource()
		}
	}
}


