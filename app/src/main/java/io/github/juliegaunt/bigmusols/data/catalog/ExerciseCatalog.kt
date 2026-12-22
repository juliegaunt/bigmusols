package io.github.juliegaunt.bigmusols.data.catalog

import android.content.res.AssetManager
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The built-in exercise library, read from `assets/exercises.json`. It never changes while the
 * app runs; what the person does with an exercise is stored separately, keyed by [Exercise.id].
 */
class ExerciseCatalog(val exercises: List<Exercise>) {
    private val byId = exercises.associateBy { it.id }

    operator fun get(id: String): Exercise? = byId[id]

    companion object {
        const val ASSET = "exercises.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): ExerciseCatalog = ExerciseCatalog(json.decodeFromString<CatalogFile>(text).exercises)

        fun load(assets: AssetManager): ExerciseCatalog = assets.open(ASSET).bufferedReader().use { parse(it.readText()) }
    }
}

@Serializable
private class CatalogFile(val exercises: List<Exercise>)
