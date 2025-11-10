package com.sporttrack.app.ui.i18n

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.sporttrack.app.R

data class LanguageOption(
	val languageTag: String,
	val labelResId: Int
)

object LanguageManager {
	val supported: List<LanguageOption> = listOf(
		LanguageOption("en", R.string.language_english),
		LanguageOption("cs", R.string.language_czech),
		LanguageOption("sk", R.string.language_slovak),
		LanguageOption("uk", R.string.language_ukrainian),
		LanguageOption("pl", R.string.language_polish)
	)

	fun applyLanguage(tag: String) {
		val locales: LocaleListCompat = LocaleListCompat.forLanguageTags(tag)
		AppCompatDelegate.setApplicationLocales(locales)
	}
}


