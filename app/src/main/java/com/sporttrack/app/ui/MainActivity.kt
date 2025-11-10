package com.sporttrack.app.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.appcompat.app.AppCompatActivity
import com.sporttrack.app.ui.navigation.SportNavGraph
import com.sporttrack.app.ui.theme.SportTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			SportTheme {
				Surface(color = MaterialTheme.colorScheme.background) {
					SportNavGraph()
				}
			}
		}
	}
}


