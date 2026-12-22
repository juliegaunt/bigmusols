package io.github.juliegaunt.bigmusols.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.github.juliegaunt.bigmusols.data.catalog.Equipment

// Room stores an Equipment value as its Kotlin name ("BARBELL"), so those names must never change.

/** One kind of equipment, whether the person owns it, and its settings. */
@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey val type: Equipment,
    val owned: Boolean,
    /** The empty bar (barbell) or one handle (dumbbells), in pounds. Unused for other equipment. */
    val baseWeightLb: Double = 0.0,
    /** How many dumbbell handles. Unused for other equipment. */
    val handles: Int = 0,
)

/**
 * Weights the person owns for one kind of equipment: plates for the barbell and dumbbells,
 * bells for kettlebells. [count] is the total number, not pairs.
 */
@Entity(tableName = "weights", primaryKeys = ["type", "weightLb"])
data class WeightEntity(
    val type: Equipment,
    val weightLb: Double,
    val count: Int,
)
