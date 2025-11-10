package com.sporttrack.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
	primary = FlowPrimary,
	onPrimary = FlowOnPrimary,
	primaryContainer = FlowPrimaryContainer,
	onPrimaryContainer = FlowOnPrimaryContainer,
	secondary = FlowSecondary,
	onSecondary = FlowOnSecondary,
	secondaryContainer = FlowSecondaryContainer,
	onSecondaryContainer = FlowOnSecondaryContainer,
	tertiary = FlowTertiary,
	onTertiary = FlowOnTertiary,
	tertiaryContainer = FlowTertiaryContainer,
	onTertiaryContainer = FlowOnTertiaryContainer,
	error = FlowError,
	onError = FlowOnError,
	errorContainer = FlowErrorContainer,
	onErrorContainer = FlowOnErrorContainer,
	background = FlowBackground,
	onBackground = FlowOnBackground,
	surface = FlowSurface,
	onSurface = FlowOnSurface,
	surfaceVariant = FlowSurfaceVariant,
	onSurfaceVariant = FlowOnSurfaceVariant
)

private val DarkColors = darkColorScheme(
	primary = FlowPrimaryDark,
	onPrimary = FlowOnPrimaryDark,
	primaryContainer = FlowPrimaryContainerDark,
	onPrimaryContainer = FlowOnPrimaryContainerDark,
	secondary = FlowSecondaryDark,
	onSecondary = FlowOnSecondaryDark,
	secondaryContainer = FlowSecondaryContainerDark,
	onSecondaryContainer = FlowOnSecondaryContainerDark,
	tertiary = FlowTertiaryDark,
	onTertiary = FlowOnTertiaryDark,
	tertiaryContainer = FlowTertiaryContainerDark,
	onTertiaryContainer = FlowOnTertiaryContainerDark,
	error = FlowErrorDark,
	onError = FlowOnErrorDark,
	errorContainer = FlowErrorContainerDark,
	onErrorContainer = FlowOnErrorContainerDark,
	background = FlowBackgroundDark,
	onBackground = FlowOnBackgroundDark,
	surface = FlowSurfaceDark,
	onSurface = FlowOnSurfaceDark,
	surfaceVariant = FlowSurfaceVariantDark,
	onSurfaceVariant = FlowOnSurfaceVariantDark
)

@Composable
fun SportTheme(
	darkTheme: Boolean = false,
	content: @Composable () -> Unit
) {
	val colorScheme = if (darkTheme) DarkColors else LightColors
	MaterialTheme(
		colorScheme = colorScheme,
		typography = Typography,
		content = content
	)
}


