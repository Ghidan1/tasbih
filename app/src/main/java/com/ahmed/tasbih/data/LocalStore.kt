package com.ahmed.tasbih.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * On-device persistence (SharedPreferences). No server, no network.
 * - Preset counts, keyed by preset id.
 * - Custom adhkar as a JSON array: [{id, name, target, count}].
 * - Daily total + the date it belongs to (resets automatically each new day).
 */
class LocalStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("tasbih", Context.MODE_PRIVATE)

    fun presetCount(id: String): Int = prefs.getInt("preset_count_$id", 0)

    fun setPresetCount(id: String, count: Int) {
        prefs.edit().putInt("preset_count_$id", count).apply()
    }

    fun loadCustomDhikrs(): List<Dhikr> {
        val raw = prefs.getString("custom_dhikrs", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Dhikr(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    target = o.getInt("target"),
                    count = o.getInt("count"),
                    isPreset = false,
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCustomDhikrs(list: List<Dhikr>) {
        val arr = JSONArray()
        for (d in list) {
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("name", d.name)
                    put("target", d.target)
                    put("count", d.count)
                },
            )
        }
        prefs.edit().putString("custom_dhikrs", arr.toString()).apply()
    }

    fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** Daily total; automatically resets when the day changes. */
    fun dailyTotal(): Int {
        val savedDate = prefs.getString("daily_date", "") ?: ""
        return if (savedDate == todayString()) prefs.getInt("daily_total", 0) else 0
    }

    fun setDailyTotal(total: Int) {
        prefs.edit()
            .putInt("daily_total", total)
            .putString("daily_date", todayString())
            .apply()
    }

    /** Selected sunset theme ("ORANGE" by default). */
    fun theme(): String = prefs.getString("theme", "ORANGE") ?: "ORANGE"

    fun setTheme(name: String) {
        prefs.edit().putString("theme", name).apply()
    }
}
