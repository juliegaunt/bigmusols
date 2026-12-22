package io.github.juliegaunt.bigmusols.ui.equipment

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.equipment.EquipmentSetup
import io.github.juliegaunt.bigmusols.data.equipment.formatLb

/** Why a typed weight can't be used, or null if it can. */
enum class WeightError { EMPTY, ZERO, TOO_HEAVY, DUPLICATE }

/**
 * Reads a typed weight in pounds ("45", "2.5", "2,5").
 * @param allowZero whether 0 is a valid answer (a dumbbell handle can weigh nothing worth counting)
 * @param taken weights that already exist, which can't be added again
 */
fun parseWeight(text: String, allowZero: Boolean, taken: Set<Double> = emptySet()): Result<Double> {
    val weight = text.trim().replace(',', '.').toDoubleOrNull()
    val error = when {
        weight == null || weight < 0 -> WeightError.EMPTY
        weight == 0.0 && !allowZero -> WeightError.ZERO
        weight > EquipmentSetup.MAX_WEIGHT_LB -> WeightError.TOO_HEAVY
        weight in taken -> WeightError.DUPLICATE
        else -> null
    }
    return if (error == null) Result.success(checkNotNull(weight)) else Result.failure(WeightInputException(error))
}

class WeightInputException(val error: WeightError) : IllegalArgumentException(error.name)

/** Asks for one weight in pounds. */
@Composable
fun WeightDialog(
    title: String,
    initial: Double?,
    allowZero: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
    taken: Set<Double> = emptySet(),
) {
    var text by rememberSaveable { mutableStateOf(initial?.let(::formatLb).orEmpty()) }
    var touched by rememberSaveable { mutableStateOf(false) }
    val result = parseWeight(text, allowZero, taken)
    val error = (result.exceptionOrNull() as? WeightInputException)?.error
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    touched = true
                },
                modifier = Modifier.focusRequester(focus),
                suffix = { Text(stringResource(R.string.weight_unit_lb)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = touched && error != null,
                supportingText = {
                    if (touched && error != null) Text(stringResource(error.message))
                },
            )
        },
        confirmButton = {
            TextButton(onClick = { result.onSuccess(onConfirm) }, enabled = result.isSuccess) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

private val WeightError.message: Int
    get() = when (this) {
        WeightError.EMPTY -> R.string.weight_error_empty
        WeightError.ZERO -> R.string.weight_error_zero
        WeightError.TOO_HEAVY -> R.string.weight_error_too_heavy
        WeightError.DUPLICATE -> R.string.weight_error_duplicate
    }
