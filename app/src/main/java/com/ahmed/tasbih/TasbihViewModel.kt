package com.ahmed.tasbih

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.ahmed.tasbih.data.Dhikr
import com.ahmed.tasbih.data.LocalStore
import com.ahmed.tasbih.data.PresetDhikrs
import com.ahmed.tasbih.ui.SunsetTheme

enum class Screen { HOME, COUNTER }

class TasbihViewModel(app: Application) : AndroidViewModel(app) {
    private val store = LocalStore(app)
    private val vibrator: Vibrator? =
        app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    var screen by mutableStateOf(Screen.HOME)
        private set

    /** All adhkar: presets first, then the user's custom ones. */
    var dhikrs by mutableStateOf(loadDhikrs())
        private set

    var selectedId by mutableStateOf<String?>(null)
        private set

    var dailyTotal by mutableStateOf(store.dailyTotal())
        private set

    /** Selected sunset theme, persisted on-device. */
    var theme by mutableStateOf(
        runCatching { SunsetTheme.valueOf(store.theme()) }.getOrDefault(SunsetTheme.ORANGE),
    )
        private set

    fun selectTheme(t: SunsetTheme) {
        theme = t
        store.setTheme(t.name)
    }

    /** "Add dhikr" dialog open. */
    var showAddDialog by mutableStateOf(false)
        private set

    /** Custom dhikr being edited (null = no edit dialog). */
    var editingDhikr by mutableStateOf<Dhikr?>(null)
        private set

    val selectedDhikr: Dhikr?
        get() = dhikrs.firstOrNull { it.id == selectedId }

    private fun loadDhikrs(): List<Dhikr> {
        val presets = PresetDhikrs.map { it.copy(count = store.presetCount(it.id)) }
        return presets + store.loadCustomDhikrs()
    }

    private fun persist(d: Dhikr) {
        if (d.isPreset) {
            store.setPresetCount(d.id, d.count)
        } else {
            store.saveCustomDhikrs(dhikrs.filter { !it.isPreset })
        }
    }

    private fun update(d: Dhikr) {
        dhikrs = dhikrs.map { if (it.id == d.id) d else it }
        persist(d)
    }

    // ---- navigation ----

    fun openDhikr(id: String) {
        selectedId = id
        screen = Screen.COUNTER
    }

    fun backHome() {
        screen = Screen.HOME
    }

    // ---- counting ----

    /** One tap on the counter. Short haptic tick; stops at the target. */
    fun tap() {
        val d = selectedDhikr ?: return
        if (d.count >= d.target) return
        buzz()
        update(d.copy(count = d.count + 1))
        dailyTotal += 1
        store.setDailyTotal(dailyTotal)
    }

    /** Reset one dhikr's count to zero. */
    fun resetDhikr(id: String) {
        val d = dhikrs.firstOrNull { it.id == id } ?: return
        update(d.copy(count = 0))
    }

    /** Repeat the finished dhikr from zero. */
    fun repeatDhikr() {
        val d = selectedDhikr ?: return
        update(d.copy(count = 0))
    }

    /** Move to the next dhikr in the list (wraps around). */
    fun nextDhikr() {
        val current = dhikrs.indexOfFirst { it.id == selectedId }
        if (current < 0 || dhikrs.isEmpty()) return
        selectedId = dhikrs[(current + 1) % dhikrs.size].id
    }

    // ---- custom adhkar ----

    fun openAddDialog() {
        showAddDialog = true
    }

    fun closeAddDialog() {
        showAddDialog = false
    }

    fun addCustomDhikr(name: String, target: Int) {
        val clean = name.trim()
        if (clean.isBlank() || target < 1) return
        val d = Dhikr(
            id = "custom_${System.currentTimeMillis()}",
            name = clean,
            target = target.coerceIn(1, 10000),
            count = 0,
            isPreset = false,
        )
        dhikrs = dhikrs + d
        store.saveCustomDhikrs(dhikrs.filter { !it.isPreset })
        showAddDialog = false
    }

    fun openEditDialog(d: Dhikr) {
        if (!d.isPreset) editingDhikr = d
    }

    fun closeEditDialog() {
        editingDhikr = null
    }

    fun updateCustomDhikr(id: String, name: String, target: Int) {
        val d = dhikrs.firstOrNull { it.id == id && !it.isPreset } ?: return
        val clean = name.trim()
        if (clean.isBlank() || target < 1) return
        update(
            d.copy(
                name = clean,
                target = target.coerceIn(1, 10000),
                count = d.count.coerceAtMost(target),
            ),
        )
        editingDhikr = null
    }

    fun deleteCustomDhikr(id: String) {
        dhikrs = dhikrs.filterNot { it.id == id }
        store.saveCustomDhikrs(dhikrs.filter { !it.isPreset })
        if (selectedId == id) {
            selectedId = null
            screen = Screen.HOME
        }
        editingDhikr = null
    }

    // ---- haptics ----

    private fun buzz() {
        val v = vibrator ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(18)
            }
        } catch (e: Exception) {
            // Haptics are a nicety; never break counting.
        }
    }
}
