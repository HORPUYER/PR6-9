package com.example.shevchenko_pr9_28v

import android.content.Context
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File

class PlanetJsonRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val responseAdapter = moshi.adapter(PlanetResponse::class.java)

    private val outputFile: File
        get() = File(context.filesDir, "planets_result.json")

    fun readRawJson(): String {
        return context.resources.openRawResource(R.raw.data)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
    }

    fun parsePlanets(jsonText: String): List<Planet> {
        val response = responseAdapter.fromJson(jsonText)
            ?: throw IllegalArgumentException("Не удалось разобрать JSON-объект")
        return response.planets
    }

    fun serializeToPrettyJson(planets: List<Planet>): String {
        val wrapper = PlanetResponse(
            planets = planets,
            total = planets.size
        )
        val prettyJson = responseAdapter.indent("  ").toJson(wrapper)
        Log.d("JSON_LAB_28", prettyJson)
        return prettyJson
    }

    fun saveToInternalFile(jsonText: String) {
        outputFile.writeText(jsonText, Charsets.UTF_8)
    }

    fun readFromInternalFile(): String {
        if (!outputFile.exists()) return ""
        return outputFile.readText(Charsets.UTF_8)
    }
}