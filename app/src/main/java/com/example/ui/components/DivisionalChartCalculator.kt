package com.example.ui.components

import com.example.api.AstroData
import com.example.api.PlanetPosition
import com.example.api.HouseDetail
import kotlin.math.ceil

object DivisionalChartCalculator {

    fun getRashiNumber(name: String): Int {
        val s = name.lowercase().trim()
        return when {
            s.contains("aries") || s.contains("mesha") -> 1
            s.contains("taurus") || s.contains("vrish") -> 2
            s.contains("gemini") || s.contains("mithun") -> 3
            s.contains("cancer") || s.contains("kark") -> 4
            s.contains("leo") || s.contains("simh") || s.contains("singh") -> 5
            s.contains("virgo") || s.contains("kanya") -> 6
            s.contains("libra") || s.contains("tula") -> 7
            s.contains("scorpio") || s.contains("vrishch") -> 8
            s.contains("sagittarius") || s.contains("dhanu") -> 9
            s.contains("capricorn") || s.contains("makar") -> 10
            s.contains("aquarius") || s.contains("kumbh") -> 11
            s.contains("pisces") || s.contains("meen") -> 12
            else -> 1
        }
    }

    fun getRashiNameByNumber(num: Int): String {
        return when (num) {
            1 -> "Aries"
            2 -> "Taurus"
            3 -> "Gemini"
            4 -> "Cancer"
            5 -> "Leo"
            6 -> "Virgo"
            7 -> "Libra"
            8 -> "Scorpio"
            9 -> "Sagittarius"
            10 -> "Capricorn"
            11 -> "Aquarius"
            12 -> "Pisces"
            else -> "Aries"
        }
    }

    fun getRashiFullName(num: Int): String {
        return when (num) {
            1 -> "Aries/Mesha"
            2 -> "Taurus/Vrishabha"
            3 -> "Gemini/Mithuna"
            4 -> "Cancer/Karka"
            5 -> "Leo/Simha"
            6 -> "Virgo/Kanya"
            7 -> "Libra/Tula"
            8 -> "Scorpio/Vrishchika"
            9 -> "Sagittarius/Dhanu"
            10 -> "Capricorn/Makara"
            11 -> "Aquarius/Kumbha"
            12 -> "Pisces/Meena"
            else -> "Aries/Mesha"
        }
    }

    fun getPlanetShortSymbol(planetName: String): String {
        val s = planetName.lowercase()
        return when {
            s.contains("ascendant") || s.contains("lagna") || s.contains("as") -> "As"
            s.contains("sun") -> "Su"
            s.contains("moon") -> "Mo"
            s.contains("mars") -> "Ma"
            s.contains("mercury") -> "Me"
            s.contains("jupiter") -> "Ju"
            s.contains("venus") -> "Ve"
            s.contains("saturn") -> "Sa"
            s.contains("rahu") -> "Ra"
            s.contains("ketu") -> "Ke"
            else -> planetName.take(2)
        }
    }

    // Parse degree like "18° 14'" to Double degree (18.233)
    fun parseDegreeDouble(degreeStr: String): Double {
        try {
            val cleanStr = degreeStr.replace("°", " ").replace("'", " ").replace("\"", " ").trim()
            val tokens = cleanStr.split("\\s+".toRegex())
            if (tokens.isEmpty()) return 15.0
            val deg = tokens[0].toDoubleOrNull() ?: 15.0
            val min = tokens.getOrNull(1)?.toDoubleOrNull() ?: 0.0
            return deg + (min / 60.0)
        } catch (e: Exception) {
            return 15.0
        }
    }

    fun calculateDivisionalChart(d1Data: AstroData, divCode: String): AstroData {
        if (divCode == "D1 Lagna") return d1Data

        // Parse divisional factor
        val factor = when (divCode) {
            "D2 Hora" -> 2
            "D3 Drekkana" -> 3
            "D4 Chaturthamsa" -> 4
            "D7 Saptamsa" -> 7
            "D9 Navamsa" -> 9
            "D10 Dashamsa" -> 10
            "D12 Dwadasamsa" -> 12
            "D16 Shodashamsa" -> 16
            "D20 Vimsamsa" -> 20
            "D24 Chaturvimsamsa" -> 24
            "D27 Saptavimsamsa" -> 27
            "D30 Trimsamsa" -> 30
            "D40 Khavedamsa" -> 40
            "D45 Akshavedamsa" -> 45
            "D60 Shastiamsa" -> 60
            else -> 1
        }

        if (factor == 1) return d1Data

        val ascD1RashiNo = getRashiNumber(d1Data.ascendant)
        val d1AscDeg = if (d1Data.planetaryPositions.isNotEmpty()) {
            parseDegreeDouble(d1Data.planetaryPositions.first().degree) // Approx
        } else {
            12.5
        }
        val ascDivRashiNo = computeDivRashi(ascD1RashiNo, d1AscDeg, factor)

        val finalPlanets = d1Data.planetaryPositions.map { planet ->
            val rashiNo = getRashiNumber(planet.sign)
            val degDouble = parseDegreeDouble(planet.degree)
            val divRashiNo = computeDivRashi(rashiNo, degDouble, factor)
            val divRashiName = getRashiNameByNumber(divRashiNo)

            val houseNo = ((divRashiNo - ascDivRashiNo + 12) % 12) + 1

            planet.copy(
                sign = divRashiName,
                house = houseNo,
                degree = String.format("%.2f°", degDouble)
            )
        }

        val finalHouses = List(12) { i ->
            val hNo = i + 1
            val rNo = ((ascDivRashiNo + i - 1) % 12) + 1
            val rName = getRashiNameByNumber(rNo)
            val planetsInHouse = finalPlanets.filter { it.house == hNo }.map { getPlanetShortSymbol(it.planet) }.toMutableList()
            if (hNo == 1) {
                planetsInHouse.add(0, "As")
            }
            HouseDetail(
                houseNumber = hNo,
                rashiNumber = rNo,
                rashiName = rName,
                planets = planetsInHouse
            )
        }

        return d1Data.copy(
            ascendant = getRashiFullName(ascDivRashiNo),
            planetaryPositions = finalPlanets,
            houses = finalHouses
        )
    }

    private fun computeDivRashi(rashiNo: Int, degreeVal: Double, divisor: Int): Int {
        val divisionArc = 30.0 / divisor
        val part = (degreeVal / divisionArc).toInt().coerceIn(0, divisor - 1) + 1

        return when (divisor) {
            2 -> { // Hora
                // Odd signs (Aries, Gemini...): 1st is Sun (Leo=5), 2nd is Moon (Cancer=4)
                // Even signs: 1st is Moon (Cancer=4), 2nd is Sun (Leo=5)
                val isOdd = rashiNo % 2 != 0
                if (isOdd) {
                    if (part == 1) 5 else 4
                } else {
                    if (part == 1) 4 else 5
                }
            }
            3 -> { // Drekkana
                // 1st part: Same sign
                // 2nd part: 5th sign
                // 3rd part: 9th sign
                val shift = when (part) {
                    1 -> 0
                    2 -> 4
                    3 -> 8
                    else -> 0
                }
                ((rashiNo + shift - 1) % 12) + 1
            }
            4 -> { // Chaturthamsa
                // 1st: Same sign
                // 2nd: 4th sign
                // 3rd: 7th sign
                // 4th: 10th sign
                val shift = (part - 1) * 3
                ((rashiNo + shift - 1) % 12) + 1
            }
            7 -> { // Saptamsa
                // Odd signs: count from same sign
                // Even signs: count from 7th sign from same
                val start = if (rashiNo % 2 != 0) rashiNo else ((rashiNo + 6 - 1) % 12) + 1
                ((start + part - 2) % 12) + 1
            }
            9 -> { // Navamsa
                // Aries (1), Leo (5), Sag (9) -> starts from Aries (1)
                // Taurus (2), Virgo (6), Cap (10) -> starts from Capricorn (10)
                // Gemini (3), Libra (7), Aqu (11) -> starts from Libra (7)
                // Cancer (4), Scor (8), Pis (12) -> starts from Cancer (4)
                val start = when (rashiNo) {
                    1, 5, 9 -> 1
                    2, 6, 10 -> 10
                    3, 7, 11 -> 7
                    4, 8, 12 -> 4
                    else -> 1
                }
                ((start + part - 2) % 12) + 1
            }
            10 -> { // Dashamsa
                // Odd signs: starts from same sign
                // Even signs: starts from 9th sign
                val start = if (rashiNo % 2 != 0) rashiNo else ((rashiNo + 8 - 1) % 12) + 1
                ((start + part - 2) % 12) + 1
            }
            12 -> { // Dwadasamsa
                // count starts from same sign
                ((rashiNo + part - 2) % 12) + 1
            }
            else -> { // Standard cyclic partition fallback
                val startSign = rashiNo
                ((startSign + part - 2) % 12) + 1
            }
        }
    }
}
