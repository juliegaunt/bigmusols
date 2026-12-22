package io.github.juliegaunt.bigmusols.data.equipment

import io.github.juliegaunt.bigmusols.data.catalog.Equipment

/** Everything the person owns, as workouts and the plate helper need it. */
data class EquipmentSetup(
    val owned: Set<Equipment>,
    val barbell: Barbell,
    val dumbbells: Dumbbells,
    /** Bell weight (lb) to how many of that weight. */
    val kettlebells: Map<Double, Int>,
) {
    /** The empty bar and the plates for it: plate weight (lb) to how many plates in total. */
    data class Barbell(val barLb: Double, val plates: Map<Double, Int>)

    /** Adjustable dumbbells: handles and the plates for them (plate weight to total count). */
    data class Dumbbells(val handles: Int, val handleLb: Double, val plates: Map<Double, Int>)

    companion object {
        /**
         * What a new install starts with: the author's home gym. Everything can be changed on the
         * equipment screen.
         */
        val DEFAULT = EquipmentSetup(
            owned = Equipment.entries.toSet(),
            barbell = Barbell(
                barLb = 45.0,
                plates = mapOf(2.5 to 2, 5.0 to 4, 10.0 to 2, 25.0 to 2, 35.0 to 2, 45.0 to 4),
            ),
            dumbbells = Dumbbells(handles = 4, handleLb = 0.0, plates = mapOf(3.0 to 8, 5.0 to 7, 10.0 to 8)),
            kettlebells = mapOf(15.0 to 1, 25.0 to 1, 35.0 to 1, 55.0 to 1),
        )

        /** The heaviest weight the app accepts anywhere, to catch typos. */
        const val MAX_WEIGHT_LB = 1000.0
    }
}

/** "45", "2.5", "0.25": no trailing zeros. */
fun formatLb(weight: Double): String =
    if (weight == Math.floor(weight)) weight.toLong().toString() else weight.toBigDecimal().stripTrailingZeros().toPlainString()
