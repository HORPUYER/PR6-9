package com.example.shevchenko_pr9_28v

data class Orbit(
    val distanceMkm: Double,
    val periodDays: Int
)

data class Planet(
    val id: Int,
    val name: String,
    val diameterKm: Int,
    val hasAtmosphere: Boolean,
    val orbit: Orbit,
    val moons: List<String>
)

data class PlanetResponse(
    val planets: List<Planet>,
    val total: Int
)