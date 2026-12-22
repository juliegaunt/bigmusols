package io.github.juliegaunt.bigmusols.ui.equipment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.equipment.EquipmentSetup
import io.github.juliegaunt.bigmusols.data.equipment.formatLb

@Composable
fun BarbellDetails(
    barbell: EquipmentSetup.Barbell,
    onBarWeight: (Double) -> Unit,
    onPlateCount: (Double, Int) -> Unit,
) {
    Column {
        EditableWeightRow(stringResource(R.string.equipment_bar_weight), barbell.barLb, allowZero = false, onChange = onBarWeight)
        WeightList(
            heading = stringResource(R.string.equipment_plates),
            weights = barbell.plates,
            emptyText = stringResource(R.string.equipment_no_plates),
            addText = stringResource(R.string.equipment_add_plate),
            newCount = 2,
            onCount = onPlateCount,
        )
    }
}

@Composable
fun DumbbellDetails(
    dumbbells: EquipmentSetup.Dumbbells,
    onHandles: (Int) -> Unit,
    onHandleWeight: (Double) -> Unit,
    onPlateCount: (Double, Int) -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.equipment_handles), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Stepper(count = dumbbells.handles, onChange = onHandles, canRemoveLast = false)
        }
        EditableWeightRow(stringResource(R.string.equipment_handle_weight), dumbbells.handleLb, allowZero = true, onChange = onHandleWeight)
        WeightList(
            heading = stringResource(R.string.equipment_plates),
            weights = dumbbells.plates,
            emptyText = stringResource(R.string.equipment_no_plates),
            addText = stringResource(R.string.equipment_add_plate),
            newCount = 4,
            onCount = onPlateCount,
        )
    }
}

@Composable
fun KettlebellDetails(kettlebells: Map<Double, Int>, onCount: (Double, Int) -> Unit) {
    WeightList(
        heading = null,
        weights = kettlebells,
        emptyText = stringResource(R.string.equipment_no_kettlebells),
        addText = stringResource(R.string.equipment_add_kettlebell),
        newCount = 1,
        onCount = onCount,
    )
}

/** "Bar weight   45 lb ✎", opening a [WeightDialog]. */
@Composable
private fun EditableWeightRow(label: String, weight: Double, allowZero: Boolean, onChange: (Double) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.weight_lb, formatLb(weight)), style = MaterialTheme.typography.bodyLarge)
        IconButton(onClick = { editing = true }) {
            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.action_edit))
        }
    }
    if (editing) {
        WeightDialog(
            title = label,
            initial = weight,
            allowZero = allowZero,
            onDismiss = { editing = false },
            onConfirm = {
                onChange(it)
                editing = false
            },
        )
    }
}

/**
 * Weights with how many of each, lightest first, plus a button to add a new weight (starting at
 * [newCount], e.g. a pair of plates).
 */
@Composable
private fun WeightList(
    heading: String?,
    weights: Map<Double, Int>,
    emptyText: String,
    addText: String,
    newCount: Int,
    onCount: (Double, Int) -> Unit,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    Column {
        if (heading != null) {
            Text(
                heading,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
            )
        }
        if (weights.isEmpty()) {
            Text(emptyText, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
        }
        weights.toSortedMap().forEach { (lb, count) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.weight_lb, formatLb(lb)),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Stepper(count = count, onChange = { onCount(lb, it) }, canRemoveLast = true)
            }
        }
        TextButton(onClick = { adding = true }) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(addText)
        }
    }
    if (adding) {
        WeightDialog(
            title = addText,
            initial = null,
            allowZero = false,
            taken = weights.keys,
            onDismiss = { adding = false },
            onConfirm = {
                onCount(it, newCount)
                adding = false
            },
        )
    }
}

/**
 * − count +. At 1, the minus becomes a delete button when [canRemoveLast] (taking the weight away
 * altogether); otherwise the count stops at 0.
 */
@Composable
private fun Stepper(count: Int, onChange: (Int) -> Unit, canRemoveLast: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
        if (canRemoveLast && count <= 1) {
            IconButton(onClick = { onChange(0) }) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.action_remove))
            }
        } else {
            IconButton(onClick = { onChange(count - 1) }, enabled = count > 0) {
                Icon(painterResource(R.drawable.ic_remove), contentDescription = stringResource(R.string.action_decrease))
            }
        }
        Text(
            count.toString(),
            modifier = Modifier.widthIn(min = 32.dp),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = { onChange(count + 1) }) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_increase))
        }
    }
}
