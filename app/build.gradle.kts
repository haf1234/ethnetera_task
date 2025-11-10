plugins {
	id("com.android.application")
	id("org.jetbrains.kotlin.android")
	id("org.jetbrains.kotlin.plugin.compose")
	id("com.google.dagger.hilt.android")
	kotlin("kapt")
	id("com.google.gms.google-services")
}

android {
	namespace = "com.sporttrack.app"
	compileSdk = 35

	defaultConfig {
		applicationId = "com.sporttrack.app"
		minSdk = 24
		targetSdk = 35
		versionCode = 1
		versionName = "1.0"

		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		vectorDrawables {
			useSupportLibrary = true
		}
	}

	buildTypes {
		release {
			isMinifyEnabled = false
			proguardFiles(
				getDefaultProguardFile("proguard-android-optimize.txt"),
				"proguard-rules.pro"
			)
		}
	}
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}
	kotlinOptions {
		jvmTarget = "17"
	}
	buildFeatures {
		compose = true
		buildConfig = true
	}
	packaging {
		resources {
			excludes += "/META-INF/{AL2.0,LGPL2.1}"
		}
	}
}

dependencies {
	val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
	implementation(composeBom)
	androidTestImplementation(composeBom)

	implementation("androidx.core:core-ktx:1.13.1")
	implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
	implementation("androidx.activity:activity-compose:1.9.3")
	implementation("androidx.navigation:navigation-compose:2.8.3")
	implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
	implementation("androidx.appcompat:appcompat:1.7.0")

	implementation("androidx.compose.ui:ui")
	implementation("androidx.compose.ui:ui-tooling-preview")
	implementation("androidx.compose.material3:material3:1.3.0")
	implementation("androidx.compose.material:material:1.7.5")
	debugImplementation("androidx.compose.ui:ui-tooling")
	debugImplementation("androidx.compose.ui:ui-test-manifest")

	// Compose Icons Extended for sport icons
	implementation("androidx.compose.material:material-icons-extended:1.7.5")

	// Material Components (XML themes, status/nav bar colors)
	implementation("com.google.android.material:material:1.12.0")

	// Hilt
	implementation("com.google.dagger:hilt-android:2.52")
	kapt("com.google.dagger:hilt-android-compiler:2.52")
	implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

	// Room
	implementation("androidx.room:room-ktx:2.6.1")
	implementation("androidx.room:room-runtime:2.6.1")
	kapt("androidx.room:room-compiler:2.6.1")

	// Coroutines
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
	testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")

	// Firebase Firestore (optional, no google-services plugin required for compile)
	implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
	implementation("com.google.firebase:firebase-firestore-ktx")
	implementation("com.google.android.gms:play-services-base:18.5.0")

	// DataStore for user custom sports and favorites
	implementation("androidx.datastore:datastore-preferences:1.1.1")

	testImplementation("junit:junit:4.13.2")
	androidTestImplementation("androidx.test.ext:junit:1.2.1")
	androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
	androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}

kapt {
	correctErrorTypes = true
}


