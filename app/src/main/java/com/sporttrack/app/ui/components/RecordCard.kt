package com.sporttrack.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storage
import com.sporttrack.app.R
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType

@Composable
fun RecordCard(record: SportRecord) {
	val backgroundColor: Color = when (record.storage) {
		StorageType.Local -> Color(0xFFF3F4F6) // light gray
		StorageType.Remote -> Color(0xFFE8F5E9) // light green
	}
	Card(
		modifier = Modifier.fillMaxWidth(),
		elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.background(backgroundColor)
				.padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(6.dp)
		) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					text = record.title,
					style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
				)
				Box(
					modifier = Modifier
						.background(
							color = MaterialTheme.colorScheme.surfaceVariant,
							shape = RoundedCornerShape(8.dp)
						)
						.padding(horizontal = 8.dp, vertical = 4.dp)
				) {
					Text(
						text = "${record.durationMinutes} ${stringResource(id = R.string.unit_min)}",
						style = MaterialTheme.typography.labelMedium
					)
				}
			}
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				Icon(
					imageVector = Icons.Filled.LocationOn,
					contentDescription = stringResource(id = R.string.label_location),
					tint = MaterialTheme.colorScheme.onSurfaceVariant
				)
				Text(
					text = record.location,
					style = MaterialTheme.typography.bodyMedium
				)
			}
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				val isRemote: Boolean = record.storage == StorageType.Remote
				val sourceText: String = if (isRemote) {
					stringResource(id = R.string.storage_remote)
				} else {
					stringResource(id = R.string.storage_local)
				}
				Icon(
					imageVector = if (isRemote) Icons.Filled.Cloud else Icons.Filled.Storage,
					contentDescription = sourceText,
					tint = MaterialTheme.colorScheme.onSurfaceVariant
				)
				Text(
					text = sourceText,
					style = MaterialTheme.typography.labelMedium
				)
			}
		}
	}
}


