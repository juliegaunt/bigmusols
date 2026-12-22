package io.github.juliegaunt.bigmusols.ui.equipment

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.ui.exercises.label

/** One kind of equipment with an on/off switch, and its [details] (weights) while it is on. */
@Composable
fun EquipmentCard(
    type: Equipment,
    owned: Boolean,
    onOwnedChange: (Boolean) -> Unit,
    details: @Composable () -> Unit,
) {
    OutlinedCard {
        Column {
            ListItem(
                headlineContent = { Text(stringResource(type.label)) },
                supportingContent = { Text(stringResource(type.about)) },
                trailingContent = { Switch(checked = owned, onCheckedChange = null) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.toggleable(value = owned, role = Role.Switch, onValueChange = onOwnedChange),
            )
            if (owned) {
                Column(Modifier.padding(start = 16.dp, end = 8.dp, bottom = 12.dp)) { details() }
            }
        }
    }
}

@get:StringRes
private val Equipment.about: Int
    get() = when (this) {
        Equipment.BARBELL -> R.string.equipment_about_barbell
        Equipment.BENCH -> R.string.equipment_about_bench
        Equipment.INCLINE_BENCH -> R.string.equipment_about_incline_bench
        Equipment.SQUAT_STANDS -> R.string.equipment_about_squat_stands
        Equipment.DUMBBELLS -> R.string.equipment_about_dumbbells
        Equipment.KETTLEBELLS -> R.string.equipment_about_kettlebells
        Equipment.MINI_BANDS -> R.string.equipment_about_mini_bands
        Equipment.LOOP_BANDS -> R.string.equipment_about_loop_bands
        Equipment.PULL_UP_BAR -> R.string.equipment_about_pull_up_bar
        Equipment.SUSPENSION_TRAINER -> R.string.equipment_about_suspension_trainer
    }
