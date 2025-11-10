package com.sporttrack.app.ui.screens.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.R
import com.sporttrack.app.ui.components.AppTopBar
import com.sporttrack.app.ui.components.FilterChipsRow
import com.sporttrack.app.ui.components.RecordCard
import com.sporttrack.app.domain.model.SportRecord

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun SportListScreen(
    viewModel: SportListViewModel,
    onAddClick: () -> Unit,
    onEditClick: (SportRecord) -> Unit,
    externalMessage: String? = null,
    onMessageShown: () -> Unit = {}
) {
    val ui by viewModel.state.collectAsState()
    var recordToDelete: SportRecord? by remember { mutableStateOf(null) }
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(externalMessage) {
        if (!externalMessage.isNullOrEmpty()) {
            snackbarHostState.showSnackbar(externalMessage)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(titleResId = R.string.app_name)
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.action_add)
                )
            }
        }
    ) { padding ->
		val pullRefreshState = rememberPullRefreshState(
			refreshing = ui.isLoading,
			onRefresh = { viewModel.refresh() }
		)
		Box(
            modifier = Modifier
                .fillMaxSize()
				.padding(padding)
				.pullRefresh(pullRefreshState)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = stringResource(id = R.string.headline_my_records),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                item {
                    FilterChipsRow(
                        selected = ui.filter,
                        onSelect = viewModel::updateFilter
                    )
                }
                if (!ui.isLoading) {
                    if (ui.records.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.padding(top = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(stringResource(id = R.string.no_records))
                            }
                        }
                    } else {
                        items(ui.records, key = { "${it.id}-${it.storage.name}" }) { record ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    when (value) {
                                        SwipeToDismissBoxValue.StartToEnd -> {
                                            // no-op for edit on swipe
                                            false
                                        }

                                        SwipeToDismissBoxValue.EndToStart -> {
                                            recordToDelete = record
                                            false
                                        }

                                        else -> false
                                    }
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    // Show contextual background for swipe direction
                                    val direction = dismissState.dismissDirection
                                    Surface(
                                        color = when (direction) {
                                            SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error.copy(
                                                alpha = 0.25f
                                            )

                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 16.dp),
                                            contentAlignment = when (direction) {
                                                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                                                else -> Alignment.Center
                                            }
                                        ) {
                                            if (direction == SwipeToDismissBoxValue.EndToStart) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(text = stringResource(id = R.string.action_delete))
                                                }
                                            }
                                        }
                                    }
                                },
                                content = {
                                    androidx.compose.foundation.layout.Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(vertical = 0.dp)
                                            .then(Modifier)
                                            .clickable { onEditClick(record) }
                                    ) {
                                        RecordCard(record = record)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (ui.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
			PullRefreshIndicator(
				refreshing = ui.isLoading,
				state = pullRefreshState,
				modifier = Modifier.align(Alignment.TopCenter)
			)

            // Delete confirmation dialog
            val toDelete = recordToDelete
            if (toDelete != null) {
                AlertDialog(
                    onDismissRequest = { recordToDelete = null },
                    title = { Text(text = stringResource(id = R.string.confirm_delete_title)) },
                    text = { Text(text = stringResource(id = R.string.confirm_delete_message)) },
                    confirmButton = {
                        Button(onClick = {
                            viewModel.deleteRecord(toDelete)
                            recordToDelete = null
                        }) { Text(text = stringResource(id = R.string.action_delete)) }
                    },
                    dismissButton = {
                        Button(onClick = {
                            recordToDelete = null
                        }) { Text(text = stringResource(id = R.string.action_cancel)) }
                    }
                )
            }
        }
    }
}
