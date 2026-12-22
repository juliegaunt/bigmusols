package io.github.juliegaunt.bigmusols.ui.equipment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.juliegaunt.bigmusols.appContainer
import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.data.equipment.EquipmentSetup
import io.github.juliegaunt.bigmusols.data.repository.EquipmentRepository
import io.github.juliegaunt.bigmusols.data.settings.AppSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EquipmentViewModel(
    private val repository: EquipmentRepository,
    private val settings: AppSettings,
) : ViewModel() {

    /** Null until the database has answered. */
    val setup: StateFlow<EquipmentSetup?> =
        repository.setup.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setOwned(type: Equipment, owned: Boolean) = viewModelScope.launch { repository.setOwned(type, owned) }

    fun setBaseWeight(type: Equipment, weightLb: Double) = viewModelScope.launch { repository.setBaseWeight(type, weightLb) }

    fun setHandles(count: Int) = viewModelScope.launch { repository.setHandles(count) }

    fun setWeightCount(type: Equipment, weightLb: Double, count: Int) =
        viewModelScope.launch { repository.setWeightCount(type, weightLb, count) }

    /** Called when the first-launch setup is finished, so it isn't shown again. */
    fun finishSetup() {
        settings.setupDone = true
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { EquipmentViewModel(appContainer.equipmentRepository, appContainer.settings) }
        }
    }
}
