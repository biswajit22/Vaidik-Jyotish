package com.example.ui.components

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class GeocodingResult(
    val latitude: Double,
    val longitude: Double,
    val timezone: String
)

data class GeocodingResultWithTitle(
    val title: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String
)

object CoordinateResolver {
    private const val TAG = "CoordinateResolver"
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // High fidelity offline mapping of popular Indian cities to guarantee instant operation
    private val offlineCities = mapOf(
        "kolkata" to GeocodingResult(22.5726, 88.3639, "GMT+5:30"),
        "calcutta" to GeocodingResult(22.5726, 88.3639, "GMT+5:30"),
        "mumbai" to GeocodingResult(19.0760, 72.8777, "GMT+5:30"),
        "bombay" to GeocodingResult(19.0760, 72.8777, "GMT+5:30"),
        "delhi" to GeocodingResult(28.7041, 77.1025, "GMT+5:30"),
        "new delhi" to GeocodingResult(28.6139, 77.2090, "GMT+5:30"),
        "bengaluru" to GeocodingResult(12.9716, 77.5946, "GMT+5:30"),
        "bangalore" to GeocodingResult(12.9716, 77.5946, "GMT+5:30"),
        "chennai" to GeocodingResult(13.0827, 80.2707, "GMT+5:30"),
        "madras" to GeocodingResult(13.0827, 80.2707, "GMT+5:30"),
        "hyderabad" to GeocodingResult(17.3850, 78.4867, "GMT+5:30"),
        "pune" to GeocodingResult(18.5204, 73.8567, "GMT+5:30"),
        "varanasi" to GeocodingResult(25.3176, 82.9739, "GMT+5:30"),
        "kashi" to GeocodingResult(25.3176, 82.9739, "GMT+5:30"),
        "patna" to GeocodingResult(25.5941, 85.1376, "GMT+5:30"),
        "guwahati" to GeocodingResult(26.1158, 91.7086, "GMT+5:30"),
        "siliguri" to GeocodingResult(26.7271, 88.3953, "GMT+5:30"),
        "dhaka" to GeocodingResult(23.8103, 90.4125, "GMT+6:00"),
        "london" to GeocodingResult(51.5074, -0.1278, "GMT+1:00"),
        "new york" to GeocodingResult(40.7128, -74.0060, "GMT-4:00")
    )

    suspend fun resolve(cityName: String): GeocodingResult? = withContext(Dispatchers.IO) {
        val query = cityName.trim()
        if (query.isEmpty()) return@withContext null

        val lowerQuery = query.lowercase()

        // Extract first segment in case they typed/copied "City, State, Country"
        val cleanQuery = if (query.contains(",")) query.substringBefore(",").trim() else query

        // 1. Try Photon Komoot API on full query first! (Extremely precise, covers every village/neighborhood in the world)
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = "https://photon.komoot.io/api/?q=$encodedQuery&limit=1&lang=en"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrEmpty() && bodyString.contains("features")) {
                        val root = JSONObject(bodyString)
                        val arr = root.optJSONArray("features")
                        if (arr != null && arr.length() > 0) {
                            val first = arr.getJSONObject(0)
                            val geom = first.optJSONObject("geometry")
                            if (geom != null) {
                                val coords = geom.optJSONArray("coordinates")
                                if (coords != null && coords.length() >= 2) {
                                    val lon = coords.getDouble(0)
                                    val lat = coords.getDouble(1)
                                    return@withContext GeocodingResult(
                                        latitude = lat,
                                        longitude = lon,
                                        timezone = estimateTimezone(lat, lon)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Photon resolve failed on full query", e)
        }

        // 2. Try Photon on clean query
        if (cleanQuery != query && cleanQuery.isNotEmpty()) {
            try {
                val encodedQuery = URLEncoder.encode(cleanQuery, "UTF-8")
                val url = "https://photon.komoot.io/api/?q=$encodedQuery&limit=1&lang=en"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val bodyString = response.body?.string()
                        if (!bodyString.isNullOrEmpty() && bodyString.contains("features")) {
                            val root = JSONObject(bodyString)
                            val arr = root.optJSONArray("features")
                            if (arr != null && arr.length() > 0) {
                                val first = arr.getJSONObject(0)
                                val geom = first.optJSONObject("geometry")
                                if (geom != null) {
                                    val coords = geom.optJSONArray("coordinates")
                                    if (coords != null && coords.length() >= 2) {
                                        val lon = coords.getDouble(0)
                                        val lat = coords.getDouble(1)
                                        return@withContext GeocodingResult(
                                            latitude = lat,
                                            longitude = lon,
                                            timezone = estimateTimezone(lat, lon)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Photon resolve failed on clean query", e)
            }
        }

        // 3. Try Open-Meteo Geocoding API with cleanQuery (Primary fallback, super fast and free)
        if (cleanQuery.isNotEmpty()) {
            try {
                val encodedQuery = URLEncoder.encode(cleanQuery, "UTF-8")
                val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encodedQuery&count=1&language=en&format=json"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "VaidikJyotishApp/2.5")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val bodyString = response.body?.string()
                        if (!bodyString.isNullOrEmpty() && bodyString.contains("results")) {
                            val root = JSONObject(bodyString)
                            val arr = root.optJSONArray("results")
                            if (arr != null && arr.length() > 0) {
                                val first = arr.getJSONObject(0)
                                val lat = first.getDouble("latitude")
                                val lon = first.getDouble("longitude")
                                return@withContext GeocodingResult(
                                    latitude = lat,
                                    longitude = lon,
                                    timezone = estimateTimezone(lat, lon)
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Open-Meteo resolve coordinate request failed", e)
            }
        }

        // 4. Try Nominatim with the ORIGINAL FULL QUERY as secondary online lookup
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = "https://nominatim.openstreetmap.org/search?q=$encodedQuery&format=json&limit=1"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "VaidikJyotishAndroidClient/2.5 bbiswajit201@gmail.com")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrEmpty() && bodyString != "[]") {
                        val arr = JSONArray(bodyString)
                        if (arr.length() > 0) {
                            val first = arr.getJSONObject(0)
                            val lat = first.getDouble("lat")
                            val lon = first.getDouble("lon")
                            return@withContext GeocodingResult(
                                latitude = lat,
                                longitude = lon,
                                timezone = estimateTimezone(lat, lon)
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Search coordinate request failed on Nominatim", e)
        }

        // 5. Fallback to offline dictionary
        for ((key, value) in offlineCities) {
            if (lowerQuery.contains(key)) {
                return@withContext value
            }
        }

        // Generic fallback if not resolved (Kolkata)
        return@withContext GeocodingResult(22.5726, 88.3639, "GMT+5:30")
    }

    private fun estimateTimezone(latitude: Double, longitude: Double): String {
        // India is roughly Longitude 68 to 97 and Latitude 6 to 37
        if (longitude in 68.0..98.0 && latitude in 6.0..37.0) {
            return "GMT+5:30"
        }
        // Approximate other timezones dynamically based on longitude (15 degrees = 1 hour)
        val rawOffsetHours = (longitude / 15.0).roundToInt()
        val formattedOffset = if (rawOffsetHours >= 0) {
            "+$rawOffsetHours:00"
        } else {
            "$rawOffsetHours:00"
        }
        return "GMT$formattedOffset"
    }

    suspend fun searchCities(query: String): List<GeocodingResultWithTitle> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.length < 2) return@withContext emptyList()
        val results = mutableListOf<GeocodingResultWithTitle>()

        // Extract first segment to bypass commas for fallback Open-Meteo
        val cleanQ = if (q.contains(",")) q.substringBefore(",").trim() else q

        // 1. Query Photon API (Primary, OSM database covering absolutely all streets, neighborhoods, villages, cities globally)
        try {
            val encodedQuery = URLEncoder.encode(q, "UTF-8")
            val url = "https://photon.komoot.io/api/?q=$encodedQuery&limit=10&lang=en"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (!bodyString.isNullOrEmpty() && bodyString.contains("features")) {
                        val root = JSONObject(bodyString)
                        val arr = root.optJSONArray("features")
                        if (arr != null) {
                            for (i in 0 until arr.length()) {
                                val feature = arr.getJSONObject(i)
                                val geom = feature.optJSONObject("geometry")
                                val props = feature.optJSONObject("properties")
                                if (geom != null && props != null) {
                                    val coords = geom.optJSONArray("coordinates")
                                    if (coords != null && coords.length() >= 2) {
                                        val lon = coords.getDouble(0)
                                        val lat = coords.getDouble(1)
                                        
                                        val name = props.optString("name")
                                        val city = props.optString("city")
                                        val state = props.optString("state")
                                        val country = props.optString("country")
                                        
                                        val title = buildString {
                                            append(name)
                                            if (city.isNotEmpty() && !city.equals(name, ignoreCase = true)) {
                                                append(", ")
                                                append(city)
                                            }
                                            if (state.isNotEmpty() && !state.equals(city, ignoreCase = true) && !state.equals(name, ignoreCase = true)) {
                                                append(", ")
                                                append(state)
                                            }
                                            if (country.isNotEmpty()) {
                                                append(", ")
                                                append(country)
                                            }
                                        }

                                        if (results.none { kotlin.math.abs(it.latitude - lat) < 0.01 && kotlin.math.abs(it.longitude - lon) < 0.01 }) {
                                            results.add(
                                                GeocodingResultWithTitle(
                                                    title = title,
                                                    latitude = lat,
                                                    longitude = lon,
                                                    timezone = estimateTimezone(lat, lon)
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Photon search failed", e)
        }

        // 2. Fallback: Query Open-Meteo Geocoding API if cleanQ is valid (Secondary fallback)
        if (results.size < 5 && cleanQ.isNotEmpty()) {
            try {
                val encodedQuery = URLEncoder.encode(cleanQ, "UTF-8")
                val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encodedQuery&count=8&language=en&format=json"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "VaidikJyotishApp/2.5")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val bodyString = response.body?.string()
                        if (!bodyString.isNullOrEmpty() && bodyString.contains("results")) {
                            val root = JSONObject(bodyString)
                            val arr = root.optJSONArray("results")
                            if (arr != null) {
                                for (i in 0 until arr.length()) {
                                    val obj = arr.getJSONObject(i)
                                    val name = obj.optString("name")
                                    val admin1 = obj.optString("admin1")
                                    val country = obj.optString("country")
                                    val lat = obj.optDouble("latitude")
                                    val lon = obj.optDouble("longitude")

                                    val title = buildString {
                                        append(name)
                                        if (admin1.isNotEmpty()) {
                                            append(", ")
                                            append(admin1)
                                        }
                                        if (country.isNotEmpty()) {
                                            append(", ")
                                            append(country)
                                        }
                                    }

                                    if (results.none { kotlin.math.abs(it.latitude - lat) < 0.01 && kotlin.math.abs(it.longitude - lon) < 0.01 }) {
                                        results.add(
                                            GeocodingResultWithTitle(
                                                title = title,
                                                latitude = lat,
                                                longitude = lon,
                                                timezone = estimateTimezone(lat, lon)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Open-Meteo search failed", e)
            }
        }

        // 3. Fallback: Query Nominatim as tertiary fallback with the ORIGINAL EXACT QUERY (handles custom structures/typos)
        if (results.size < 5) {
            try {
                val encodedQuery = URLEncoder.encode(q, "UTF-8")
                val url = "https://nominatim.openstreetmap.org/search?q=$encodedQuery&format=json&limit=5"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "VaidikJyotishAndroidClient/2.5 bbiswajit201@gmail.com")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val bodyString = response.body?.string()
                        if (!bodyString.isNullOrEmpty() && bodyString != "[]") {
                            val arr = JSONArray(bodyString)
                            for (i in 0 until arr.length()) {
                                val obj = arr.getJSONObject(i)
                                val title = obj.getString("display_name")
                                val lat = obj.getDouble("lat")
                                val lon = obj.getDouble("lon")
                                if (results.none { kotlin.math.abs(it.latitude - lat) < 0.01 && kotlin.math.abs(it.longitude - lon) < 0.01 }) {
                                    results.add(
                                        GeocodingResultWithTitle(
                                            title = title,
                                            latitude = lat,
                                            longitude = lon,
                                            timezone = estimateTimezone(lat, lon)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Nominatim search failed on original query", e)
            }
        }

        // 4. Add offline matching cities at the end if we have small results list
        if (results.size < 3) {
            for ((key, value) in offlineCities) {
                if (key.contains(q.lowercase()) || q.lowercase().contains(key)) {
                    val title = key.replaceFirstChar { it.uppercase() }
                    if (results.none { it.title.equals(title, ignoreCase = true) }) {
                        results.add(
                            GeocodingResultWithTitle(
                                title = title,
                                latitude = value.latitude,
                                longitude = value.longitude,
                                timezone = value.timezone
                            )
                        )
                    }
                }
            }
        }

        return@withContext results
    }
}
