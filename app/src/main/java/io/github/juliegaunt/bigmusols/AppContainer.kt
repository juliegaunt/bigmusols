package io.github.juliegaunt.bigmusols

import android.content.Context
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseCatalog
import io.github.juliegaunt.bigmusols.data.db.BigMusolsDatabase
import io.github.juliegaunt.bigmusols.data.repository.EquipmentRepository
import io.github.juliegaunt.bigmusols.data.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

/** Creates the app's long-lived objects once. This is all the dependency injection the app needs. */
class AppContainer(context: Context) {
    /** For work that must finish even after the screen that started it has closed. */
    val appScope = CoroutineScope(SupervisorJob())

    /** The built-in exercise library, read once in the background when the app starts. */
    val catalog: Deferred<ExerciseCatalog> = appScope.async(Dispatchers.IO) {
        ExerciseCatalog.load(context.applicationContext.assets)
    }

    val database: BigMusolsDatabase = BigMusolsDatabase.build(context)
    val settings = AppSettings(context)
    val equipmentRepository = EquipmentRepository(database.equipmentDao())
}
