package com.sporttrack.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.sporttrack.app.R
import com.sporttrack.app.ui.i18n.LanguageManager
import androidx.appcompat.app.AppCompatDelegate

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppTopBar(titleResId: Int) {
	TopAppBar(
		title = { Text(stringResource(id = titleResId)) },
		actions = {
			var expanded by remember { mutableStateOf(false) }
			IconButton(onClick = { expanded = true }) {
				Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
			}
			DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
				val currentTags: String = AppCompatDelegate.getApplicationLocales().toLanguageTags()
				val currentPrimary: String = currentTags.substringBefore(',')
				LanguageManager.supported.forEach { option ->
					val isSelected: Boolean = currentPrimary.startsWith(option.languageTag, ignoreCase = true)
					DropdownMenuItem(
						text = { Text(text = stringResource(id = option.labelResId)) },
						leadingIcon = {
							if (isSelected) {
								Icon(imageVector = Icons.Default.Check, contentDescription = null)
							}
						},
						onClick = {
							expanded = false
							LanguageManager.applyLanguage(option.languageTag)
						}
					)
				}
			}
		}
	)
}


