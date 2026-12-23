package io.github.juliegaunt.bigmusols.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.workout.Focus
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat
import io.github.juliegaunt.bigmusols.data.workout.WorkoutRequest
import io.github.juliegaunt.bigmusols.ui.workout.label

/** The start screen: choose a focus, length and format, then build a workout. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onBuild: (WorkoutRequest) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val request by viewModel.request.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onOpenLibrary) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = stringResource(R.string.home_open_library))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.home_open_settings))
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(
                    onClick = { onBuild(request) },
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                ) {
                    Text(stringResource(R.string.home_build))
                }
            }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(40.dp),
        ) {
            Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineSmall)

            Section(stringResource(R.string.home_focus)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Focus.entries.forEach { focus ->
                        FilterChip(
                            selected = focus == request.focus,
                            onClick = { viewModel.setFocus(focus) },
                            label = { Text(stringResource(focus.label)) },
                        )
                    }
                }
            }

            Section(stringResource(R.string.home_length)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = { viewModel.changeMinutes(-1) },
                        enabled = request.minutes > WorkoutRequest.MIN_MINUTES,
                    ) {
                        Icon(painterResource(R.drawable.ic_remove), contentDescription = stringResource(R.string.action_shorter))
                    }
                    Text(
                        stringResource(R.string.minutes, request.minutes),
                        modifier = Modifier.widthIn(min = 96.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    FilledTonalIconButton(
                        onClick = { viewModel.changeMinutes(1) },
                        enabled = request.minutes < WorkoutRequest.MAX_MINUTES,
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_longer))
                    }
                }
                Text(
                    stringResource(R.string.home_length_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Section(stringResource(R.string.home_format)) {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    WorkoutFormat.entries.forEachIndexed { i, format ->
                        SegmentedButton(
                            selected = format == request.format,
                            onClick = { viewModel.setFormat(format) },
                            shape = SegmentedButtonDefaults.itemShape(i, WorkoutFormat.entries.size),
                        ) {
                            Text(stringResource(format.label), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        content()
    }
}
