package com.sporttrack.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.sporttrack.app.ui.screens.add.AddSportScreen
import com.sporttrack.app.ui.screens.add.AddSportViewModel
import com.sporttrack.app.ui.screens.list.SportListScreen
import com.sporttrack.app.ui.screens.list.SportListViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.SavedStateHandle
import com.sporttrack.app.R

object Routes {
	const val List: String = "list"
	const val Add: String = "add"
	fun AddWithArgs(
		id: String,
		title: String,
		location: String,
		durationMinutes: Int,
		intensity: Int,
		storage: String
	): String {
		val e = { s: String -> Uri.encode(s) }
		return "add?id=${e(id)}&title=${e(title)}&location=${e(location)}&duration=$durationMinutes&intensity=$intensity&storage=${e(storage)}"
	}
}

@Composable
fun SportNavGraph(
	navController: NavHostController = rememberNavController()
) {
	NavHost(navController = navController, startDestination = Routes.List) {
		composable(Routes.List) { backStackEntry ->
			val vm: SportListViewModel = hiltViewModel()
			val messageFlow = backStackEntry.savedStateHandle.getStateFlow("save_result", "")
			val message: String by messageFlow.collectAsState(initial = "")
			SportListScreen(
				viewModel = vm,
				onAddClick = { navController.navigate(Routes.Add) },
				onEditClick = { record ->
					navController.navigate(
						Routes.AddWithArgs(
							id = record.id,
							title = record.title,
							location = record.location,
							durationMinutes = record.durationMinutes,
							intensity = record.intensityLevel,
							storage = record.storage.name
						)
					)
				},
				externalMessage = message.ifEmpty { null },
				onMessageShown = { backStackEntry.savedStateHandle["save_result"] = "" }
			)
		}
		composable("${Routes.Add}?id={id}&title={title}&location={location}&duration={duration}&intensity={intensity}&storage={storage}") { backStackEntry ->
			val vm: AddSportViewModel = hiltViewModel()
			val context = LocalContext.current
			AddSportScreen(
				viewModel = vm,
				onSaved = {
					navController.previousBackStackEntry?.savedStateHandle?.set("save_result", context.getString(R.string.message_saved_success))
					navController.popBackStack()
				},
				onCancel = { navController.popBackStack() }
			)
		}
	}
}


