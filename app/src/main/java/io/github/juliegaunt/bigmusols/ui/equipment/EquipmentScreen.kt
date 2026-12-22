package io.github.juliegaunt.bigmusols.ui.equipment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.catalog.Equipment

/**
 * The equipment the person owns. Opens by itself on first launch ([firstRun], with a Done button),
 * and later from the exercise list. Every change is saved straight away.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentScreen(
    firstRun: Boolean,
    onDone: () -> Unit,
    viewModel: EquipmentViewModel = viewModel(factory = EquipmentViewModel.Factory),
) {
    val setup by viewModel.setup.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.equipment_title)) },
                navigationIcon = {
                    if (!firstRun) {
                        IconButton(onClick = onDone) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (firstRun) {
                Surface(tonalElevation = 3.dp) {
                    Button(
                        onClick = {
                            viewModel.finishSetup()
                            onDone()
                        },
                        enabled = setup != null,
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                    ) {
                        Text(stringResource(R.string.action_done))
                    }
                }
            }
        },
    ) { padding ->
        val current = setup ?: return@Scaffold
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (firstRun) {
                item {
                    Text(
                        stringResource(R.string.equipment_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(Equipment.entries, key = { it.name }) { type ->
                EquipmentCard(
                    type = type,
                    owned = type in current.owned,
                    onOwnedChange = { viewModel.setOwned(type, it) },
                ) {
                    when (type) {
                        Equipment.BARBELL -> BarbellDetails(
                            barbell = current.barbell,
                            onBarWeight = { viewModel.setBaseWeight(Equipment.BARBELL, it) },
                            onPlateCount = { lb, n -> viewModel.setWeightCount(Equipment.BARBELL, lb, n) },
                        )
                        Equipment.DUMBBELLS -> DumbbellDetails(
                            dumbbells = current.dumbbells,
                            onHandles = viewModel::setHandles,
                            onHandleWeight = { viewModel.setBaseWeight(Equipment.DUMBBELLS, it) },
                            onPlateCount = { lb, n -> viewModel.setWeightCount(Equipment.DUMBBELLS, lb, n) },
                        )
                        Equipment.KETTLEBELLS -> KettlebellDetails(
                            kettlebells = current.kettlebells,
                            onCount = { lb, n -> viewModel.setWeightCount(Equipment.KETTLEBELLS, lb, n) },
                        )
                        else -> Unit
                    }
                }
            }
        }
    }
}
