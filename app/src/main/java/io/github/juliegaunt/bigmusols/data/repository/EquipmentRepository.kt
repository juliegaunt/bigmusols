package io.github.juliegaunt.bigmusols.data.repository

import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.data.db.EquipmentDao
import io.github.juliegaunt.bigmusols.data.db.EquipmentEntity
import io.github.juliegaunt.bigmusols.data.db.WeightEntity
import io.github.juliegaunt.bigmusols.data.equipment.EquipmentSetup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * The person's equipment. Every change is saved straight away. The first read fills in
 * [EquipmentSetup.DEFAULT], so there is always something to show.
 */
class EquipmentRepository(private val dao: EquipmentDao) {

    val setup: Flow<EquipmentSetup> = flow {
        seed()
        emitAll(combine(dao.observeEquipment(), dao.observeWeights(), ::toSetup))
    }

    /** Fills in the defaults on first use, and adds rows for equipment new to the app. */
    suspend fun seed() {
        val d = EquipmentSetup.DEFAULT
        val equipment = Equipment.entries.map { type ->
            when (type) {
                Equipment.BARBELL -> EquipmentEntity(type, type in d.owned, baseWeightLb = d.barbell.barLb)
                Equipment.DUMBBELLS ->
                    EquipmentEntity(type, type in d.owned, baseWeightLb = d.dumbbells.handleLb, handles = d.dumbbells.handles)
                else -> EquipmentEntity(type, type in d.owned)
            }
        }
        val weights = weightRows(Equipment.BARBELL, d.barbell.plates) +
            weightRows(Equipment.DUMBBELLS, d.dumbbells.plates) +
            weightRows(Equipment.KETTLEBELLS, d.kettlebells)
        dao.seed(equipment, weights)
    }

    suspend fun setOwned(type: Equipment, owned: Boolean) = update(type) { it.copy(owned = owned) }

    /** The empty bar's weight, or one dumbbell handle's. */
    suspend fun setBaseWeight(type: Equipment, weightLb: Double) {
        require(weightLb >= 0 && weightLb <= EquipmentSetup.MAX_WEIGHT_LB) { "weight out of range: $weightLb" }
        update(type) { it.copy(baseWeightLb = weightLb) }
    }

    suspend fun setHandles(count: Int) = update(Equipment.DUMBBELLS) { it.copy(handles = count.coerceAtLeast(0)) }

    /** How many plates (or bells) of [weightLb] there are. Zero removes that weight. */
    suspend fun setWeightCount(type: Equipment, weightLb: Double, count: Int) {
        require(weightLb > 0 && weightLb <= EquipmentSetup.MAX_WEIGHT_LB) { "weight out of range: $weightLb" }
        if (count <= 0) dao.deleteWeight(type, weightLb) else dao.upsertWeight(WeightEntity(type, weightLb, count))
    }

    private suspend fun update(type: Equipment, change: (EquipmentEntity) -> EquipmentEntity) {
        val current = dao.getEquipment(type) ?: EquipmentEntity(type, owned = false)
        dao.upsertEquipment(change(current))
    }

    private fun weightRows(type: Equipment, weights: Map<Double, Int>) = weights.map { (lb, n) -> WeightEntity(type, lb, n) }

    private fun toSetup(equipment: List<EquipmentEntity>, weights: List<WeightEntity>): EquipmentSetup {
        val byType = equipment.associateBy { it.type }
        fun weightsOf(type: Equipment) = weights.filter { it.type == type }.associate { it.weightLb to it.count }
        return EquipmentSetup(
            owned = equipment.filter { it.owned }.map { it.type }.toSet(),
            barbell = EquipmentSetup.Barbell(
                barLb = byType[Equipment.BARBELL]?.baseWeightLb ?: 0.0,
                plates = weightsOf(Equipment.BARBELL),
            ),
            dumbbells = EquipmentSetup.Dumbbells(
                handles = byType[Equipment.DUMBBELLS]?.handles ?: 0,
                handleLb = byType[Equipment.DUMBBELLS]?.baseWeightLb ?: 0.0,
                plates = weightsOf(Equipment.DUMBBELLS),
            ),
            kettlebells = weightsOf(Equipment.KETTLEBELLS),
        )
    }
}
