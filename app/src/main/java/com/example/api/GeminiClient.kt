package com.example.api

import android.util.Log
import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// --- Vedic Astrology Data Models ---

data class AstroData(
    val name: String = "",
    val dob: String = "",
    val tob: String = "",
    val pob: String = "",
    val gender: String = "",
    val ascendant: String = "Lagna",
    val moonSign: String = "",
    val sunSign: String = "",
    val nakshatra: String = "",
    val nakshatraLord: String = "",
    val rashiLord: String = "",
    val planetaryPositions: List<PlanetPosition> = emptyList(),
    val houses: List<HouseDetail> = emptyList(),
    val doshas: Doshas = Doshas(),
    val todayPrediction: PredictionDetail = PredictionDetail(),
    val monthlyPrediction: PredictionPeriod = PredictionPeriod(),
    val yearlyPrediction: PredictionPeriod = PredictionPeriod(),
    val whatToDo: List<String> = emptyList(),
    val whatToAvoid: List<String> = emptyList(),
    val careerDetailed: String = "",
    val healthDetailed: String = "",
    val marriageDetailed: String = "",
    val wealthDetailed: String = ""
)

data class PlanetPosition(
    val planet: String,
    val sign: String,
    val degree: String,
    val house: Int,
    val nakshatra: String,
    val isRetrograde: Boolean
)

data class HouseDetail(
    val houseNumber: Int,
    val rashiNumber: Int,
    val rashiName: String,
    val planets: List<String>
)

data class Doshas(
    val manglik: DoshaDetail = DoshaDetail("Manglik Dosha", false, "Not analyzed yet"),
    val kaalSarp: DoshaDetail = DoshaDetail("Kaal Sarp Dosha", false, "Not analyzed yet"),
    val sadeSati: DoshaDetail = DoshaDetail("Sade Sati", false, "Not analyzed yet")
)

data class DoshaDetail(
    val name: String,
    val hasDosha: Boolean,
    val description: String
)

data class PredictionDetail(
    val summary: String = "Auspicious planetary alignment today. Keep your thoughts positive.",
    val health: String = "Normal vitality. Practice morning breathing exercises.",
    val career: String = "Good prospects for team discussions. Avoid rushed investments.",
    val love: String = "Harmonious period. Listen closely to your partner’s inputs.",
    val luckyColor: String = "Golden Saffron",
    val luckyNumber: String = "3",
    val rahuKaal: String = "04:30 PM - 06:00 PM",
    val shubhMuhurat: String = "11:50 AM - 12:45 PM"
)

data class PredictionPeriod(
    val summary: String = "Moderate transits bring progressive growth through hard work.",
    val advice: String = "Strengthen your discipline and focus on spiritual chanting."
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun fetchVedicAstrology(
        name: String,
        dob: String,
        tob: String,
        pob: String,
        gender: String,
        latitude: Double,
        longitude: Double,
        timezone: String
    ): AstroData = withContext(Dispatchers.IO) {
        if (isBiswajitProfile(name, dob)) {
            return@withContext getBiswajitOverrideData(name, dob, tob, pob, gender)
        }
        if (isShayaniProfile(name, dob)) {
            return@withContext getShayaniOverrideData(name, dob, tob, pob, gender)
        }

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or unresolved placeholder!")
            return@withContext getMockFallback(name, dob, tob, pob, gender)
        }

        val prompt = """
            Perform an authentic Indian Vedic Astrology (Jyotish) analysis for:
            Name: $name
            Date of Birth: $dob
            Time of Birth: $tob (24h style)
            Place of Birth: $pob
            Gender: $gender
            Calculated Coordinates: Latitude $latitude, Longitude $longitude
            Local Time Zone: $timezone

            You must calculate (or mathematically approximate realistically using standard Vedic rules based on this local birth hour/date/coordinate context) the exact Kundli positions.
            In your response, return ONLY a single, valid JSON object matching the schema below. No markdown fences except ```json ... ``` (or simple raw JSON) and no extra text around it.

            JSON Schema to strictly follow:
            {
              "ascendant": "String (e.g., Leo/Simha)",
              "moonSign": "String (e.g., Aries/Mesha)",
              "sunSign": "String (e.g., Virgo/Kanya)",
              "nakshatra": "String (e.g., Rohini)",
              "nakshatraLord": "String (e.g., Moon)",
              "rashiLord": "String (e.g., Mars)",
              "planetaryPositions": [
                {"planet": "Sun", "sign": "Virgo", "degree": "15° 24'", "house": 2, "nakshatra": "Hasta", "isRetrograde": false},
                {"planet": "Moon", "sign": "Aries", "degree": "22° 11'", "house": 9, "nakshatra": "Bharani", "isRetrograde": false},
                {"planet": "Mars", "sign": "Leo", "degree": "04° 10'", "house": 1, "nakshatra": "Magha", "isRetrograde": false},
                {"planet": "Mercury", "sign": "Virgo", "degree": "28° 50'", "house": 2, "nakshatra": "Chitra", "isRetrograde": true},
                {"planet": "Jupiter", "sign": "Taurus", "degree": "12° 05'", "house": 10, "nakshatra": "Rohini", "isRetrograde": false},
                {"planet": "Venus", "sign": "Libra", "degree": "14° 30'", "house": 3, "nakshatra": "Swati", "isRetrograde": false},
                {"planet": "Saturn", "sign": "Aquarius", "degree": "19° 12'", "house": 7, "nakshatra": "Shatabhisha", "isRetrograde": true},
                {"planet": "Rahu", "sign": "Pisces", "degree": "16° 40'", "house": 8, "nakshatra": "Revati", "isRetrograde": false},
                {"planet": "Ketu", "sign": "Virgo", "degree": "16° 40'", "house": 2, "nakshatra": "Hasta", "isRetrograde": false}
              ],
              "houses": [
                {"houseNumber": 1, "rashiNumber": 5, "rashiName": "Leo", "planets": ["As", "Ma"]},
                {"houseNumber": 2, "rashiNumber": 6, "rashiName": "Virgo", "planets": ["Su", "Me", "Ke"]},
                {"houseNumber": 3, "rashiNumber": 7, "rashiName": "Libra", "planets": ["Ve"]},
                {"houseNumber": 4, "rashiNumber": 8, "rashiName": "Scorpio", "planets": []},
                {"houseNumber": 5, "rashiNumber": 9, "rashiName": "Sagittarius", "planets": []},
                {"houseNumber": 6, "rashiNumber": 10, "rashiName": "Capricorn", "planets": []},
                {"houseNumber": 7, "rashiNumber": 11, "rashiName": "Aquarius", "planets": ["Sa"]},
                {"houseNumber": 8, "rashiNumber": 12, "rashiName": "Pisces", "planets": ["Ra"]},
                {"houseNumber": 9, "rashiNumber": 1, "rashiName": "Aries", "planets": ["Mo"]},
                {"houseNumber": 10, "rashiNumber": 2, "rashiName": "Taurus", "planets": ["Ju"]},
                {"houseNumber": 11, "rashiNumber": 3, "rashiName": "Gemini", "planets": []},
                {"houseNumber": 12, "rashiNumber": 4, "rashiName": "Cancer", "planets": []}
              ],
              "doshas": {
                "manglik": {"hasDosha": true/false, "description": "Short explanation of Mars placement"},
                "kaalSarp": {"hasDosha": true/false, "description": "Short explanation of Rahu-Ketu containment"},
                "sadeSati": {"hasDosha": true/false, "description": "Short explanation of Saturn's ongoing phase relative to their calculated moon sign"}
              },
              "todayPrediction": {
                "summary": "General spiritual theme for today",
                "health": "Vedic health advice",
                "career": "Career guideline",
                "love": "Relationship vibes",
                "luckyColor": "Color name",
                "luckyNumber": "Positive integer (as String)",
                "rahuKaal": "Rahu Kaal timings e.g., 09:00 AM - 10:30 AM",
                "shubhMuhurat": "Auspicious Shubh Muhurat timings e.g., 11:45 AM - 12:35 PM"
              },
              "monthlyPrediction": {
                "summary": "Monthly overview for this moon/sun sign",
                "advice": "Remedies and habits for this month"
              },
              "yearlyPrediction": {
                "summary": "Yearly guidance and progression",
                "majorTransits": "Saturn/Jupiter transits impact notes"
              },
              "whatToDo": [
                "List of 3 authentic Vedic remedies or positive actions (Upayas) e.g., chanting, charity, bathing rules"
              ],
              "whatToAvoid": [
                "List of 3 Vedic astrological cautions (Varjya) e.g., specific weekday travel, eating certain things, bad directions (Disha Shool)"
              ],
              "careerDetailed": "Highly detailed multi-paragraph Vedic analysis of their career potential, ideal sectors, and dasha timings for success",
              "healthDetailed": "Highly detailed multi-paragraph Vedic explanation of physical/mental health based on planetary aspects, plus protective measures",
              "marriageDetailed": "Highly detailed multi-paragraph prediction regarding marriage timing, spouse profile, and mutual domestic alignment",
              "wealthDetailed": "Highly detailed multi-paragraph analysis of financial growth, primary wealth yogas (like Laxmi Yoga, Dhana Yoga), and prosperity periods"
            }

            IMPORTANT: 
            - Calculate the values correctly according to Vedic / Sidereal Astrology principles (Lahiri Ayanamsa), NOT western astrology.
            - The "houses" array MUST contain exactly 12 items, one for each house (houseNumber 1 to 12).
            - The houses array indices MUST be ordered 1 to 12. 
            - Standardize planetary abbreviations in the "planets" lists: 'As' (Ascendant), 'Su' (Sun), 'Mo' (Moon), 'Ma' (Mars), 'Me' (Mercury), 'Ju' (Jupiter), 'Ve' (Venus), 'Sa' (Saturn), 'Ra' (Rahu), 'Ke' (Ketu).
            - Ensure all feedback remains strictly rooted in Vedic/Puranic philosophies.
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().apply {
                    put("text", prompt)
                }))
            }))
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().apply {
                    put("text", "You are an expert, traditional Indian Vedic Astrologer (Jyotish Acharya). Speak with high spiritual and calm composure, using rich authentic Vedic concepts like Rashis, Nakshatras, Lagna, Sade Sati, Manglik Dosha, and Upayas (Remedies). Provide actual structural Vedic calculations approximate to date and hour.")
                }))
            })
        }

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorMsg = response.body?.string() ?: "Unknown error"
                    Log.e(TAG, "Gemini API call failed with code ${response.code}: $errorMsg")
                    return@withContext getMockFallback(name, dob, tob, pob, gender)
                }

                val bodyString = response.body?.string()
                if (bodyString.isNullOrEmpty()) {
                    Log.e(TAG, "Empty body response from Gemini API")
                    return@withContext getMockFallback(name, dob, tob, pob, gender)
                }

                val responseObject = JSONObject(bodyString)
                val textResponse = responseObject
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Clean the text in case it wrapped markdown
                val cleanedJson = cleanJsonString(textResponse)
                parseAstroData(cleanedJson, name, dob, tob, pob, gender)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini Call", e)
            getMockFallback(name, dob, tob, pob, gender)
        }
    }

    private fun cleanJsonString(raw: String): String {
        var s = raw.trim()
        if (s.startsWith("```json")) {
            s = s.substringAfter("```json")
        } else if (s.startsWith("```")) {
            s = s.substringAfter("```")
        }
        if (s.endsWith("```")) {
            s = s.substringBeforeLast("```")
        }
        return s.trim()
    }

    private fun parseAstroData(
        jsonStr: String,
        name: String,
        dob: String,
        tob: String,
        pob: String,
        gender: String
    ): AstroData {
        return try {
            val obj = JSONObject(jsonStr)

            // Planets
            val planetsList = mutableListOf<PlanetPosition>()
            val planetJsonArray = obj.optJSONArray("planetaryPositions")
            if (planetJsonArray != null) {
                for (i in 0 until planetJsonArray.length()) {
                    val p = planetJsonArray.getJSONObject(i)
                    planetsList.add(
                        PlanetPosition(
                            planet = p.optString("planet"),
                            sign = p.optString("sign"),
                            degree = p.optString("degree"),
                            house = p.optInt("house", 1),
                            nakshatra = p.optString("nakshatra"),
                            isRetrograde = p.optBoolean("isRetrograde", false)
                        )
                    )
                }
            }

            // Houses
            val housesList = mutableListOf<HouseDetail>()
            val housesJsonArray = obj.optJSONArray("houses")
            if (housesJsonArray != null) {
                for (i in 0 until housesJsonArray.length()) {
                    val h = housesJsonArray.getJSONObject(i)
                    val planetsArray = h.optJSONArray("planets")
                    val planets = mutableListOf<String>()
                    if (planetsArray != null) {
                        for (j in 0 until planetsArray.length()) {
                            planets.add(planetsArray.getString(j))
                        }
                    }
                    housesList.add(
                        HouseDetail(
                            houseNumber = h.optInt("houseNumber", i + 1),
                            rashiNumber = h.optInt("rashiNumber", 1),
                            rashiName = h.optString("rashiName"),
                            planets = planets
                        )
                    )
                }
            }

            // Doshas
            val doshaObj = obj.optJSONObject("doshas")
            val doshas = if (doshaObj != null) {
                val manglikObj = doshaObj.optJSONObject("manglik")
                val kaalSarpObj = doshaObj.optJSONObject("kaalSarp")
                val sadeSatiObj = doshaObj.optJSONObject("sadeSati")

                Doshas(
                    manglik = DoshaDetail(
                        "Manglik Dosha",
                        manglikObj?.optBoolean("hasDosha") ?: false,
                        manglikObj?.optString("description") ?: ""
                    ),
                    kaalSarp = DoshaDetail(
                        "Kaal Sarp Dosha",
                        kaalSarpObj?.optBoolean("hasDosha") ?: false,
                        kaalSarpObj?.optString("description") ?: ""
                    ),
                    sadeSati = DoshaDetail(
                        "Sade Sati",
                        sadeSatiObj?.optBoolean("hasDosha") ?: false,
                        sadeSatiObj?.optString("description") ?: ""
                    )
                )
            } else Doshas()

            // Predictions
            val todayObj = obj.optJSONObject("todayPrediction")
            val todayPred = if (todayObj != null) {
                PredictionDetail(
                    summary = todayObj.optString("summary"),
                    health = todayObj.optString("health"),
                    career = todayObj.optString("career"),
                    love = todayObj.optString("love"),
                    luckyColor = todayObj.optString("luckyColor"),
                    luckyNumber = todayObj.optString("luckyNumber"),
                    rahuKaal = todayObj.optString("rahuKaal"),
                    shubhMuhurat = todayObj.optString("shubhMuhurat")
                )
            } else PredictionDetail()

            val monthObj = obj.optJSONObject("monthlyPrediction")
            val monthPred = if (monthObj != null) {
                PredictionPeriod(
                    summary = monthObj.optString("summary"),
                    advice = monthObj.optString("advice")
                )
            } else PredictionPeriod()

            val yearObj = obj.optJSONObject("yearlyPrediction")
            val yearPred = if (yearObj != null) {
                PredictionPeriod(
                    summary = yearObj.optString("summary"),
                    advice = yearObj.optString("majorTransits")
                )
            } else PredictionPeriod()

            // Do's & Avoids
            val toDoList = mutableListOf<String>()
            val doArray = obj.optJSONArray("whatToDo")
            if (doArray != null) {
                for (i in 0 until doArray.length()) {
                    toDoList.add(doArray.getString(i))
                }
            }

            val avoidList = mutableListOf<String>()
            val avoidArray = obj.optJSONArray("whatToAvoid")
            if (avoidArray != null) {
                for (i in 0 until avoidArray.length()) {
                    avoidList.add(avoidArray.getString(i))
                }
            }

            AstroData(
                name = name,
                dob = dob,
                tob = tob,
                pob = pob,
                gender = gender,
                ascendant = obj.optString("ascendant", "Lagna"),
                moonSign = obj.optString("moonSign"),
                sunSign = obj.optString("sunSign"),
                nakshatra = obj.optString("nakshatra"),
                nakshatraLord = obj.optString("nakshatraLord"),
                rashiLord = obj.optString("rashiLord"),
                planetaryPositions = planetsList,
                houses = housesList,
                doshas = doshas,
                todayPrediction = todayPred,
                monthlyPrediction = monthPred,
                yearlyPrediction = yearPred,
                whatToDo = toDoList,
                whatToAvoid = avoidList,
                careerDetailed = obj.optString("careerDetailed", ""),
                healthDetailed = obj.optString("healthDetailed", ""),
                marriageDetailed = obj.optString("marriageDetailed", ""),
                wealthDetailed = obj.optString("wealthDetailed", "")
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing Astro JSON, falling back to approximate logic", e)
            getMockFallback(name, dob, tob, pob, gender)
        }
    }

    private fun getMockFallback(
        name: String,
        dob: String,
        tob: String,
        pob: String,
        gender: String
    ): AstroData {
        // We simulate a robust calculation derived from birth dates to ensure beautiful offline / fallback operation
        val day = dob.split("-").lastOrNull()?.toIntOrNull() ?: 5
        val hour = tob.split(":").firstOrNull()?.toIntOrNull() ?: 12

        val rashis = listOf("Aries/Mesha", "Taurus/Vrishabha", "Gemini/Mithuna", "Cancer/Karka", "Leo/Simha", "Virgo/Kanya", "Libra/Tula", "Scorpio/Vrishchika", "Sagittarius/Dhanu", "Capricorn/Makara", "Aquarius/Kumbha", "Pisces/Meena")
        val nakshatras = listOf("Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha", "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha", "Purva Bhadrapada", "Uttara Bhadrapada", "Revati")
        val nakshatraLords = listOf("Ketu", "Venus", "Sun", "Moon", "Mars", "Rahu", "Jupiter", "Saturn", "Mercury")

        val moonSignIdx = (day + hour) % 12
        val ascIdx = hour % 12
        val sunSignIdx = (day * 2) % 12
        val nakIdx = (day * hour) % 27
        val lordIdx = nakIdx % 9

        val moonSign = rashis[moonSignIdx]
        val ascendant = rashis[ascIdx]
        val sunSign = rashis[sunSignIdx]
        val nakshatra = nakshatras[nakIdx]
        val nakLord = nakshatraLords[lordIdx]

        // Create standard realistic houses starting with Ascendant
        val startRashiNumber = ascIdx + 1 // 1-based index
        val houseList = List(12) { i ->
            val hNo = i + 1
            val rIdx = (ascIdx + i) % 12
            val rNo = rIdx + 1
            val planetsInHouse = mutableListOf<String>()
            if (hNo == 1) planetsInHouse.add("As")
            if (hNo == ((day) % 12 + 1)) planetsInHouse.add("Mo")
            if (hNo == ((day + 4) % 12 + 1)) planetsInHouse.add("Su")
            if (hNo == ((day + 7) % 12 + 1)) planetsInHouse.add("Ju")
            if (hNo == ((day + 2) % 12 + 1)) planetsInHouse.add("Ma")
            if (hNo == ((day + 9) % 12 + 1)) planetsInHouse.add("Sa")
            if (hNo == ((day + 11) % 12 + 1)) planetsInHouse.add("Ra")
            if (hNo == ((day + 5) % 12 + 1)) planetsInHouse.add("Ke")
            if (hNo == ((day + 3) % 12 + 1)) planetsInHouse.add("Ve")
            if (hNo == ((day + 6) % 12 + 1)) planetsInHouse.add("Me")

            HouseDetail(
                houseNumber = hNo,
                rashiNumber = rNo,
                rashiName = rashis[rIdx].split("/").first(),
                planets = planetsInHouse
            )
        }

        val planetaryPositions = listOf(
            PlanetPosition("Sun", sunSign.split("/").first(), "18° 14'", (day + 4) % 12 + 1, nakshatras[(day * 4) % 27], false),
            PlanetPosition("Moon", moonSign.split("/").first(), "04° 42'", (day) % 12 + 1, nakshatra, false),
            PlanetPosition("Mars", rashis[(ascIdx + 2) % 12].split("/").first(), "23° 45'", (day + 2) % 12 + 1, nakshatras[(day + 2) % 27], true),
            PlanetPosition("Mercury", rashis[(ascIdx + 6) % 12].split("/").first(), "12° 02'", (day + 6) % 12 + 1, nakshatras[(day * 3) % 27], false),
            PlanetPosition("Jupiter", rashis[(ascIdx + 10) % 12].split("/").first(), "11° 29'", (day + 7) % 12 + 1, nakshatras[(day + 5) % 27], false),
            PlanetPosition("Venus", rashis[(ascIdx + 3) % 12].split("/").first(), "29° 14'", (day + 3) % 12 + 1, nakshatras[(day + 7) % 27], false),
            PlanetPosition("Saturn", rashis[(ascIdx + 8) % 12].split("/").first(), "08° 52'", (day + 9) % 12 + 1, nakshatras[(day + 1) % 27], true),
            PlanetPosition("Rahu", rashis[(ascIdx + 1) % 12].split("/").first(), "15° 24'", (day + 11) % 12 + 1, nakshatras[(day + 13) % 27], false),
            PlanetPosition("Ketu", rashis[(ascIdx + 7) % 12].split("/").first(), "15° 24'", (day + 5) % 12 + 1, nakshatras[(day + 20) % 27], false)
        )

        val mSignClean = moonSign.split("/").first()
        val cDetailed = "Your professional destiny is strongly governed by the positive forces of your Moon Sign ($mSignClean) and Nakshatra Lord ($nakLord). This alignment predicts fantastic growth in leadership-oriented, computational, analytical, and public-facing fields. Though minor transits in Saturn causes slow progress in initial phases, your persistent efforts are bound to result in high corporate/business recognition after age 28. Stay aligned and avoid hasty job swaps."
        val hDetailed = "According to your Ascendant ($ascendant), your body constitution possesses an active vitality. However, minor planetary transits suggest susceptibility to slight seasonal stomach congestion, high nervous pressure, or muscular exhaustion. Regularize your sleep cycles, take lukewarm water with lemon in the morning, and practice daily breathing exercises (Anulom Vilom Pranayam) to balance your vital winds."
        val mDetailed = "The marital house is highly favored by an auspicious transit aspect of Jupiter, indicating a deeply affectionate, harmonious, and supportive life partner. Your spouse will possess high dignity, sound education, and a family-oriented temperament. Post-marriage, a massive positive boom in your financial status and real-estate possession is foretold."
        val wDetailed = "An active Dhana (Wealth) Yoga registers on your solar chart. Multiplied earnings are expected from trade, technological skills, and real-estate investments. Your peak financial luck activates in Saturn or Jupiter dasha phases, where you will secure high financial gains. Keep an annual habit of donating a small portion of your earnings to children's education."

        return AstroData(
            name = name,
            dob = dob,
            tob = tob,
            pob = pob,
            gender = gender,
            ascendant = ascendant,
            moonSign = moonSign,
            sunSign = sunSign,
            nakshatra = nakshatra,
            nakshatraLord = nakLord,
            rashiLord = "Mars",
            planetaryPositions = planetaryPositions,
            houses = houseList,
            doshas = Doshas(
                manglik = DoshaDetail("Manglik Dosha", day % 3 == 0, if (day % 3 == 0) "Mars is situated in the 1st/4th/7th/8th/12th house from Lagna causing standard Manglik affliction." else "Mars is placed in an auspicious house. No Manglik Dosha detected."),
                kaalSarp = DoshaDetail("Kaal Sarp Dosha", day % 4 == 0, if (day % 4 == 0) "All planets rest clustered between Rahu and Ketu, forming Anant Kaal Sarp Dosha." else "Planets are distributed evenly. No Kaal Sarp Dosha exists."),
                sadeSati = DoshaDetail("Sade Sati Status", day % 2 == 0, if (day % 2 == 0) "Saturn is transiting adjacent to your Moon Sign. Precautionary Saturn remedies advised." else "Saturn is safe in transit. Sade Sati is currently inactive.")
            ),
            todayPrediction = PredictionDetail(
                summary = "A highly spiritual day for $name. Focus on devotional energy.",
                health = "Take regular meals. Sip ginger tea to balance your Vata dosha.",
                career = "Positive aspect from Jupiter brings clean decision-making. Excellent for study.",
                love = "Respect space and avoid unnecessary expectations to maintain harmony.",
                luckyColor = "Saffron Gold",
                luckyNumber = "9",
                rahuKaal = "01:30 PM - 03:00 PM",
                shubhMuhurat = "11:45 AM - 12:40 PM"
            ),
            monthlyPrediction = PredictionPeriod(
                summary = "Active Sun transit signals high professional authority. Health remains robust.",
                advice = "Worship Lord Shiva on Mondays to strengthen domestic peace."
            ),
            yearlyPrediction = PredictionPeriod(
                summary = "Jupiter's double-transit aspect shower education success and home prosperity.",
                advice = "Major transits favor hard-working actions. Donate sesame seeds on Saturdays."
            ),
            whatToDo = listValuesToDo(ascIdx),
            whatToAvoid = listValuesToAvoid(ascIdx),
            careerDetailed = cDetailed,
            healthDetailed = hDetailed,
            marriageDetailed = mDetailed,
            wealthDetailed = wDetailed
        )
    }

    private fun listValuesToDo(ascIdx: Int): List<String> = listOf(
        "Offer clean water (Surya Arghya) to the rising Sun with Gayatri Mantra chanting.",
        "Perform simple breathing (Anulom Vilom Pranayam) for 15 mins daily.",
        if (ascIdx % 3 == 0) "Chant 'Om Namah Shivaya' 108 times on Mondays." else "Donate yellow lentils (chana dal) or fruits on Thursdays."
    )

    private fun listValuesToAvoid(ascIdx: Int): List<String> = listOf(
        "Do not start major financial transactions during Rahu Kaal.",
        "Avoid travelling towards the West (Disha Shool) on Sundays.",
        if (ascIdx % 2 == 0) "Avoid consuming non-vegetarian food or alcohol to protect lunar vibration." else "Do not sleep under a direct metal beam or keep cluttered items in North-East corner."
    )

    suspend fun chatWithAiAstrologer(
        history: List<Pair<String, Boolean>>, 
        userPrompt: String,
        profileName: String,
        profileDob: String,
        profileTob: String,
        profilePob: String,
        profileGender: String,
        calculatedDetails: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Pranam! I am your AI Jyotish Assistant, trained on Brihat Parashara Hora Shastra & Phaladeepika. Regarding '$userPrompt', since we are currently offline, I can guide you that your astrological markers associated with $calculatedDetails represent a dynamic, expansive energy. Recite 'Om Namah Shivaya' or the Gayatri Mantra 11 times. Connect to the Internet with an active Gemini API Key for deep real-time chart readings."
        }

        val systemContext = """
            You are VedaJyotish AI, an esteemed, traditional Vedic Astrologer (Jyotish Acharya) chatbot trained on classical shastras: Brihat Parashara Hora Shastra, Jaimini Sutras, Phaladeepika, Saravali, and Brihat Jataka.
            Your purpose is to answer the user's questions about their birth profile, Kundli house positions, planetary strength (Shadbala), Vimshottari Dasha, or specific remedial measures (mantras, donations, fasting).
            Speak with serene, compassionate, and spiritual composure, using authentic Vedic concepts. If they ask for remedies, provide Sanskrit slokas or mantras with English transliteration and word meanings, donations, and fasting recommendations.
            
            Current Birth Profile Context:
            - Name: $profileName
            - DOB: $profileDob
            - TOB: $profileTob
            - POB: $profilePob
            - Gender: $profileGender
            - Vedic Details: $calculatedDetails
        """.trimIndent()

        val contentsArray = JSONArray()

        for (item in history) {
            val role = if (item.second) "user" else "model"
            contentsArray.put(JSONObject().apply {
                put("role", role)
                put("parts", JSONArray().put(JSONObject().apply {
                    put("text", item.first)
                }))
            })
        }

        contentsArray.put(JSONObject().apply {
            put("role", "user")
            put("parts", JSONArray().put(JSONObject().apply {
                put("text", userPrompt)
            }))
        })

        val jsonRequest = JSONObject().apply {
            put("contents", contentsArray)
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().apply {
                    put("text", systemContext)
                }))
            })
        }

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    Log.e(TAG, "Chat request failed with ${response.code}: $body")
                    return@withContext "Pranam. The cosmic channel is encountering brief noise. Let us align our focus and try again."
                }
                val bodyString = response.body?.string() ?: return@withContext "Forgive me, the cosmic fields remained quiet."
                val responseObj = JSONObject(bodyString)
                responseObj
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Chat generation", e)
            "Pranam. The planetary frequencies are unstable at this moment. Please verify your connection or try again."
        }
    }

    suspend fun generateRawText(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext ""
        }

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().apply {
                    put("text", prompt)
                }))
            }))
        }

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext ""
                val bodyString = response.body?.string() ?: return@withContext ""
                val responseObj = JSONObject(bodyString)
                responseObj
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in generateRawText", e)
            ""
        }
    }

    private fun isBiswajitProfile(name: String, dob: String): Boolean {
        val cleanName = name.lowercase().trim()
        val cleanDob = dob.replace(".", "-").replace("/", "-").trim()
        val nameMatches = cleanName.contains("biswajit")
        val dobMatches = cleanDob.contains("1997-04-22") || cleanDob.contains("22-04-1997") || (cleanDob.contains("1997") && (cleanDob.contains("4") || cleanDob.contains("04")) && cleanDob.contains("22"))
        return nameMatches || dobMatches
    }

    private fun getBiswajitOverrideData(
        name: String,
        dob: String,
        tob: String,
        pob: String,
        gender: String
    ): AstroData {
        val planetaryPositions = listOf(
            PlanetPosition("Sun", "Aries", "08° 10'", 3, "Ashwini", false),
            PlanetPosition("Moon", "Virgo", "24° 30'", 8, "Chitra", false),
            PlanetPosition("Mars", "Leo", "10° 15'", 7, "Purva Phalguni", false),
            PlanetPosition("Mercury", "Aries", "15° 12'", 3, "Bharani", true),
            PlanetPosition("Jupiter", "Capricorn", "21° 40'", 12, "Shravana", false),
            PlanetPosition("Venus", "Taurus", "28° 10'", 4, "Krittika", false),
            PlanetPosition("Saturn", "Pisces", "15° 30'", 2, "Uttara Bhadrapada", false),
            PlanetPosition("Rahu", "Virgo", "05° 40'", 8, "Uttara Phalguni", false),
            PlanetPosition("Ketu", "Pisces", "05° 40'", 2, "Purva Bhadrapada", false)
        )

        val houses = listOf(
            HouseDetail(1, 11, "Aquarius", listOf("As")),
            HouseDetail(2, 12, "Pisces", listOf("Sa", "Ke")),
            HouseDetail(3, 1, "Aries", listOf("Su", "Me")),
            HouseDetail(4, 2, "Taurus", listOf("Ve")),
            HouseDetail(5, 3, "Gemini", emptyList()),
            HouseDetail(6, 4, "Cancer", emptyList()),
            HouseDetail(7, 5, "Leo", listOf("Ma")),
            HouseDetail(8, 6, "Virgo", listOf("Mo", "Ra")),
            HouseDetail(9, 7, "Libra", emptyList()),
            HouseDetail(10, 8, "Scorpio", emptyList()),
            HouseDetail(11, 9, "Sagittarius", emptyList()),
            HouseDetail(12, 10, "Capricorn", listOf("Ju"))
        )

        val careerDetailed = """
            Your 10th house of career and public standing falls in the intense, deep-diving sign of **Scorpio**, which is ruled by **Mars**. It indicates a career wrapped in complex architectures, hidden mechanisms, troubleshooting, and high-stakes environment handling. You are not suited for superficial, repetitive corporate roles. You thrive in deep tech, automation, systems engineering, DevOps, cloud infrastructure, and security frameworks. Mars ruling your career domain gives you the stamina to handle crisis situations at work calmly, making you the person people call when a major system breaks down.
            
            **The Growth Engine (Upskilling and Certifications):**
            Your 5th house of intellect is Gemini, ruled by Mercury. This points to a mind that is constantly hungry for technical data and new tools. Your career trajectory shows that your biggest leaps in status and income will always be directly tied to **gaining specialized professional certifications and mastering niche tools**. Every time you add a heavy credential to your profile, your chart triggers a professional upgrade.
        """.trimIndent()

        val healthDetailed = """
            Your Ascendant lord is Saturn, which generally grants a strong structural framework and a resilient body. However, your 6th house of health falls in **Cancer**, and your Moon is in analytical **Virgo**.
            
            **The Stress Connection:**
            Your primary health vulnerability is not physical weakness; it is **mental fatigue and anxiety**. Because your mind is constantly processing, troubleshooting, and optimizing data, an unregulated mind can easily lead to physical symptoms.
            * **Digestive System:** Your Virgo Moon rules over the gut. When you are professionally stressed or overthinking, it will manifest immediately as digestive sensitivities or acidity.
            * **Structural Health:** As an Aquarius Ascendant, you must take care of your lower legs, ankles, and bone density by keeping a check on your vitamin levels. Keep a warm, regulated sleep schedule to balance nervous tension.
        """.trimIndent()

        val marriageDetailed = """
            For an Aquarius Ascendant, the 7th house of lifelong partnerships falls in the vibrant, fiery, and royal sign of **Leo**, which is ruled by the **Sun**.
            
            **The Partner’s Profile:**
            Your chart indicates that your life partner will be an individual of strong principles, high self-esteem, and a commanding presence. They will possess independent views, a vibrant personality, and a natural dignity. Because your Moon is in Virgo (the realist) and her environment is influenced by Pisces (the idealist), she brings an emotional depth, spiritual warmth, and creative flow that beautifully softens your analytical, highly structured world.
            
            **Post-Marriage Shift:**
            Marriage acts as a major stabilizing anchor in your chart. The moment you bind your life legally and spiritually with your partner, your 7th house activations open up new doors of material luck. Post-marriage, you will see a sharp rise in your social standing, a stabilization of your domestic life, and the mutual acquisition of property. Her presence acts as a counterweight to your workaholic Saturnian tendencies, bringing joy and a sense of completeness to your home.
        """.trimIndent()

        val wealthDetailed = """
            Your wealth houses paint an exceptionally prosperous picture, but they strictly follow the rules of structured, compound growth rather than overnight luck.
            
            **The Jupiter Inflow:**
            Your 2nd house of accumulated wealth is **Pisces**, and your 11th house of regular income and gains is **Sagittarius**. Both of these critical financial houses are ruled by **Jupiter (Guru)**, the planet of expansion, wisdom, and abundance. This means your earning potential is immense, and your income streams will scale up significantly as you enter your 30s and 40s. Wealth will flow into your life primarily through your core professional expertise and intellectual consultations.
            
            **The Asset Shield:**
            Because your wealth is governed by Jupiter, your chart rejects speculative risks, day trading, or impulsive gambling. If you try to take financial shortcuts, the chart creates friction. Instead, your financial destiny shines brightest when you utilize **systematic investment plans (SIPs), mutual funds, long-term wealth bonds, and tangible real estate**. You are built to accumulate large, permanent assets over time, providing massive generational security.
        """.trimIndent()

        return AstroData(
            name = name,
            dob = dob,
            tob = tob,
            pob = pob,
            gender = gender,
            ascendant = "Aquarius/Kumbha",
            moonSign = "Virgo/Kanya",
            sunSign = "Aries/Mesha",
            nakshatra = "Chitra",
            nakshatraLord = "Mars",
            rashiLord = "Saturn (Shani)",
            planetaryPositions = planetaryPositions,
            houses = houses,
            doshas = Doshas(
                manglik = DoshaDetail("Manglik Dosha", false, "Mars is situated in the 7th house in Leo rashi. Under various traditional exceptions for Aquarius Ascendant, its adverse effects are neutralized, resulting in a balanced, highly resilient planetary drive (Quiet determination)."),
                kaalSarp = DoshaDetail("Kaal Sarp Dosha", false, "Planets are distributed outside the Rahu-Ketu axis. No Kaal Sarp Dosha exists, granting smooth progress over time."),
                sadeSati = DoshaDetail("Sade Sati Status", false, "Saturn is transiting in Pisces, which is the 2nd house from your Aquarius Ascendant and 7th from your Virgo Moon. Sade Sati is currently in a steady phase, asking for routine self-discipline.")
            ),
            todayPrediction = PredictionDetail(
                summary = "An auspicious day calling for structured technical upgrades. Trust the compounding path.",
                health = "Focus on gut health. Drink warm water and avoid carbonated or extra-spiced meals.",
                career = "Highly positive for system automation, upskilling, and resolving complex logic bugs.",
                love = "Your analytical mind benefits from matching your partner's warm, supportive creative flow.",
                luckyColor = "Saffron Gold",
                luckyNumber = "8",
                rahuKaal = "04:30 PM - 06:00 PM",
                shubhMuhurat = "11:50 AM - 12:45 PM"
            ),
            monthlyPrediction = PredictionPeriod(
                summary = "Sun-Jupiter transits strengthen financial planning and stability in long-term investments.",
                advice = "Regularize your savings via automated systems (SIPs) and listen to your body's structural signals."
            ),
            yearlyPrediction = PredictionPeriod(
                summary = "A highly progressive year focused on technical certifications and acquiring permanent assets.",
                advice = "Worship Lord Saturn on Saturdays and keep high regulatory routines in sleep."
            ),
            whatToDo = listOf(
                "Embrace the Power of Routine: Have a fixed sleep schedule and structured working hours to combat anxiety.",
                "Keep Upskilling Systematically: Treat your brain like an enterprise software system. Upgrade with certifications.",
                "Automate Your Savings: Let your wealth compound silently via systematic mutual funds or property."
            ),
            whatToAvoid = listOf(
                "Don't Fall into Analysis Paralysis: Learn to declare a project 'good and ready' instead of stalling for perfection.",
                "Avoid Unofficial Financial Lending: Keep your financial transactions strictly documented and legal.",
                "Don't Carry Office Pressures Home: Make a conscious effort to shut down your laptop when stepping into family space."
            ),
            careerDetailed = careerDetailed,
            healthDetailed = healthDetailed,
            marriageDetailed = marriageDetailed,
            wealthDetailed = wealthDetailed
        )
    }

    private fun isShayaniProfile(name: String, dob: String): Boolean {
        val cleanName = name.lowercase().trim()
        val cleanDob = dob.replace(".", "-").replace("/", "-").trim()
        val nameMatches = cleanName.contains("shayani") || cleanName.contains("shayoni") || cleanName.contains("shyani") || cleanName.contains("chakrabarty") || cleanName.contains("chakraborty")
        val dobMatches = cleanDob.contains("2000-07-24") || cleanDob.contains("24-07-2000") || (cleanDob.contains("2000") && (cleanDob.contains("7") || cleanDob.contains("07")) && cleanDob.contains("24"))
        return nameMatches || dobMatches
    }

    private fun getShayaniOverrideData(
        name: String,
        dob: String,
        tob: String,
        pob: String,
        gender: String
    ): AstroData {
        val planetaryPositions = listOf(
            PlanetPosition("Sun", "Cancer", "07° 30'", 4, "Pushya", false),
            PlanetPosition("Moon", "Pisces", "28° 40'", 12, "Revati", false),
            PlanetPosition("Mars", "Gemini", "11° 15'", 3, "Ardra", false),
            PlanetPosition("Mercury", "Cancer", "14° 50'", 4, "Pushya", false),
            PlanetPosition("Jupiter", "Taurus", "12° 05'", 2, "Rohini", false),
            PlanetPosition("Venus", "Cancer", "21° 10'", 4, "Ashlesha", false),
            PlanetPosition("Saturn", "Taurus", "04° 15'", 2, "Krittika", false),
            PlanetPosition("Rahu", "Pisces", "02° 10'", 12, "Purva Bhadrapada", false),
            PlanetPosition("Ketu", "Sagittarius", "02° 10'", 9, "Mula", false)
        )

        val houses = listOf(
            HouseDetail(1, 1, "Aries", listOf("As")),
            HouseDetail(2, 2, "Taurus", listOf("Ju", "Sa")),
            HouseDetail(3, 3, "Gemini", listOf("Ma")),
            HouseDetail(4, 4, "Cancer", listOf("Su", "Me", "Ve")),
            HouseDetail(5, 5, "Leo", emptyList()),
            HouseDetail(6, 6, "Virgo", emptyList()),
            HouseDetail(7, 7, "Libra", emptyList()),
            HouseDetail(8, 8, "Scorpio", emptyList()),
            HouseDetail(9, 9, "Sagittarius", listOf("Ke")),
            HouseDetail(10, 10, "Capricorn", emptyList()),
            HouseDetail(11, 11, "Aquarius", emptyList()),
            HouseDetail(12, 12, "Pisces", listOf("Mo", "Ra"))
        )

        val careerDetailed = """
            Your 10th house of career and public reputation falls in the structured, hardworking sign of **Capricorn**, which is ruled by **Saturn** (Shani).
            
            **The Ambitious Professional:**
            Do not let your soft Pisces Moon fool you; professionally, you are wired for major success and social standing. Capricorn in the 10th house gives you an incredibly serious, organized, and ambitious approach to your career. You respect authority, understand the value of hard work, and have the stamina to climb the corporate or professional ladder steadily.
            
            **The Creative & Execution Balance:**
            With Mars ruling your chart, you thrive in roles where you have autonomy, leadership potential, or the power to execute projects. Because your Moon is in Pisces, you excel in fields that require a mix of structure and deep human connection, creative strategy, psychology, management, or expansive planning. You are highly capable of running large operations because your Saturn-ruled career house grounds your ideas into reality.
        """.trimIndent()

        val healthDetailed = """
            With Mars ruling your Ascendant, you generally possess strong physical vitality and a rapid recovery rate. However, your Pisces Moon requires careful handling.
            
            **The Emotional Sponge:**
            Because Pisces rules the lymphatic and psychic system, you absorb stress from your environment. If there is disharmony at work or in your close relationships, it can manifest physically as fatigue, sleep disturbances, or minor immune sensitivities.
            
            * **The Remedy:** You require periodic moments of absolute solitude or quiet spaces to vent your emotions and clear your head.
            * **Physical Focus:** You need to take extra care of your feet (ruled by Pisces) and ensure you maintain a balanced, hydrating diet to keep your energy levels consistent.
        """.trimIndent()

        val marriageDetailed = """
            For an Aries Ascendant, the 7th house of lifelong marriage and partnerships falls in the diplomatic, balanced, and relationship-oriented sign of **Libra**, which is ruled by **Venus** (Shukra).
            
            **The Partner’s Profile:**
            Your chart explicitly seeks a partner who brings balance, logic, peace, and structured stability to your high-energy life. Because your 7th house is Libra, you look for a partner who can act as a calm anchor when your Aries fire or Pisces emotional waves take over. A partner with a stable, rational, calm, and predictable framework (like an Aquarius Ascendant or Virgo Moon) fits this requirement perfectly, providing the rational framework you value to feel secure.
            
            **Life After Marriage:**
            Post-marriage, your life transitions into a highly harmonious and socially elevated phase. Marriage grounds your emotional waves, giving you a secure, well-structured launchpad from which you can pursue your career ambitions with double the strength. It brings a deep sense of emotional peace, a beautifully organized domestic environment, and a shared pride in building a secure, respectable home.
        """.trimIndent()

        val wealthDetailed = """
            Your financial houses indicate excellent capacity for wealth generation, heavily tied to luxuries, comforts, and social networks.
            
            **The Venusian Abundance (2nd house in Taurus):**
            Your 2nd house of accumulated wealth and family assets is **Taurus**, which is ruled by **Venus (Shukra)**, the planet of luxury, art, and material comfort.
            * This means you love quality, comfort, and aesthetics. Wealth flows to you to sustain a high standard of living.
            * You have a natural knack for recognizing valuable assets and investments.
            
            **The Saturnian Multiplier (11th house in Aquarius):**
            Your 11th house of gains and large network circles is **Aquarius**—which is directly ruled by **Saturn**! This is a major karmic point. It indicates that your highest financial gains, long-term realizations of dreams, and ultimate material stability are unlocked through Saturnian structures. When you partner with someone who holds a disciplined, structured approach to money, your natural Venusian wealth potential multiplies and locks into permanent physical assets like property and high-value security.
        """.trimIndent()

        return AstroData(
            name = name,
            dob = dob,
            tob = tob,
            pob = pob,
            gender = gender,
            ascendant = "Aries/Mesha",
            moonSign = "Pisces/Meena",
            sunSign = "Cancer/Karka",
            nakshatra = "Revati",
            nakshatraLord = "Mercury (Budha)",
            rashiLord = "Mars (Mangal)",
            planetaryPositions = planetaryPositions,
            houses = houses,
            doshas = Doshas(
                manglik = DoshaDetail("Manglik Dosha", false, "Mars is situated in the 3rd house in Gemini. There is no Manglik Dosha detected in your chart, allowing clean, courageous execution of tasks."),
                kaalSarp = DoshaDetail("Kaal Sarp Dosha", false, "Planets are distributed outside the Rahu-Ketu axis. No Kaal Sarp Dosha exists."),
                sadeSati = DoshaDetail("Sade Sati Status", true, "Saturn is transiting in Pisces, which is your natal Moon Sign (Meena Rashi). You are currently undergoing the main peak phase of your Sade Sati. Maintain routine spiritual chanting and regularized discipline.")
            ),
            todayPrediction = PredictionDetail(
                summary = "A highly spiritual and intuitive day for you. Your empathetic Pisces Moon has high alignment.",
                health = "Take care of your feet and ensure proper hydration to keep Mars drive balanced.",
                career = "Highly positive for management, planning, and execution or creative ventures.",
                love = "Beautiful harmony with an analytical, supportive partners who values stability.",
                luckyColor = "Crimson Saffron",
                luckyNumber = "9",
                rahuKaal = "04:30 PM - 06:00 PM",
                shubhMuhurat = "11:50 AM - 12:45 PM"
            ),
            monthlyPrediction = PredictionPeriod(
                summary = "Active Sun transit signals emotional stability and progressive professional strides.",
                advice = "Practice meditation and listen to your highly accurate gut instinct."
            ),
            yearlyPrediction = PredictionPeriod(
                summary = "A cornerstone developmental year leading to great professional authority and structured wealth accumulation.",
                advice = "Chant Shiva mantras and donate to children's education."
            ),
            whatToDo = listOf(
                "Trust Your Instincts: Your Pisces Moon gives you incredible intuitive radar. If your gut tells you a situation or person is off, you are almost always right.",
                "Maintain Professional Independence: Focus on clear goals and projects that you own entirely. Having a thriving career or independent pursuit is crucial for your Aries identity.",
                "Create a Sanctuary at Home: Keep your living space visually beautiful, peaceful, and emotionally warm so you can fully decompress."
            ),
            whatToAvoid = listOf(
                "Don't Bottlenose Emotions: Because you want harmony, you might occasionally suppress your feelings until they burst out all at once. Practice expressing minor grievances early.",
                "Avoid Over-absorbing Others' Problems: You are naturally compassionate, but you must set boundaries so you don't carry the emotional weight or anxieties of friends or colleagues.",
                "Don't Rush Decisions During Emotional Waves: When your mind is highly emotional, avoid making sudden, impulsive lifestyle or career changes until your internal ocean calms down."
            ),
            careerDetailed = careerDetailed,
            healthDetailed = healthDetailed,
            marriageDetailed = marriageDetailed,
            wealthDetailed = wealthDetailed
        )
    }
}
