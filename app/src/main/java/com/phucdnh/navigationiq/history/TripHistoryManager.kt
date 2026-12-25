package com.phucdnh.navigationiq.history

import android.content.Context
import com.phucdnh.navigationiq.model.TripSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

object TripHistoryManager {
    private const val PREFS_NAME = "navigation_iq_prefs"
    private const val KEY_ENABLED = "trip_history_enabled"
    private const val KEY_HISTORY_JSON = "trip_history_json"
    private const val KEY_VEHICLE = "trip_history_vehicle"
    private const val KEY_SCENERY = "trip_history_scenery"
    private const val MAX_HISTORY_ITEMS = 30

    private val _isEnabled = MutableStateFlow(false)
    val isEnabledFlow: StateFlow<Boolean> = _isEnabled.asStateFlow()

    private val _history = MutableStateFlow<List<TripSummary>>(emptyList())
    val historyFlow: StateFlow<List<TripSummary>> = _history.asStateFlow()

    private val _selectedVehicle = MutableStateFlow("motorbike")
    val selectedVehicleFlow: StateFlow<String> = _selectedVehicle.asStateFlow()

    private val _selectedScenery = MutableStateFlow("city")
    val selectedSceneryFlow: StateFlow<String> = _selectedScenery.asStateFlow()

    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _isEnabled.value = prefs.getBoolean(KEY_ENABLED, false)
        _history.value = loadFromPrefs(prefs)
        _selectedVehicle.value = prefs.getString(KEY_VEHICLE, "motorbike") ?: "motorbike"
        _selectedScenery.value = prefs.getString(KEY_SCENERY, "city") ?: "city"
        initialized = true
    }

    fun isHistoryEnabled(context: Context): Boolean {
        init(context)
        return _isEnabled.value
    }

    @Synchronized
    fun setHistoryEnabled(context: Context, enabled: Boolean) {
        init(context)
        _isEnabled.value = enabled
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    @Synchronized
    fun setArtworkStyle(context: Context, vehicle: String, scenery: String) {
        init(context)
        _selectedVehicle.value = vehicle
        _selectedScenery.value = scenery
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_VEHICLE, vehicle)
            .putString(KEY_SCENERY, scenery)
            .apply()
    }

    fun getHistory(context: Context): List<TripSummary> {
        init(context)
        return _history.value
    }

    @Synchronized
    fun addTrip(context: Context, summary: TripSummary) {
        init(context)
        if (!_isEnabled.value) return

        val current = _history.value.toMutableList()
        // Prevent accidental duplicate logs within 30 seconds for the same destination
        val recentDup = current.firstOrNull()
        if (recentDup != null &&
            recentDup.destination == summary.destination &&
            kotlin.math.abs(summary.timestamp - recentDup.timestamp) < 30_000L
        ) {
            return
        }

        val inferredScenery = inferScenery(summary.destination)
        val inferredVehicle = inferVehicle(summary.avgSpeed, inferredScenery)
        val enriched = summary.copy(
            vehicle = inferredVehicle,
            scenery = inferredScenery
        )
        current.add(0, enriched)
        val trimmed = if (current.size > MAX_HISTORY_ITEMS) {
            current.take(MAX_HISTORY_ITEMS)
        } else {
            current
        }

        _history.value = trimmed
        saveToPrefs(context, trimmed)
    }

    private fun normalizeForMatch(text: String): String {
        val decomposed = java.text.Normalizer.normalize(text.lowercase(), java.text.Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{Mn}+"), "")
            .replace('đ', 'd')
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
    }

    private fun containsKeyword(normalizedText: String, keywords: List<String>): Boolean {
        if (normalizedText.isBlank()) return false
        val padded = " $normalizedText "
        return keywords.any { kw -> padded.contains(" $kw ") }
    }

    fun inferScenery(destination: String): String {
        val norm = normalizeForMatch(destination)
        if (norm.isBlank()) return "city"

        val beachKeywords = listOf(
            "bien", "bai bien", "bai tam", "bai sau", "bai truoc", "vinh", "dao",
            "cua bien", "hai dang", "vung tau", "nha trang", "phu quoc", "mui ne",
            "con dao", "quy nhon", "ha long", "sam son", "cua lo", "phan thiet",
            "do son", "cat ba", "ly son", "phu quy", "beach", "coast", "coastal",
            "ocean", "sea", "seaside", "island", "bay", "harbor", "harbour",
            "pier", "marina", "lighthouse", "shore", "boardwalk"
        )
        if (containsKeyword(norm, beachKeywords)) return "beach"

        val mountainKeywords = listOf(
            "nui", "deo", "doi", "dinh", "cao nguyen", "thung lung", "da lat",
            "sapa", "sa pa", "tam dao", "ba vi", "moc chau", "ha giang", "tay bac",
            "bao loc", "mang den", "ba na", "fansipan", "langbiang", "mountain",
            "mount", "hill", "peak", "summit", "ridge", "highland", "highlands",
            "valley", "pass", "alpine", "canyon", "cliff"
        )
        if (containsKeyword(norm, mountainKeywords)) return "mountain"

        val forestKeywords = listOf(
            "rung", "vuon quoc gia", "cat tien", "tram chim", "cuc phuong",
            "phong nha", "ba be", "forest", "woods", "woodland", "national park"
        )
        if (containsKeyword(norm, forestKeywords)) return "forest"

        val fieldKeywords = listOf(
            "cong vien", "dong que", "nong trai", "trang trai", "ho", "song",
            "suoi", "thac", "khu sinh thai", "cam trai", "trail", "park",
            "garden", "botanical", "lake", "river", "stream", "waterfall",
            "farm", "meadow", "field", "countryside", "camp", "camping",
            "picnic", "nature", "reserve"
        )
        if (containsKeyword(norm, fieldKeywords)) return "field"

        return "city"
    }

    fun inferVehicle(avgSpeed: String, scenery: String): String {
        val numMatch = Regex("([0-9]+(?:\\.[0-9]+)?)").find(avgSpeed) ?: return "motorbike"
        val rawSpeed = numMatch.groupValues[1].toDoubleOrNull() ?: return "motorbike"
        val speedKmh = if (avgSpeed.contains("mph", ignoreCase = true)) {
            rawSpeed * 1.60934
        } else {
            rawSpeed
        }
        if (speedKmh <= 0.0) return "motorbike"
        if (speedKmh < 7.0) return "walk"
        val bikeMaxKmh = if (scenery == "city") 14.0 else 18.0
        return if (speedKmh < bikeMaxKmh) "bicycle" else "motorbike"
    }

    @Synchronized
    fun updateTripStyle(context: Context, index: Int, vehicle: String, scenery: String) {
        init(context)
        val current = _history.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(vehicle = vehicle, scenery = scenery)
            _history.value = current
            saveToPrefs(context, current)
        }
    }

    @Synchronized
    fun updateTripDetails(context: Context, index: Int, vehicle: String, scenery: String, note: String) {
        init(context)
        val current = _history.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(vehicle = vehicle, scenery = scenery, note = note)
            _history.value = current
            saveToPrefs(context, current)
        }
    }

    @Synchronized
    fun updateTripNote(context: Context, index: Int, note: String) {
        init(context)
        val current = _history.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(note = note)
            _history.value = current
            saveToPrefs(context, current)
        }
    }

    @Synchronized
    fun setTripLocked(context: Context, index: Int, locked: Boolean) {
        init(context)
        val current = _history.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(isLocked = locked)
            _history.value = current
            saveToPrefs(context, current)
        }
    }

    @Synchronized
    fun deleteTrip(context: Context, index: Int) {
        init(context)
        val current = _history.value.toMutableList()
        if (index in current.indices && !current[index].isLocked) {
            current.removeAt(index)
            _history.value = current
            saveToPrefs(context, current)
        }
    }

    @Synchronized
    fun clearHistory(context: Context) {
        init(context)
        _history.value = emptyList()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_HISTORY_JSON)
            .apply()
    }

    private fun loadFromPrefs(prefs: android.content.SharedPreferences): List<TripSummary> {
        val raw = prefs.getString(KEY_HISTORY_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<TripSummary>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                list.add(
                    TripSummary(
                        destination = obj.optString("destination", ""),
                        duration = obj.optString("duration", ""),
                        distance = obj.optString("distance", ""),
                        avgSpeed = obj.optString("avgSpeed", ""),
                        startTime = obj.optString("startTime", ""),
                        endTime = obj.optString("endTime", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        vehicle = obj.optString("vehicle", "motorbike"),
                        scenery = obj.optString("scenery", "city"),
                        note = obj.optString("note", ""),
                        isLocked = obj.optBoolean("isLocked", false)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveToPrefs(context: Context, list: List<TripSummary>) {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("destination", item.destination)
                put("duration", item.duration)
                put("distance", item.distance)
                put("avgSpeed", item.avgSpeed)
                put("startTime", item.startTime)
                put("endTime", item.endTime)
                put("timestamp", item.timestamp)
                put("vehicle", item.vehicle)
                put("scenery", item.scenery)
                put("note", item.note)
                put("isLocked", item.isLocked)
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HISTORY_JSON, arr.toString())
            .apply()
    }
}
