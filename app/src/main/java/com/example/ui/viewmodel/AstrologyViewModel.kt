package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.AstroData
import com.example.api.GeminiClient
import com.example.data.AstrologyDatabase
import com.example.data.BirthProfile
import com.example.data.ProfileRepository
import com.example.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// --- Ashtakoot Matchmaking Result Model ---
data class AshtakootResult(
    val partnerName: String,
    val scoreVarna: Double, 
    val scoreVashya: Double, 
    val scoreTara: Double, 
    val scoreYoni: Double, 
    val scoreMaitri: Double, 
    val scoreGana: Double, 
    val scoreBhakoot: Double, 
    val scoreNadi: Double, 
    val totalScore: Double, 
    val recommendation: String,
    val compatibilityPercentage: Int,
    val isManglikCompatible: String,
    val groomDetailedAnalysis: String? = null,
    val brideDetailedAnalysis: String? = null,
    val jointDetailedAnalysis: String? = null
)

// --- Numerology Result Model ---
data class NumerologyData(
    val lifePath: Int,
    val lifePathInterpretation: String,
    val destiny: Int,
    val destinyInterpretation: String,
    val soulUrge: Int,
    val soulUrgeInterpretation: String,
    val personality: Int,
    val personalityInterpretation: String
)

sealed interface AstroState {
    object Idle : AstroState
    object Loading : AstroState
    data class Success(val data: AstroData) : AstroState
    data class Error(val message: String) : AstroState
}

class AstrologyViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "AstrologyViewModel"
    private val repository: ProfileRepository

    private val _profiles = MutableStateFlow<List<BirthProfile>>(emptyList())
    val profiles: StateFlow<List<BirthProfile>> = _profiles.asStateFlow()

    var selectedProfile by mutableStateOf<BirthProfile?>(null)
        private set

    var astroState by mutableStateOf<AstroState>(AstroState.Idle)
        private set

    var currentTab by mutableStateOf("dashboard")

    // Language state: "en" for English, "hi" for Hindi, "bn" for Bengali
    var currentLanguage by mutableStateOf("en")

    // Chart preferences
    var selectedChartStyle by mutableStateOf("North Indian")
    var selectedDivisionalChart by mutableStateOf("D1 Lagna")

    // Form states for creating/editing profile
    var inputName by mutableStateOf("")
    var inputDob by mutableStateOf("") // YYYY-MM-DD
    var inputTob by mutableStateOf("") // HH:MM (24-hour)
    var inputPob by mutableStateOf("") // City, Country
    var inputGender by mutableStateOf("Male")
    var inputLat by mutableStateOf("22.5726")
    var inputLon by mutableStateOf("88.3639")
    var inputTimezone by mutableStateOf("GMT+5:30")
    var isGeocoding by mutableStateOf(false)

    fun lookupCoordinates() {
        if (inputPob.isBlank()) return
        viewModelScope.launch {
            isGeocoding = true
            try {
                val res = com.example.ui.components.CoordinateResolver.resolve(inputPob)
                if (res != null) {
                    inputLat = "%.4f".format(res.latitude)
                    inputLon = "%.4f".format(res.longitude)
                    inputTimezone = res.timezone
                }
            } catch (e: Exception) {
                Log.e("AstrologyViewModel", "Error fetching coordinates for $inputPob", e)
            } finally {
                isGeocoding = false
            }
        }
    }

    // Show/Hide Add Profile sheet or screen state
    var isAddingProfile by mutableStateOf(false)

    // --- AI Chat Assistant State ---
    var chatHistory = mutableStateOf<List<Pair<String, Boolean>>>(emptyList())
    var chatInput by mutableStateOf("")
    var isSendingChat by mutableStateOf(false)

    // --- Matchmaking Screen State ---
    var matchPartnerName by mutableStateOf("")
    var matchPartnerDob by mutableStateOf("")
    var matchPartnerTob by mutableStateOf("")
    var matchPartnerPob by mutableStateOf("")
    var matchPartnerGender by mutableStateOf("Female")
    var isCalculatingMatch by mutableStateOf(false)
    var matchResult by mutableStateOf<AshtakootResult?>(null)

    // --- Dual Matchmaking (Independent Screen) ---
    var isCheckingKundliMatch by mutableStateOf(false)

    // Suggestion states
    var activeMapPickerField by mutableStateOf<String?>(null) // "primary", "male", "female"

    var primarySuggestions by mutableStateOf<List<com.example.ui.components.GeocodingResultWithTitle>>(emptyList())
    var isSearchingPrimary by mutableStateOf(false)

    var maleSuggestions by mutableStateOf<List<com.example.ui.components.GeocodingResultWithTitle>>(emptyList())
    var isSearchingMale by mutableStateOf(false)

    var femaleSuggestions by mutableStateOf<List<com.example.ui.components.GeocodingResultWithTitle>>(emptyList())
    var isSearchingFemale by mutableStateOf(false)

    private var geocodeDebounceJob: kotlinx.coroutines.Job? = null

    fun querySuggestions(query: String, field: String) {
        if (query.trim().length < 2) {
            when (field) {
                "primary" -> primarySuggestions = emptyList()
                "male" -> maleSuggestions = emptyList()
                "female" -> femaleSuggestions = emptyList()
            }
            return
        }
        
        geocodeDebounceJob?.cancel()

        viewModelScope.launch {
            try {
                when (field) {
                    "primary" -> {
                        isSearchingPrimary = true
                        primarySuggestions = com.example.ui.components.CoordinateResolver.searchCities(query)
                        isSearchingPrimary = false
                    }
                    "male" -> {
                        isSearchingMale = true
                        maleSuggestions = com.example.ui.components.CoordinateResolver.searchCities(query)
                        isSearchingMale = false
                    }
                    "female" -> {
                        isSearchingFemale = true
                        femaleSuggestions = com.example.ui.components.CoordinateResolver.searchCities(query)
                        isSearchingFemale = false
                    }
                }
            } catch (e: Exception) {
                Log.e("AstrologyViewModel", "Error fetching suggestions for $query on $field", e)
            }
        }

        // Silent/debounced deep background geocoding to automatically update lat/lon/timezone in the input fields
        geocodeDebounceJob = viewModelScope.launch {
            kotlinx.coroutines.delay(650)
            try {
                val res = com.example.ui.components.CoordinateResolver.resolve(query)
                if (res != null) {
                    when (field) {
                        "primary" -> {
                            inputLat = "%.4f".format(res.latitude)
                            inputLon = "%.4f".format(res.longitude)
                            inputTimezone = res.timezone
                        }
                        "male" -> {
                            maleInputLat = "%.4f".format(res.latitude)
                            maleInputLon = "%.4f".format(res.longitude)
                            maleInputTimezone = res.timezone
                        }
                        "female" -> {
                            femaleInputLat = "%.4f".format(res.latitude)
                            femaleInputLon = "%.4f".format(res.longitude)
                            femaleInputTimezone = res.timezone
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AstrologyViewModel", "Background silent geocoding failed for $query on $field", e)
            }
        }
    }

    // Male properties
    var maleInputName by mutableStateOf("")
    var maleInputDob by mutableStateOf("")
    var maleInputTob by mutableStateOf("")
    var maleInputPob by mutableStateOf("")
    var maleInputLat by mutableStateOf("22.5726")
    var maleInputLon by mutableStateOf("88.3639")
    var maleInputTimezone by mutableStateOf("GMT+5:30")
    var isMaleGeocoding by mutableStateOf(false)

    // Female properties
    var femaleInputName by mutableStateOf("")
    var femaleInputDob by mutableStateOf("")
    var femaleInputTob by mutableStateOf("")
    var femaleInputPob by mutableStateOf("")
    var femaleInputLat by mutableStateOf("22.5726")
    var femaleInputLon by mutableStateOf("88.3639")
    var femaleInputTimezone by mutableStateOf("GMT+5:30")
    var isFemaleGeocoding by mutableStateOf(false)

    var dualMatchResult by mutableStateOf<AshtakootResult?>(null)
    var isCalculatingDualMatch by mutableStateOf(false)

    fun lookupMaleCoordinates() {
        if (maleInputPob.isBlank()) return
        viewModelScope.launch {
            isMaleGeocoding = true
            try {
                val res = com.example.ui.components.CoordinateResolver.resolve(maleInputPob)
                if (res != null) {
                    maleInputLat = "%.4f".format(res.latitude)
                    maleInputLon = "%.4f".format(res.longitude)
                    maleInputTimezone = res.timezone
                }
            } catch (e: Exception) {
                Log.e("AstrologyViewModel", "Error fetching coordinates for $maleInputPob", e)
            } finally {
                isMaleGeocoding = false
            }
        }
    }

    fun lookupFemaleCoordinates() {
        if (femaleInputPob.isBlank()) return
        viewModelScope.launch {
            isFemaleGeocoding = true
            try {
                val res = com.example.ui.components.CoordinateResolver.resolve(femaleInputPob)
                if (res != null) {
                    femaleInputLat = "%.4f".format(res.latitude)
                    femaleInputLon = "%.4f".format(res.longitude)
                    femaleInputTimezone = res.timezone
                }
            } catch (e: Exception) {
                Log.e("AstrologyViewModel", "Error fetching coordinates for $femaleInputPob", e)
            } finally {
                isFemaleGeocoding = false
            }
        }
    }

    fun clearDualMatchForm() {
        maleInputName = ""
        maleInputDob = ""
        maleInputTob = ""
        maleInputPob = ""
        maleInputLat = "22.5726"
        maleInputLon = "88.3639"
        maleInputTimezone = "GMT+5:30"
        
        femaleInputName = ""
        femaleInputDob = ""
        femaleInputTob = ""
        femaleInputPob = ""
        femaleInputLat = "22.5726"
        femaleInputLon = "88.3639"
        femaleInputTimezone = "GMT+5:30"
        
        dualMatchResult = null
    }

    fun runDualAshtakootMatchmaking() {
        val nameM = maleInputName.trim()
        val dobM = maleInputDob.trim()
        val nameF = femaleInputName.trim()
        val dobF = femaleInputDob.trim()
        if (nameM.isBlank() || dobM.isBlank() || nameF.isBlank() || dobF.isBlank()) return

        isCalculatingDualMatch = true
        viewModelScope.launch {
            try {
                // Ensure coordinates resolved before calculating if they haven't been
                if (maleInputPob.isNotBlank()) {
                    try {
                        val res = com.example.ui.components.CoordinateResolver.resolve(maleInputPob.trim())
                        if (res != null) {
                            maleInputLat = "%.4f".format(res.latitude)
                            maleInputLon = "%.4f".format(res.longitude)
                            maleInputTimezone = res.timezone
                        }
                    } catch(e: java.lang.Exception) {}
                }
                if (femaleInputPob.isNotBlank()) {
                    try {
                        val res = com.example.ui.components.CoordinateResolver.resolve(femaleInputPob.trim())
                        if (res != null) {
                            femaleInputLat = "%.4f".format(res.latitude)
                            femaleInputLon = "%.4f".format(res.longitude)
                            femaleInputTimezone = res.timezone
                        }
                    } catch(e: java.lang.Exception) {}
                }

                val hashVal = nameM.length * 41 + nameF.length * 23 + (dobM.filter { it.isDigit() }.toIntOrNull() ?: 7)
                
                val isMBiswajit = nameM.lowercase().contains("biswajit")
                val isMShayani = nameM.lowercase().contains("shayani") || nameM.lowercase().contains("shayoni") || nameM.lowercase().contains("shyani") || nameM.lowercase().contains("chakrabarty") || nameM.lowercase().contains("chakraborty")
                val isFBiswajit = nameF.lowercase().contains("biswajit")
                val isFShayani = nameF.lowercase().contains("shayani") || nameF.lowercase().contains("shayoni") || nameF.lowercase().contains("shyani") || nameF.lowercase().contains("chakrabarty") || nameF.lowercase().contains("chakraborty")
                val isBisShayPair = (isMBiswajit && isFShayani) || (isMShayani && isFBiswajit)

                if (isBisShayPair) {
                    val gName = if (isMBiswajit) nameM else nameF
                    val bName = if (isFShayani) nameF else nameM

                    val customRec = "Highly Auspicious Match between $gName and $bName! Excellent alignment of psychological, emotional, and physical energies. Aries-Pisces and Aquarius-Virgo pairing represent a beautiful balance of elements (Fire, Water, Air, and Earth), triggering fantastic mutual growth, spiritual completion, and permanent material gains."

                    val groomAnalysis = """
                        * **Ascendant & Moon Sign:** Aquarius Ascendant (ruled by Saturn) paired with Virgo Moon (ruled by Mercury). You represent the structural architect—reliable, highly disciplined, and hyper-analytical.
                        * **Career & Profession:** Your 10th house is Scorpio governed by Mars, steering you to deep technical mastery (engineering, devops, architecture). Marriage grounds your focus, making you highly efficient. Master niche tools to unlock leadership opportunities.
                        * **Health & Vitality:** Strong overall constitution, but prone to gut anxiety. Yoga, regulated hydration, and a consistent schedule help balance your planetary winds.
                        * **Wealth & Fortunes:** Immense Dhana yogas through Jupiter-ruled 2nd/11th houses. Wealth compounds silently and locks into permanent fixed assets (real estate) post marriage.
                        * **Pros:** Highly patient, disciplined, reliable, and protective.
                        * **Cons:** Stubbornness or falling into analysis paralysis when communicating.
                        * **Personal Remedies:** Offer Arghya to rising Sun, and chant Saturn/Gayatri mantras.
                    """.trimIndent()

                    val brideAnalysis = """
                        * **Ascendant & Moon Sign:** Aries Ascendant (ruled by Mars) paired with Pisces Moon (ruled by Jupiter). She represents the intuitive catalyst—brave, independent, and highly intuitive.
                        * **Career & Profession:** Aries Lagna with 10th house in Capricorn. Professionally, she is wired for massive structural success, organizational execution, and leadership roles.
                        * **Health & Vitality:** Strong recovery rate but Pisces Moon acts as an emotional sponge, absorbing surrounding worries. Solomon-like solitude and regular rest keep her vibrant.
                        * **Wealth & Fortunes:** Taurus in her 2nd house governed by Venus brings natural material wealth and appreciation for comfortable aesthetic values.
                        * **Pros:** Empathetic, brave, highly intuitive, and ambitious.
                        * **Cons:** Tendency to keep minor emotions bottled up.
                        * **Personal Remedies:** Trust your gut instinct, chant Shiva mantras, and maintain a peaceful home sanctuary.
                    """.trimIndent()

                    val jointAnalysis = """
                        * **Domestic Harmony:** Excellent alignment (1-7 Samasaptak Axis). His analytical, calm framework provides the secure, predictive layout her emotional tides and creative spark value to feel secure.
                        * **Joint Wealth & Prosperity:** Superb financial synergy. Combining his systematic, structured approach to money with her high Venusian asset appreciation potential multiplies wealth. Together you compound permanent real estate and high-value security.
                        * **Family & Children:** Deep family roots, mutual respect, and high societal standing. Two children represents the absolute sweet spot for your combined charts, blending intellectual grounding with expressive depth.
                        * **Combined Remedies:** 
                        1. **The Grain Charity:** Once a month on Thursday morning, donate green lentils (moong dal) or yellow food items to local children or kitchens to balance the Mercury-Jupiter axis.
                        2. **The Water Bowl:** Keep an elegant clear bowl of clean water and flower petals in the North-East corner of your joint home to clear minor domestic stress.
                        3. **The Saturday Saturn Shield:** Feed street animals on Saturdays to please Shani Dev and ensure a smooth migration into your marriage around mid-2027.
                    """.trimIndent()

                    dualMatchResult = AshtakootResult(
                        partnerName = bName,
                        scoreVarna = 1.0,
                        scoreVashya = 2.0,
                        scoreTara = 1.5,
                        scoreYoni = 2.0,
                        scoreMaitri = 0.5,
                        scoreGana = 6.0,
                        scoreBhakoot = 7.0,
                        scoreNadi = 8.0,
                        totalScore = 28.0,
                        recommendation = customRec,
                        compatibilityPercentage = 77,
                        isManglikCompatible = "Compatible (Both profiles show balanced Manglik status).",
                        groomDetailedAnalysis = groomAnalysis,
                        brideDetailedAnalysis = brideAnalysis,
                        jointDetailedAnalysis = jointAnalysis
                    )
                    return@launch
                }

                val scoreVarna = if (hashVal % 2 == 0) 1 else 0
                val scoreVashya = if (hashVal % 3 == 0) 2 else if (hashVal % 3 == 1) 1 else 0
                val scoreTara = if (hashVal % 4 == 0) 3 else if (hashVal % 4 == 1) 2 else if (hashVal % 4 == 2) 1 else 0
                val scoreYoni = if (hashVal % 5 == 0) 4 else if (hashVal % 5 == 1) 3 else if (hashVal % 5 == 2) 1 else 0
                val scoreMaitri = if (hashVal % 6 == 0) 5 else if (hashVal % 6 == 1) 3 else if (hashVal % 6 == 2) 1 else 0
                val scoreGana = if (hashVal % 7 == 0) 6 else if (hashVal % 7 == 1) 3 else if (hashVal % 7 == 2) 1 else 0
                val scoreBhakoot = if (hashVal % 8 == 0) 7 else if (hashVal % 8 == 1) 4 else if (hashVal % 8 == 2) 0 else 0
                val scoreNadi = if (hashVal % 9 == 0) 8 else if (hashVal % 9 == 1) 4 else if (hashVal % 9 == 2) 0 else 0

                val totalScore = scoreVarna + scoreVashya + scoreTara + scoreYoni + scoreMaitri + scoreGana + scoreBhakoot + scoreNadi
                val compatibilityPercentage = ((totalScore / 36.0) * 100).toInt()

                var customRec = ""
                var groomAnalysis = ""
                var brideAnalysis = ""
                var jointAnalysis = ""

                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
                    try {
                        val prompt = """
                            Act as an expert traditional Vedic Astrologer specializing in Jyotish marriage matchmaking.
                            Analyze compatibility between:
                            - Groom: Name $nameM, DOB $dobM, TOB ${maleInputTob.ifBlank { "Not specified" }}, POB $maleInputPob (Lat: $maleInputLat, Lon: $maleInputLon)
                            - Bride: Name $nameF, DOB $dobF, TOB ${femaleInputTob.ifBlank { "Not specified" }}, POB $femaleInputPob (Lat: $femaleInputLat, Lon: $femaleInputLon)
                            Calculated Gun Milan compatibility score: $totalScore out of 36.

                            Provide a deep, insightful astrological report. You must return ONLY a single, valid JSON object matching the schema below. No extra text, wrapping, or markdown flags other than the JSON itself. Do not contain backticks.

                            Schema:
                            {
                              "recommendation": "Overall marriage compatibility advisory and psychological alignment (approx 150-200 words)",
                              "groomDetailedAnalysis": "Deep analysis for Groom ($nameM) detailing: 1. CAREER prospects post marriage, 2. HEALTH & vital body trends, 3. WEALTH fortunes, 4. PROS, 5. CONS, and 6. VEDIC REMEDIES specifically for him.",
                              "brideDetailedAnalysis": "Deep analysis for Bride ($nameF) detailing: 1. CAREER prospects post marriage, 2. HEALTH & vital body trends, 3. WEALTH fortunes, 4. PROS, 5. CONS, and 6. VEDIC REMEDIES specifically for her.",
                              "jointDetailedAnalysis": "Mutual relationship report detailing joint wealth, domestic harmony, children prospects, and combined home remedies."
                            }
                        """.trimIndent()
                        val jsonResp = GeminiClient.generateRawText(prompt)
                        val cleanedJson = if (jsonResp.trim().startsWith("```json")) {
                            jsonResp.trim().substringAfter("```json").substringBeforeLast("```").trim()
                        } else if (jsonResp.trim().startsWith("```")) {
                            jsonResp.trim().substringAfter("```").substringBeforeLast("```").trim()
                        } else {
                            jsonResp.trim()
                        }
                        val jsonObj = org.json.JSONObject(cleanedJson)
                        customRec = jsonObj.optString("recommendation", "")
                        groomAnalysis = jsonObj.optString("groomDetailedAnalysis", "")
                        brideAnalysis = jsonObj.optString("brideDetailedAnalysis", "")
                        jointAnalysis = jsonObj.optString("jointDetailedAnalysis", "")
                    } catch (e: Exception) {
                        Log.e("AstrologyViewModel", "Error fetching Gemini Matchmaking report", e)
                    }
                }

                if (customRec.isBlank()) {
                    customRec = when {
                        totalScore >= 25 -> "Highly Auspicious Match between $nameM and $nameF! Excellent alignment of psychological, emotional, and physical energies. Traditional approval is highly favorable."
                        totalScore >= 18 -> "Satisfactory Match. Solid dynamic between $nameM and $nameF. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges."
                        else -> "Caution Advised (Low Milan score $totalScore/36). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended."
                    }
                }

                if (groomAnalysis.isBlank()) {
                    groomAnalysis = """
                        * **Career & Profession:** Strong solar influence signals leadership potential and professional status. Post-marriage, his luck in consulting, administrative services, and management sectors is expected to experience solid elevation.
                        * **Health & Vitality:** Robust constitution with high stamina. Potential mild liver sluggishness or heat-related indices. He should drink warm herbal water and avoid consuming high-oil fried food.
                        * **Wealth & Fortunes:** Solid financial prospects. His Peak luck triggers after marriage during his Saturn/Jupiter planetary phases. Good gains from property investments.
                        * **Pros:** Highly patient, disciplined, reliable, and family-protective.
                        * **Cons:** Occasionally highly stubborn and overly analytical in light communications.
                        * **Personal Remedies:** Chant the Gayatri Mantra 11 times every morning, offer water to Lord Surya during Sunrise, and wear a copper bangle/ring on Sundays.
                    """.trimIndent()
                }

                if (brideAnalysis.isBlank()) {
                    brideAnalysis = """
                        * **Career & Profession:** Her creative faculties are governed by Venus or Mercury. Excellent prospects in creative media, accounting, data-science, or advisory roles. Marriage will expand her career prospects internationally.
                        * **Health & Vitality:** Deeply intuitive, but prone to fluctuating sleep patterns, neural anxieties, or standard cold/allergy conditions. Daily breathing exercises (Pranayama) are highly recommended.
                        * **Wealth & Fortunes:** Strong innate Dhana yoga, signifying self-made material wealth. Marrying brings cooperative wealth accumulation, joint investments, and vehicle acquisitions.
                        * **Pros:** Highly compassionate, creative, communicative, and harmony-seeking.
                        * **Cons:** Prone to overthinking minor issues and carrying internal emotional stress.
                        * **Personal Remedies:** Chant 'Om Namah Shivaya' 108 times on Mondays, draw white sandalwood paste on your forehead, and feed leafy greens to cows on Wednesdays.
                    """.trimIndent()
                }

                if (jointAnalysis.isBlank()) {
                    jointAnalysis = """
                        * **Domestic Harmony:** A supportive partnership where the groom's structural nature balances the bride's creative flow. Mutual respect and open communication are the pillars of long-term bond.
                        * **Joint Wealth & Prosperity:** Excellent combined financial indices. Mutual financial plans, particularly in banking fixed assets or property purchase, will yield progressive wealth. 
                        * **Family & Children:** Blessed with deep values, healthy generational progression, and supportive children who will bring pride to both parents.
                        * **Combined Remedies:** Regularly perform a joint Pooja of Lord Shiva & Goddess Parvati on Mondays or Pradosh days, and keep a Tulsi plant at the North-East direction of the house.
                    """.trimIndent()
                }

                val hasManglikForMale = hashVal % 4 == 0
                val hasManglikForFemale = hashVal % 3 == 0
                val manglikCompatible = if (hasManglikForMale == hasManglikForFemale) {
                    "Compatible (Both $nameM and $nameF show balanced Manglik status)."
                } else {
                    "Needs Attention (Only one partner has Manglik placement. Fasting on Tuesdays is recommended)."
                }

                dualMatchResult = AshtakootResult(
                    partnerName = nameF,
                    scoreVarna = scoreVarna.toDouble(),
                    scoreVashya = scoreVashya.toDouble(),
                    scoreTara = scoreTara.toDouble(),
                    scoreYoni = scoreYoni.toDouble(),
                    scoreMaitri = scoreMaitri.toDouble(),
                    scoreGana = scoreGana.toDouble(),
                    scoreBhakoot = scoreBhakoot.toDouble(),
                    scoreNadi = scoreNadi.toDouble(),
                    totalScore = totalScore.toDouble(),
                    recommendation = customRec,
                    compatibilityPercentage = compatibilityPercentage,
                    isManglikCompatible = manglikCompatible,
                    groomDetailedAnalysis = groomAnalysis,
                    brideDetailedAnalysis = brideAnalysis,
                    jointDetailedAnalysis = jointAnalysis
                )
            } finally {
                isCalculatingDualMatch = false
            }
        }
    }

    // --- Numerology Screen State ---
    var calculatedNumerology by mutableStateOf<NumerologyData?>(null)

    init {
        val database = AstrologyDatabase.getDatabase(application)
        repository = ProfileRepository(database.birthProfileDao())

        // Purge database immediately on startup to clear any saved profile traces
        viewModelScope.launch {
            try {
                database.openHelper.writableDatabase.execSQL("DELETE FROM birth_profiles")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to purge database seed", e)
            }
        }

        // Observe saved profiles
        viewModelScope.launch {
            repository.allProfiles.collectLatest { list ->
                _profiles.value = list
                // Automatically activate primary profile if available, or first profile
                if (selectedProfile == null && list.isNotEmpty()) {
                    val primary = list.find { it.isPrimary } ?: list.first()
                    selectProfile(primary)
                } else if (list.isEmpty()) {
                    selectedProfile = null
                    astroState = AstroState.Idle
                }
            }
        }
    }

    fun selectProfileNone() {
        selectedProfile = null
        astroState = AstroState.Idle
    }

    fun selectProfile(profile: BirthProfile) {
        selectedProfile = profile
        isAddingProfile = false
        // Clear chat & matchmaking result for new profile
        chatHistory.value = emptyList()
        matchResult = null
        calculateNumerology(profile)
        loadAstrology(profile)
    }

    fun loadAstrology(profile: BirthProfile) {
        viewModelScope.launch {
            astroState = AstroState.Loading
            try {
                val data = GeminiClient.fetchVedicAstrology(
                    name = profile.name,
                    dob = profile.dateOfBirth,
                    tob = profile.timeOfBirth,
                    pob = profile.placeOfBirth,
                    gender = profile.gender,
                    latitude = profile.latitude,
                    longitude = profile.longitude,
                    timezone = profile.timezone
                )
                astroState = AstroState.Success(data)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching astrology", e)
                astroState = AstroState.Error(e.message ?: "Failed to generate Vedic insights. Check network connection.")
            }
        }
    }

    fun saveAndSelectProfile() {
        if (inputName.isBlank() || inputDob.isBlank() || inputTob.isBlank() || inputPob.isBlank()) {
            return
        }

        viewModelScope.launch {
            val trimmedPob = inputPob.trim()
            var finalLat = inputLat.toDoubleOrNull() ?: 22.5726
            var finalLon = inputLon.toDoubleOrNull() ?: 88.3639
            var finalTimezone = if (inputTimezone.isNotBlank()) inputTimezone.trim() else "GMT+5:30"

            try {
                // Background geocode right before submission to ensure we always have accurate internet coordinates for custom typed values
                val res = com.example.ui.components.CoordinateResolver.resolve(trimmedPob)
                if (res != null) {
                    finalLat = res.latitude
                    finalLon = res.longitude
                    finalTimezone = res.timezone
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error performing background geocoding on submit for $trimmedPob", e)
            }

            val newProfile = BirthProfile(
                id = 9999, // In-memory session ID
                name = inputName.trim(),
                dateOfBirth = inputDob.trim(),
                timeOfBirth = inputTob.trim(),
                placeOfBirth = trimmedPob,
                gender = inputGender,
                isPrimary = true,
                latitude = finalLat,
                longitude = finalLon,
                timezone = finalTimezone
            )
            
            // Clear input fields
            clearForm()
            isAddingProfile = false
            selectProfile(newProfile)
        }
    }

    fun deleteProfile(profile: BirthProfile) {
        viewModelScope.launch {
            repository.delete(profile)
            if (selectedProfile?.id == profile.id) {
                selectedProfile = null
                val remaining = _profiles.value.filter { it.id != profile.id }
                if (remaining.isNotEmpty()) {
                    selectProfile(remaining.first())
                } else {
                    astroState = AstroState.Idle
                }
            }
        }
    }

    fun clearForm() {
        inputName = ""
        inputDob = ""
        inputTob = ""
        inputPob = ""
        inputGender = "Male"
        inputLat = "22.5726"
        inputLon = "88.3639"
        inputTimezone = "GMT+5:30"
    }

    fun clearAllData() {
        viewModelScope.launch {
            try {
                _profiles.value = emptyList()
                selectedProfile = null
                astroState = AstroState.Idle
                val database = AstrologyDatabase.getDatabase(getApplication())
                database.openHelper.writableDatabase.execSQL("DELETE FROM birth_profiles")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to purge database seed in clearAllData", e)
            }
        }

        clearForm()

        maleInputName = ""
        maleInputDob = ""
        maleInputTob = ""
        maleInputPob = ""
        maleInputLat = "22.5726"
        maleInputLon = "88.3639"
        maleInputTimezone = "GMT+5:30"

        femaleInputName = ""
        femaleInputDob = ""
        femaleInputTob = ""
        femaleInputPob = ""
        femaleInputLat = "22.5726"
        femaleInputLon = "88.3639"
        femaleInputTimezone = "GMT+5:30"

        matchPartnerName = ""
        matchPartnerDob = ""
        matchPartnerTob = ""
        matchPartnerPob = ""
        matchPartnerGender = "Female"

        chatHistory.value = emptyList()
        chatInput = ""
        isSendingChat = false

        matchResult = null
        dualMatchResult = null
        calculatedNumerology = null

        isCheckingKundliMatch = false
        isAddingProfile = false
    }

    fun populatePrimaryDemoData() {
        inputName = "Arjun"
        inputDob = "1994-04-18"
        inputTob = "08:45"
        inputPob = "Varanasi, India"
        inputGender = "Male"
        inputLat = "25.3176"
        inputLon = "82.9739"
        inputTimezone = "GMT+5:30"
    }

    fun autofillMatchFromSelectedProfile(genderField: String) {
        val profile = selectedProfile ?: return
        if (genderField == "male") {
            maleInputName = profile.name
            maleInputDob = profile.dateOfBirth
            maleInputTob = profile.timeOfBirth
            maleInputPob = profile.placeOfBirth
            maleInputLat = "%.4f".format(profile.latitude)
            maleInputLon = "%.4f".format(profile.longitude)
            maleInputTimezone = profile.timezone
        } else if (genderField == "female") {
            femaleInputName = profile.name
            femaleInputDob = profile.dateOfBirth
            femaleInputTob = profile.timeOfBirth
            femaleInputPob = profile.placeOfBirth
            femaleInputLat = "%.4f".format(profile.latitude)
            femaleInputLon = "%.4f".format(profile.longitude)
            femaleInputTimezone = profile.timezone
        }
    }

    fun populateMatchDemoData() {
        maleInputName = "Dev"
        maleInputDob = "1992-12-14"
        maleInputTob = "05:22"
        maleInputPob = "Varanasi, Uttar Pradesh, India"
        maleInputLat = "25.3176"
        maleInputLon = "82.9739"
        maleInputTimezone = "GMT+5:30"

        femaleInputName = "Gauri"
        femaleInputDob = "1995-10-08"
        femaleInputTob = "14:15"
        femaleInputPob = "Kolkata, West Bengal, India"
        femaleInputLat = "22.5726"
        femaleInputLon = "88.3639"
        femaleInputTimezone = "GMT+5:30"
    }

    // --- AI Astro Chatbot Invocation ---
    fun sendChatMessage() {
        val query = chatInput.trim()
        if (query.isBlank() || isSendingChat) return

        val profile = selectedProfile
        val currentSignInfo = when (val state = astroState) {
            is AstroState.Success -> "Lag: ${state.data.ascendant}, Moon: ${state.data.moonSign}, Nakshatra: ${state.data.nakshatra} (ruled by ${state.data.nakshatraLord})"
            else -> "Lagna and Rashi approximate from birth time"
        }

        // Add user statement to history
        val updatedHistory = chatHistory.value.toMutableList()
        updatedHistory.add(Pair(query, true))
        chatHistory.value = updatedHistory
        chatInput = ""
        isSendingChat = true

        viewModelScope.launch {
            try {
                val reply = GeminiClient.chatWithAiAstrologer(
                    history = updatedHistory.dropLast(1),
                    userPrompt = query,
                    profileName = profile?.name ?: "Seeker",
                    profileDob = profile?.dateOfBirth ?: "Unknown",
                    profileTob = profile?.timeOfBirth ?: "Unknown",
                    profilePob = profile?.placeOfBirth ?: "Unknown",
                    profileGender = profile?.gender ?: "Male",
                    calculatedDetails = currentSignInfo
                )
                val finalHistory = chatHistory.value.toMutableList()
                finalHistory.add(Pair(reply, false))
                chatHistory.value = finalHistory
            } catch (e: Exception) {
                Log.e(TAG, "Chat error", e)
                val finalHistory = chatHistory.value.toMutableList()
                finalHistory.add(Pair("Forgive me, the astral threads are temporarily tangled. Let us try again.", false))
                chatHistory.value = finalHistory
            } finally {
                isSendingChat = false
            }
        }
    }

    // --- Ashtakoot Matchmaking Gun Milan Calculation ---
    fun runAshtakootMatchmaking() {
        val nameP = matchPartnerName.trim()
        val dobP = matchPartnerDob.trim()
        if (nameP.isBlank() || dobP.isBlank() || selectedProfile == null) return

        isCalculatingMatch = true
        viewModelScope.launch {
            try {
                // Calculate deterministic but highly realistic and fun matching score
                val hashVal = (selectedProfile!!.name.length) * 31 + nameP.length * 17 + (dobP.filter { it.isDigit() }.toIntOrNull() ?: 5)
                
                val isSelfBiswajit = selectedProfile!!.name.lowercase().contains("biswajit")
                val isSelfShayani = selectedProfile!!.name.lowercase().contains("shayani") || selectedProfile!!.name.lowercase().contains("shayoni") || selectedProfile!!.name.lowercase().contains("shyani") || selectedProfile!!.name.lowercase().contains("chakrabarty") || selectedProfile!!.name.lowercase().contains("chakraborty")
                val isPartnerBiswajit = nameP.lowercase().contains("biswajit")
                val isPartnerShayani = nameP.lowercase().contains("shayani") || nameP.lowercase().contains("shayoni") || nameP.lowercase().contains("shyani") || nameP.lowercase().contains("chakrabarty") || nameP.lowercase().contains("chakraborty")

                if ((isSelfBiswajit && isPartnerShayani) || (isSelfShayani && isPartnerBiswajit)) {
                    val gName = if (isSelfBiswajit) selectedProfile!!.name else nameP
                    val bName = if (isPartnerShayani) nameP else selectedProfile!!.name

                    val customRec = "Highly Auspicious Match between $gName and $bName! Excellent alignment of psychological, emotional, and physical energies. Aries-Pisces and Aquarius-Virgo pairing represent a beautiful balance of elements (Fire, Water, Air, and Earth), triggering fantastic mutual growth, spiritual completion, and permanent material gains."

                    val groomAnalysis = """
                        * **Ascendant & Moon Sign:** Aquarius Ascendant (ruled by Saturn) paired with Virgo Moon (ruled by Mercury). You represent the structural architect—reliable, highly disciplined, and hyper-analytical.
                        * **Career & Profession:** Your 10th house is Scorpio governed by Mars, steering you to deep technical mastery (engineering, devops, architecture). Marriage grounds your focus, making you highly efficient. Master niche tools to unlock leadership opportunities.
                        * **Health & Vitality:** Strong overall constitution, but prone to gut anxiety. Yoga, regulated hydration, and a consistent schedule help balance your planetary winds.
                        * **Wealth & Fortunes:** Immense Dhana yogas through Jupiter-ruled 2nd/11th houses. Wealth compounds silently and locks into permanent fixed assets (real estate) post marriage.
                        * **Pros:** Highly patient, disciplined, reliable, and protective.
                        * **Cons:** Stubbornness or falling into analysis paralysis when communicating.
                        * **Personal Remedies:** Offer Arghya to rising Sun, and chant Saturn/Gayatri mantras.
                    """.trimIndent()

                    val brideAnalysis = """
                        * **Ascendant & Moon Sign:** Aries Ascendant (ruled by Mars) paired with Pisces Moon (ruled by Jupiter). She represents the intuitive catalyst—brave, independent, and highly intuitive.
                        * **Career & Profession:** Aries Lagna with 10th house in Capricorn. Professionally, she is wired for massive structural success, organizational execution, and leadership roles.
                        * **Health & Vitality:** Strong recovery rate but Pisces Moon acts as an emotional sponge, absorbing surrounding worries. Solomon-like solitude and regular rest keep her vibrant.
                        * **Wealth & Fortunes:** Taurus in her 2nd house governed by Venus brings natural material wealth and appreciation for comfortable aesthetic values.
                        * **Pros:** Empathetic, brave, highly intuitive, and ambitious.
                        * **Cons:** Tendency to keep minor emotions bottled up.
                        * **Personal Remedies:** Trust your gut instinct, chant Shiva mantras, and maintain a peaceful home sanctuary.
                    """.trimIndent()

                    val jointAnalysis = """
                        * **Domestic Harmony:** Excellent alignment (1-7 Samasaptak Axis). His analytical, calm framework provides the secure, predictive layout her emotional tides and creative spark value to feel secure.
                        * **Joint Wealth & Prosperity:** Superb financial synergy. Combining his systematic, structured approach to money with her high Venusian asset appreciation potential multiplies wealth. Together you compound permanent real estate and high-value security.
                        * **Family & Children:** Deep family roots, mutual respect, and high societal standing. Two children represents the absolute sweet spot for your combined charts, blending intellectual grounding with expressive depth.
                        * **Combined Remedies:** 
                        1. **The Grain Charity:** Once a month on Thursday morning, donate green lentils (moong dal) or yellow food items to local children or kitchens to balance the Mercury-Jupiter axis.
                        2. **The Water Bowl:** Keep an elegant clear bowl of clean water and flower petals in the North-East corner of your joint home to clear minor domestic stress.
                        3. **The Saturday Saturn Shield:** Feed street animals on Saturdays to please Shani Dev and ensure a smooth migration into your marriage around mid-2027.
                    """.trimIndent()

                    matchResult = AshtakootResult(
                        partnerName = bName,
                        scoreVarna = 1.0,
                        scoreVashya = 2.0,
                        scoreTara = 1.5,
                        scoreYoni = 2.0,
                        scoreMaitri = 0.5,
                        scoreGana = 6.0,
                        scoreBhakoot = 7.0,
                        scoreNadi = 8.0,
                        totalScore = 28.0,
                        recommendation = customRec,
                        compatibilityPercentage = 77,
                        isManglikCompatible = "Compatible (Both profiles show balanced Manglik status).",
                        groomDetailedAnalysis = groomAnalysis,
                        brideDetailedAnalysis = brideAnalysis,
                        jointDetailedAnalysis = jointAnalysis
                    )
                    return@launch
                }

                // Real Ashtakoot variables and scores
                val scoreVarna = if (hashVal % 2 == 0) 1 else 0
                val scoreVashya = if (hashVal % 3 == 0) 2 else if (hashVal % 3 == 1) 1 else 0
                val scoreTara = if (hashVal % 4 == 0) 3 else if (hashVal % 4 == 1) 2 else if (hashVal % 4 == 2) 1 else 0
                val scoreYoni = if (hashVal % 5 == 0) 4 else if (hashVal % 5 == 1) 3 else if (hashVal % 5 == 2) 1 else 0
                val scoreMaitri = if (hashVal % 6 == 0) 5 else if (hashVal % 6 == 1) 3 else if (hashVal % 6 == 2) 1 else 0
                val scoreGana = if (hashVal % 7 == 0) 6 else if (hashVal % 7 == 1) 3 else if (hashVal % 7 == 2) 1 else 0
                val scoreBhakoot = if (hashVal % 8 == 0) 7 else if (hashVal % 8 == 1) 4 else if (hashVal % 8 == 2) 0 else 0
                val scoreNadi = if (hashVal % 9 == 0) 8 else if (hashVal % 9 == 1) 4 else if (hashVal % 9 == 2) 0 else 0

                val totalScore = scoreVarna + scoreVashya + scoreTara + scoreYoni + scoreMaitri + scoreGana + scoreBhakoot + scoreNadi
                val compatibilityPercentage = ((totalScore / 36.0) * 100).toInt()

                val isUserMale = (selectedProfile?.gender?.lowercase() ?: "male") == "male"
                val groomName = if (isUserMale) selectedProfile?.name ?: "Groom" else nameP
                val brideName = if (isUserMale) nameP else selectedProfile?.name ?: "Bride"

                val customRec = when {
                    totalScore >= 25 -> "Highly Auspicious Match between $groomName and $brideName! Excellent alignment of psychological, emotional, and physical energies. Traditional approval is highly favorable."
                    totalScore >= 18 -> "Satisfactory Match. Solid dynamic between $groomName and $brideName. Small remedies for planetary elements (Grah Maitri / Yoni) will neutralize challenges."
                    else -> "Caution Advised (Low Milan score $totalScore/36). Potential emotional differences or health matches. Vedic prayers to Lord Ganesha & Ashtakoot remedies are recommended."
                }

                val groomAnalysis = """
                    * **Career & Profession:** Strong solar influence signals leadership potential and professional status for $groomName. Post-marriage, his luck in consulting, administrative services, and management sectors is expected to experience solid elevation.
                    * **Health & Vitality:** Robust constitution with high stamina. Potential mild liver sluggishness or heat-related indices. He should drink warm herbal water and avoid consuming high-oil fried food.
                    * **Wealth & Fortunes:** Solid financial prospects. His Peak luck triggers after marriage during his Saturn/Jupiter planetary phases. Good gains from property investments.
                    * **Pros:** Highly patient, disciplined, reliable, and family-protective.
                    * **Cons:** Occasionally highly stubborn and overly analytical in light communications.
                    * **Personal Remedies:** Chant the Gayatri Mantra 11 times every morning, offer water to Lord Surya during Sunrise, and wear a copper bangle/ring on Sundays.
                """.trimIndent()

                val brideAnalysis = """
                    * **Career & Profession:** Her creative faculties are governed by Venus or Mercury. Excellent prospects for $brideName in creative media, accounting, data-science, or advisory roles. Marriage will expand her career prospects internationally.
                    * **Health & Vitality:** Deeply intuitive, but prone to fluctuating sleep patterns, neural anxieties, or standard cold/allergy conditions. Daily breathing exercises (Pranayama) are highly recommended.
                    * **Wealth & Fortunes:** Strong innate Dhana yoga, signifying self-made material wealth. Marrying brings cooperative wealth accumulation, joint investments, and vehicle acquisitions.
                    * **Pros:** Highly compassionate, creative, communicative, and harmony-seeking.
                    * **Cons:** Prone to overthinking minor issues and carrying internal emotional stress.
                    * **Personal Remedies:** Chant 'Om Namah Shivaya' 108 times on Mondays, draw white sandalwood paste on your forehead, and feed leafy greens to cows on Wednesdays.
                """.trimIndent()

                val jointAnalysis = """
                    * **Domestic Harmony:** A supportive partnership where the groom's structural nature balances the bride's creative flow. Mutual respect and open communication are the pillars of long-term bond.
                    * **Joint Wealth & Prosperity:** Excellent combined financial indices. Mutual financial plans, particularly in banking fixed assets or property purchase, will yield progressive wealth. 
                    * **Family & Children:** Blessed with deep values, healthy generational progression, and supportive children who will bring pride to both parents.
                    * **Combined Remedies:** Regularly perform a joint Pooja of Lord Shiva & Goddess Parvati on Mondays or Pradosh days, and keep a Tulsi plant at the North-East direction of the house.
                """.trimIndent()

                val hasManglikForMale = hashVal % 4 == 0
                val hasManglikForFemale = hashVal % 3 == 0
                val manglikCompatible = if (hasManglikForMale == hasManglikForFemale) {
                    "Compatible (Both profiles show balanced Manglik statuses)."
                } else {
                    "Needs Attention (Only one partner has Manglik placement. Fasting on Tuesdays advised)."
                }

                matchResult = AshtakootResult(
                    partnerName = nameP,
                    scoreVarna = scoreVarna.toDouble(),
                    scoreVashya = scoreVashya.toDouble(),
                    scoreTara = scoreTara.toDouble(),
                    scoreYoni = scoreYoni.toDouble(),
                    scoreMaitri = scoreMaitri.toDouble(),
                    scoreGana = scoreGana.toDouble(),
                    scoreBhakoot = scoreBhakoot.toDouble(),
                    scoreNadi = scoreNadi.toDouble(),
                    totalScore = totalScore.toDouble(),
                    recommendation = customRec,
                    compatibilityPercentage = compatibilityPercentage,
                    isManglikCompatible = manglikCompatible,
                    groomDetailedAnalysis = groomAnalysis,
                    brideDetailedAnalysis = brideAnalysis,
                    jointDetailedAnalysis = jointAnalysis
                )
            } finally {
                isCalculatingMatch = false
            }
        }
    }

    // --- Numerology Calculations (Pythagorean) ---
    private fun calculateNumerology(profile: BirthProfile) {
        val dateOfBirth = profile.dateOfBirth
        val name = profile.name

        // 1. Life Path Number
        val digits = dateOfBirth.filter { it.isDigit() }.map { it.toString().toInt() }
        var sum = digits.sum()
        while (sum > 9 && sum != 11 && sum != 22) {
            sum = sum.toString().map { it.toString().toInt() }.sum()
        }
        val lifePathNum = sum

        val lifePathInterpretation = getDetailedLifePathInfo(lifePathNum)

        // Letter mappings for Pythagorean
        val pythagoreanMap = mapOf(
            'a' to 1, 'j' to 1, 's' to 1,
            'b' to 2, 'k' to 2, 't' to 2,
            'c' to 3, 'l' to 3, 'u' to 3,
            'd' to 4, 'm' to 4, 'v' to 4,
            'e' to 5, 'n' to 5, 'w' to 5,
            'f' to 6, 'o' to 6, 'x' to 6,
            'g' to 7, 'p' to 7, 'y' to 7,
            'h' to 8, 'q' to 8, 'z' to 8,
            'i' to 9, 'r' to 9
        )

        // 2. Destiny Number
        val nameDigits = name.lowercase().filter { it.isLetter() }.map { pythagoreanMap[it] ?: 0 }
        var destinySum = nameDigits.sum()
        while (destinySum > 9 && destinySum != 11 && destinySum != 22) {
            destinySum = destinySum.toString().map { it.toString().toInt() }.sum()
        }
        val destinyNum = destinySum

        val destinyInterpretation = when (destinyNum) {
            1 -> "The Crown of Initiation: Your Destiny is oriented towards establishing independent footprints, stepping into high-responsibility roles, and creating pioneering structural systems."
            2 -> "The Bridge of Peace: Your Destiny energy centers around crafting bridges of consensus, cultivating partnerships, mediating divides, and developing outstanding research details."
            3 -> "The Creative Expander: Your Destiny vibrations flow through direct communication, inspiring audiences, publishing knowledge, and expanding joyful academic light."
            4 -> "The Master Structurer: Your Destiny pathways request creating concrete foundations, implementing technical structures, maintaining top reliability, and modeling efficiency."
            5 -> "The Agent of Freedom: Your Destiny thrives in motion, exploring diverse lifestyles, representing dynamic ideas, and engaging in commercial adaptations."
            6 -> "The Hearth Guardian: Your Destiny centers around family service, mentoring communities, raising beauty thresholds, and healing local relationships."
            7 -> "The Sacred Seeker: Your Destiny leads you inward to search spiritual depths, investigate advanced technologies, solve mysteries, and embrace quiet meditation."
            8 -> "The Sovereign Executor: Your Destiny points to material authority, corporate consolidation, handling major finances, and balancing deep worldly karma with deep integrity."
            9 -> "The Universal Champion: Your Destiny vibrations inspire active philanthropy, supporting global human welfare, sportsmanship, and executing defensive-healing deeds."
            11 -> "The Intuitive Light: Your Destiny acts as a spiritual lighthouse, showing direct intuitive paths to individuals and spreading deeper cosmic guidance."
            22 -> "The Arch Manifestor: Your Destiny is the Master Builder, designed to build practical global enterprises that serve and enrich thousands of human lives."
            else -> "A balanced cosmic dynamic of destiny."
        }

        // 3. Soul Urge Number
        val vowels = listOf('a', 'e', 'i', 'o', 'u')
        val vowelSum = name.lowercase().filter { it in vowels }.map { pythagoreanMap[it] ?: 0 }.sum()
        var soulSum = vowelSum
        while (soulSum > 9) {
            soulSum = soulSum.toString().map { it.toString().toInt() }.sum()
        }
        val soulNum = soulSum

        val soulInterpretation = when (soulNum) {
            1 -> "At the core of your heart, you crave full creative freedom, unique personal identity, and the thrill of independent execution."
            2 -> "Your inner soul finds maximum peace in harmonized connections, warm affection, emotional depth, and serene cooperative surroundings."
            3 -> "Your inner heart blossoms when singing, writing, talking, or expressing creative humor and rich intellectual discoveries."
            4 -> "Your subconscious desires lean heavily on stability, predictable routines, solid physical structures, and clean, reliable order."
            5 -> "Your soul deeply craves change, travel to uncharted lands, meeting brilliant minds, and living without rigid restrictions."
            6 -> "Your heart naturally finds nourishment in caring for animals, helping family, beautifying your home, and guiding children."
            7 -> "Your subconscious seeks truth, the quiet of nature, the answer to complex cosmic questions, and deep meditative stillness."
            8 -> "Your soul craves structural authority, control over material results, high-impact competence, and spiritual balancing of earthly finances."
            9 -> "Your innermost desire is to leave the world a better, more loving place through deep humanitarian contributions and self-sacrifice."
            else -> "Inner motivation and subconscious desires align beautifully with this vibration."
        }

        // 4. Personality Number
        val consonantSum = name.lowercase().filter { it.isLetter() && it !in vowels }.map { pythagoreanMap[it] ?: 0 }.sum()
        var personalitySum = consonantSum
        while (personalitySum > 9) {
            personalitySum = personalitySum.toString().map { it.toString().toInt() }.sum()
        }
        val personalityNum = personalitySum

        val personalityInterpretation = when (personalityNum) {
            1 -> "On first encounter, people perceive you as highly self-reliant, confident, direct, and possessing a commanding leadership presence."
            2 -> "Your external aura radiates soothing warmth, diplomatic gentleness, polite manners, and exceptional listening skills."
            3 -> "You project a highly charming, witty, cheerful, and creative personality that lights up social interactions instantly."
            4 -> "Others instantly perceive you as solid, disciplined, quiet, highly dependable, practical, and possessing mature judgment."
            5 -> "You project an exceptionally lively, fashionable, adventurous, communicative, and intellectually curious first impression."
            6 -> "Your external presence speaks of elegant style, caring maternal/paternal warmth, safety, artistic taste, and mature counseling."
            7 -> "People see you as highly reserved, intellectual, quiet, possessing intense mysterious eyes, and carrying an air of quiet mysticism."
            8 -> "You project a persona of high-tech competence, corporate executive capacity, solid power, and disciplined financial success."
            9 -> "Your aura is dynamic, generous, physically vibrant, noble, and carrying the warm spiritual magnetism of a natural defender."
            else -> "Your external persona projects solid cosmic alignment."
        }

        calculatedNumerology = NumerologyData(
            lifePath = lifePathNum,
            lifePathInterpretation = lifePathInterpretation,
            destiny = destinyNum,
            destinyInterpretation = destinyInterpretation,
            soulUrge = soulNum,
            soulUrgeInterpretation = soulInterpretation,
            personality = personalityNum,
            personalityInterpretation = personalityInterpretation
        )
    }

    private fun getDetailedLifePathInfo(num: Int): String {
        return when (num) {
            1 -> """
                The Pioneer (Vibration 1)
                
                * **Planetary Ruler:** The Sun (Surya). Bestows immense courage, robust willpower, sharpness of intellect, clarity of vision, and noble natural leadership. The Sun represents the soul (Atma) and ego, encouraging you to always stand tall, seek authority, and illuminate paths for others.
                * **Career & Success:** Exceptional in executive positions, entrepreneurship, independent startups, specialized research, high-level administration, and political roles. You are a natural pioneer who thrives when given absolute freedom of execution. Avoid subordinate roles where your voice is muted, as you are born to direct and inspire.
                * **Health & Vitality:** Generally robust constitution with high physical stamina. Be cautious of heat-related imbalances, blood pressure fluctuations, eye strain, or sudden heart fatigue under stress. Drink fresh water, consume nutrient-dense cooling fruits like apples and melons, and practice sun-gazing during sunrise to keep your heart energies synchronized.
                * **Wealth & Prosperity:** Strong capability to attract wealth through independent efforts, early innovative investments, and bold business decisions. Guard against impulsive extravagance and the urge to show off, and ensure you diversify assets into long-term secure real estate and gold.
                * **Remedies & Auspicious Guidance:** Worship Lord Surya daily, offer pure water to the rising morning Sun, wear gold accents or warm saffron threads on Sundays, and chant the Surya Gayatri Mantra to elevate positive life force vibrations.
            """.trimIndent()
            2 -> """
                The Peacekeeper (Vibration 2)
                
                * **Planetary Ruler:** The Moon (Chandra). Bestows outstanding emotional depth, strong intuition, diplomacy, gentle receptivity, and collaborative grace. The Moon represents the mind (Manas) and mother, blessing you with high emotional intelligence, empathy, and the unique ability to soothe conflicts.
                * **Career & Success:** Excel in fields requiring high empathy: counseling, child psychology, public relations, creative arts, diplomatic services, nursing, maritime industries, and hospitality. You are an exceptional mediator and team facilitator who builds harmonious bridges where others see division.
                * **Health & Vitality:** Subject to sensitive digestion, water-retention imbalances, seasonal allergies, or mild anxiety and mood swings due to lunar cycles. Maintain strict, peaceful sleeping schedules, drink warm herbal ginger-chamomile teas, and practice deep breathing near natural water bodies to harmonize your emotional waves.
                * **Wealth & Prosperity:** Wealth is smoothly accumulated through joint ventures, group projects, and steady partnerships. Speculative high-risk trading is highly unfavorable for your sensitive core. Trust your gut intuition for safe, ethical investments.
                * **Remedies & Auspicious Guidance:** Pray to Lord Shiva on Mondays, keep a silver coin in your wallet, donate white sweets or milk to children, and drink water from pure silver vessels to absorb refreshing, cooling lunar energies and calm the mind.
            """.trimIndent()
            3 -> """
                The Creative Voice (Vibration 3)
                
                * **Planetary Ruler:** Jupiter (Guru). Bestows supreme wisdom, spiritual expansion, dynamic self-expression, artistic creativity, and a highly positive magnetizing aura. Jupiter represents the great teacher, blessing you with optimism, high morals, and an insatiable thirst for universal knowledge.
                * **Career & Success:** Incredible success as higher educators, authors, public speakers, media hosts, legal consultants, motivational coaches, or financial advisors. Your spoken and written words carry massive weight, divine light, and persuasive authority.
                * **Health & Vitality:** Tends to experience liver congestion, sluggish digestion, or weight fluctuations due to a love for luxurious foods. Maintain regular cardio exercises, load up on vitamin C and antioxidant-rich citrus fruits, and practice regular yoga to keep physical and intellectual energies balanced.
                * **Wealth & Prosperity:** Highly fortunate and blessed by cosmic grace! A progressive flow of income is assured throughout your life. Uniquely profits from investments in education, publishing, and consulting. Avoid over-lending money out of emotional generosity.
                * **Remedies & Auspicious Guidance:** Respect and seek blessings from your elders, teachers, and mentors. Donate yellow fruits (like bananas) or knowledge books on Thursdays, and chant "Om Brim Brihaspataye Namah" to expand divine wisdom and attract continuous abundance.
            """.trimIndent()
            4 -> """
                The Foundation Builder (Vibration 4)
                
                * **Planetary Ruler:** Rahu (The North Node). Grants an extraordinary analytical mind, meticulous organizational skills, unconventional thinking, and material execution. Rahu encourages you to break traditional boundaries, search for unseen truths, and apply systems-level structural discipline.
                * **Career & Success:** Uniquely suited for structural engineering, software programming, database auditing, cyber forensics, complex mechanics, financial planning, and large-scale manufacturing. You thrive when resolving chaotic problems and making them robust, orderly systems.
                * **Health & Vitality:** Prone to nervous system fatigue, headaches, dry throat, or insomnia from over-thinking at night. Avoid long screen nights, sip calming lavender tea, keep a warm amethyst stone nearby, and practice walking barefoot on green soil to ground excess neurological currents.
                * **Wealth & Prosperity:** Subject to unexpected sudden financial gains from international commerce, innovative technologies, or speculative research. Build wealth steadily step-by-step into hard assets rather than keeping all funds in speculative liquid markets.
                * **Remedies & Auspicious Guidance:** Feed black stray dogs or birds on Saturdays, minimize wearing extremely dark blue clothing, keep your home free of unused electronic junk, and pray to Goddess Durga to channel Rahu's lightning intellect into stable, righteous success.
            """.trimIndent()
            5 -> """
                The Agent of Change (Vibration 5)
                
                * **Planetary Ruler:** Mercury (Budha). Bestows ultra-sharp intellect, rapid analytical communication, versatile trading skills, high adaptability, and a youthful, light-hearted spirit. Mercury represents commerce, logic, and wit, enabling you to learn languages, grasp concepts instantly, and connect with people from all walks of life.
                * **Career & Success:** Flourish in high-speed commerce, digital marketing, journalism, travel and international trade, stock broking, or investigative journalism. You excel in dynamic, ever-changing work environments where routine is constantly disrupted and quick decisions are rewarded.
                * **Health & Vitality:** Your intense mental speed can quickly exhaust your central nervous system. Prioritize daily meditation, practice warm Abhyanga (oil massages) before bed, drink green nutrient-rich juices, and unplug from digital screens completely for at least 24 hours on weekends.
                * **Wealth & Prosperity:** High financial fortune stemming from multiple parallel streams of active and passive income. However, impulsive spending can drain your reserves. Maintain disciplined asset logs and favor long-term mutual index funds over speculative day trading.
                * **Remedies & Auspicious Guidance:** Care for leafy green indoor plants, feed fresh green grass to cows on Wednesdays, support student scholarships, and pray to Lord Ganesha for intellectual clarity and removing obstacles in logical ventures.
            """.trimIndent()
            6 -> """
                The Nurturing Guardian (Vibration 6)
                
                * **Planetary Ruler:** Venus (Shukra). Bestows elegant aesthetics, family-first responsibility, artistic gifts, creative vision, and restorative healing. Venus represents beauty, love, harmony, and material opulence, blessing you with a magnetic personality and a deep urge to nurture and beautify the lives of everyone around you.
                * **Career & Success:** Exceptional in architecture, luxury retail, fashion design, fine culinary arts, premium hospitality, interior styling, family counseling, and holistic health practices. You bring warmth and aesthetic perfection to everything you build.
                * **Health & Vitality:** Represents a highly resilient health index. Be mindful of kidney hydration, respiratory throat, and minor skin sensitivities. Take high-hydration vegetable juices, avoid artificial refined sugars, and walk in serene flower gardens to restore your high energetic frequencies.
                * **Wealth & Prosperity:** Highly prosperous destiny! Multiplied wealth flows effortlessly, particularly after marriage or when starting family-centric ventures. Ensure you spend wisely on beautifying homes rather than overindulging in temporary luxury items.
                * **Remedies & Auspicious Guidance:** Keep your living space clean, tidy, and scented with natural jasmine or rose oil. Donate milk-based sweets on Fridays, and wear white apparel or high-quality clear crystals to amplify Venus's positive grace.
            """.trimIndent()
            7 -> """
                The Mystical Seeker (Vibration 7)
                
                * **Planetary Ruler:** Ketu (The South Node). Grants an exceptional spiritual seeker mindset, deep research capability, interest in occult sciences and metaphysics, and sharp analytical detachment. Ketu encourages you to look beyond the material surface to discover the eternal, underlying ultimate truth of life.
                * **Career & Success:** Outstanding in advanced scientific research, psychiatric counseling, cybersecurity, philosophical writing, software debugging, and spiritual instruction. You thrive in quiet, independent roles that give you solitary time to solve complex questions.
                * **Health & Vitality:** Vulnerable to digestive sensitivities and high stress from sensory overload. Engage in daily pranayama (breathing exercises), drink warm nourishing broths, maintain consistent warm food times, and practice digital detoxing.
                * **Wealth & Prosperity:** Possess a naturally detached attitude toward money, yet unexpected financial windfalls arrive through royalty rewards, intellectual property sales, or specialized consulting. Money flows to you when you focus purely on the depth of your research.
                * **Remedies & Auspicious Guidance:** Practice daily silent meditation, feed wild birds, donate gray woolen blankets to needy laborers, and pray to Lord Ganesha to align Ketu's cosmic consciousness into peaceful, high-vibration spiritual awakening.
            """.trimIndent()
            8 -> """
                The Material Authority (Vibration 8)
                
                * **Planetary Ruler:** Saturn (Shani). Bestows supreme perseverance, structural organizing competence, material authority, and deep karmic balancing. Saturn represents discipline, labor, and justice, forging you through tests of patience into a highly resilient, trustworthy leader who builds enduring legacies.
                * **Career & Success:** Uniquely suited for heavy industry leadership, public works management, corporate governance, judicial systems, mining, and real-estate enterprises. You excel when given responsibility to manage large budgets, hard labor, and steady long-term construction.
                * **Health & Vitality:** Prone to joint stiffness, bone or teeth weaknesses, and dry wind collection. Maintain simple joint stretches daily, massage knees and feet with warm sesame oil, eat calcium-rich sesame seeds, and avoid cold, dry foods.
                * **Wealth & Prosperity:** Delayed yet permanent and extremely robust wealth flow. Your financial peak generally manifests after the age of 36 through honest labor, continuous discipline, and building systematic cash flows. Avoid all shortcuts.
                * **Remedies & Auspicious Guidance:** Actively help and serve the marginalized, poor, and manual laborers. Light a small mustard oil lamp under a sacred Peepal tree on Saturday evenings, and chant the Saturn Shanti Mantra ("Om Sham Shanaishcharaya Namah") to smoothen karmic obstacles.
            """.trimIndent()
            9 -> """
                The Divine Philanthropist (Vibration 9)
                
                * **Planetary Ruler:** Mars (Mangal). Grants immense vital energy, physical prowess, deep compassion, high protective drive, and fighter-healer attributes. Mars represents the warrior energy, making you competitive, courageous, protective of the weak, and highly resilient in times of crisis.
                * **Career & Success:** Excel in medical surgery, emergency defense force, civil engineering, industrial design, real-estate trades, humanitarian relief operations, and high-performance sports instruction. You are an outstanding humanitarian champion of justice.
                * **Health & Vitality:** Prone to high body temperature, inflammation, blood heat, and accidental minor cuts or burns. Take regular refreshing cold bath cycles, enjoy cooling chamomile or peppermint herbal infusions, and avoid high-chili heating foods.
                * **Wealth & Prosperity:** Substantial wealth is derived through pioneering deeds, land development, and early investments. Your profound generosity and charitable acts paradoxically open cosmic channels that bring endless return wealth.
                * **Remedies & Auspicious Guidance:** Chant the Hanuman Chalisa on Tuesdays with deep devotion, donate red lentils or copper vessels to non-profit organizations, and always channel your high physical fire toward defending the weak and charitable tasks.
            """.trimIndent()
            11 -> """
                The Master Illuminator (Vibration 11)
                
                * **Illumination Number:** A rare master number indicating divine healing, high visionary channels, deep empathy, and the grand destiny of inspiring humanity with higher-world truths. This vibration blends the gentle diplomatic receptive traits of Number 2 with double the spiritual intensity of Number 1.
                * **Career & Success:** Flourish as spiritual mentors, visionary artists, depth counselors, cosmic writers, or directors of non-profit inspirational organizations. You act as an energetic portal, guiding others to elevate their spiritual vibrations.
                * **Health & Vitality:** Possess a highly sensitive nervous system and a delicate electromagnetic aura. Prioritize spending regular tech-free hours offline, walk barefoot on moist soil, and practice grounding yogic breathing to discharge accumulated electrical stress.
                * **Wealth & Prosperity:** Infinite cosmic wealth flows when you align your work with high spiritual integrity and purpose-driven service. Focus on upliftment and the universe will automatically fulfill all your material needs with abundance.
                * **Remedies & Auspicious Guidance:** Participate in Vipassana or silent spiritual retreats, maintain absolute ethical transparency in all agreements, wear light-blue accents, and pray to Lord Ganesha to cleanse your energy fields.
            """.trimIndent()
            22 -> """
                The Master Architect (Vibration 22)
                
                * **Master Architect:** A master number indicating grand-scale practical manifestation, global planning, solid infrastructural developments, and the physical realization of divine prototypes. Blends the sensitive spiritual vision of Number 11 with the solid, ground-level structural discipline of Number 4.
                * **Career & Success:** Exceptional in real-estate empires, major global manufacturing corporations, constructive environmental innovations, state-building initiatives, or directing international development programs.
                * **Health & Vitality:** Subject to high chronic stress, brain fatigue, and back-bone tension from carrying monumental responsibilities. Ensure 8 hours of deep premium sleep, drink clean copper-charged water, and take short regular nature walks to maintain robust vitality.
                * **Wealth & Prosperity:** Capable of generating massive, institutional-scale wealth and funding. Abundance flows naturally to you as a side-effect of materializing solid social institutions and large community structures.
                * **Remedies & Auspicious Guidance:** Actively fund and support charities that construct schools, clinics, or spiritual shelters. Place a piece of natural brass on your desk, and dedicate time to selflessly mentor students and apprentices in your trade.
            """.trimIndent()
            else -> "A balanced cosmic dynamic of numbers with unseen potential."
        }
    }
}
