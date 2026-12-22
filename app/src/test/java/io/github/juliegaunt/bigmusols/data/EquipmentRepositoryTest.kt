package io.github.juliegaunt.bigmusols.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.data.db.BigMusolsDatabase
import io.github.juliegaunt.bigmusols.data.equipment.EquipmentSetup
import io.github.juliegaunt.bigmusols.data.repository.EquipmentRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EquipmentRepositoryTest {
    private lateinit var db: BigMusolsDatabase
    private lateinit var repository: EquipmentRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BigMusolsDatabase::class.java).allowMainThreadQueries().build()
        repository = EquipmentRepository(db.equipmentDao())
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `a new install starts with the default equipment`() = runTest {
        assertEquals(EquipmentSetup.DEFAULT, repository.setup.first())
    }

    @Test
    fun `seeding again keeps the person's changes`() = runTest {
        repository.setup.first()
        repository.setOwned(Equipment.SUSPENSION_TRAINER, false)
        repository.setWeightCount(Equipment.BARBELL, 45.0, 6)
        repository.seed()
        val setup = repository.setup.first()
        assertFalse(Equipment.SUSPENSION_TRAINER in setup.owned)
        assertEquals(6, setup.barbell.plates[45.0])
    }

    @Test
    fun `equipment missing from the database is added, not owned`() = runTest {
        repository.setup.first()
        db.openHelper.writableDatabase.execSQL("DELETE FROM equipment WHERE type = 'PULL_UP_BAR'")
        repository.seed()
        val setup = repository.setup.first()
        assertFalse(Equipment.PULL_UP_BAR in setup.owned)
        assertTrue(Equipment.BARBELL in setup.owned)
    }

    @Test
    fun `switching equipment on and off`() = runTest {
        repository.setup.first()
        repository.setOwned(Equipment.INCLINE_BENCH, false)
        assertFalse(Equipment.INCLINE_BENCH in repository.setup.first().owned)
        repository.setOwned(Equipment.INCLINE_BENCH, true)
        assertTrue(Equipment.INCLINE_BENCH in repository.setup.first().owned)
    }

    @Test
    fun `turning equipment off keeps its weights for when it comes back`() = runTest {
        repository.setup.first()
        repository.setOwned(Equipment.KETTLEBELLS, false)
        repository.setOwned(Equipment.KETTLEBELLS, true)
        assertEquals(EquipmentSetup.DEFAULT.kettlebells, repository.setup.first().kettlebells)
    }

    @Test
    fun `bar weight, handle weight and handles`() = runTest {
        repository.setup.first()
        repository.setBaseWeight(Equipment.BARBELL, 35.0)
        repository.setBaseWeight(Equipment.DUMBBELLS, 2.5)
        repository.setHandles(2)
        val setup = repository.setup.first()
        assertEquals(35.0, setup.barbell.barLb, 0.0)
        assertEquals(2.5, setup.dumbbells.handleLb, 0.0)
        assertEquals(2, setup.dumbbells.handles)
    }

    @Test
    fun `adding, changing and removing weights`() = runTest {
        repository.setup.first()
        repository.setWeightCount(Equipment.DUMBBELLS, 1.25, 4)
        repository.setWeightCount(Equipment.DUMBBELLS, 5.0, 8)
        repository.setWeightCount(Equipment.DUMBBELLS, 3.0, 0)
        assertEquals(mapOf(1.25 to 4, 5.0 to 8, 10.0 to 8), repository.setup.first().dumbbells.plates)
        // Each kind of equipment keeps its own weights.
        assertEquals(EquipmentSetup.DEFAULT.barbell.plates, repository.setup.first().barbell.plates)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects impossible weights`() = runTest {
        repository.setWeightCount(Equipment.KETTLEBELLS, -5.0, 1)
    }
}
