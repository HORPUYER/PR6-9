package com.example.shevchenko_pr9_28v

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var repository: PlanetJsonRepository
    private lateinit var adapter: PlanetAdapter

    private val planetsList = mutableListOf<Planet>()
    private var currentFilterThreshold: Int? = null

    private lateinit var tvSummary: TextView
    private lateinit var tvJsonResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = PlanetJsonRepository(this)

        val etFilterDiameter = findViewById<EditText>(R.id.etFilterDiameter)
        val btnApplyFilter = findViewById<Button>(R.id.btnApplyFilter)
        val btnResetFilter = findViewById<Button>(R.id.btnResetFilter)

        val etName = findViewById<EditText>(R.id.etName)
        val etDiameter = findViewById<EditText>(R.id.etDiameter)
        val etDistance = findViewById<EditText>(R.id.etDistance)
        val etMoons = findViewById<EditText>(R.id.etMoons)
        val btnAddPlanet = findViewById<Button>(R.id.btnAddPlanet)

        tvSummary = findViewById(R.id.tvSummary)
        tvJsonResult = findViewById(R.id.tvJsonResult)
        val rvPlanets = findViewById<RecyclerView>(R.id.rvPlanets)

        adapter = PlanetAdapter(emptyList())
        rvPlanets.layoutManager = LinearLayoutManager(this)
        rvPlanets.adapter = adapter

        try {
            val rawJson = repository.readRawJson()
            val parsed = repository.parsePlanets(rawJson)
            planetsList.clear()
            planetsList.addAll(parsed)

            val pretty = repository.serializeToPrettyJson(getSortedPlanets(planetsList))
            tvJsonResult.text = pretty
            updateUi()
        } catch (e: Exception) {
            tvSummary.text = "Ошибка при обработке JSON: ${e.message}"
        }

        btnApplyFilter.setOnClickListener {
            val input = etFilterDiameter.text.toString().trim()
            if (input.isEmpty()) {
                etFilterDiameter.error = "Введите число для фильтрации"
                return@setOnClickListener
            }
            val threshold = input.toIntOrNull()
            if (threshold == null) {
                etFilterDiameter.error = "Введите корректное целое число"
                return@setOnClickListener
            }
            currentFilterThreshold = threshold
            updateUi()
        }

        btnResetFilter.setOnClickListener {
            etFilterDiameter.text.clear()
            currentFilterThreshold = null
            updateUi()
        }

        btnAddPlanet.setOnClickListener {
            val name = etName.text.toString().trim()
            val diameterStr = etDiameter.text.toString().trim()
            val distanceStr = etDistance.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Введите название планеты"
                return@setOnClickListener
            }
            val diameter = diameterStr.toIntOrNull()
            if (diameter == null || diameter <= 0) {
                etDiameter.error = "Введите диаметр больше 0"
                return@setOnClickListener
            }
            val distance = distanceStr.toDoubleOrNull()
            if (distance == null || distance <= 0.0) {
                etDistance.error = "Введите расстояние больше 0"
                return@setOnClickListener
            }

            val moons = etMoons.text.toString()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val nextId = (planetsList.maxOfOrNull { it.id } ?: 0) + 1
            val newPlanet = Planet(
                id = nextId,
                name = name,
                diameterKm = diameter,
                hasAtmosphere = true,
                orbit = Orbit(distanceMkm = distance, periodDays = 365),
                moons = moons
            )

            planetsList.add(newPlanet)

            val sortedAll = getSortedPlanets(planetsList)
            val serializedJson = repository.serializeToPrettyJson(sortedAll)
            repository.saveToInternalFile(serializedJson)
            val readBackJson = repository.readFromInternalFile()

            etName.text.clear()
            etDiameter.text.clear()
            etDistance.text.clear()
            etMoons.text.clear()

            updateUi()
            tvJsonResult.text = readBackJson
            Toast.makeText(
                this,
                "Запись добавлена, сохранена в filesDir и прочитана обратно",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun getSortedPlanets(source: List<Planet>): List<Planet> {
        return source.sortedByDescending { it.diameterKm }
    }

    private fun updateUi() {
        val filtered = currentFilterThreshold?.let { threshold ->
            planetsList.filter { it.diameterKm > threshold }
        } ?: planetsList.toList()

        val sorted = getSortedPlanets(filtered)
        adapter.submitList(sorted)

        if (sorted.isEmpty()) {
            tvSummary.text = "Нет планет, подходящих под условие"
            return
        }

        val minPlanet = sorted.minByOrNull { it.diameterKm }
        tvSummary.text =
            "Записей: ${sorted.size} | Мин. диаметр: ${minPlanet?.diameterKm} км (${minPlanet?.name})"
    }
}