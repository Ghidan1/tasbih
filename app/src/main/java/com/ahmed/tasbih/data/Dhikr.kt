package com.ahmed.tasbih.data

/** One dhikr entry: a preset (built-in) or a custom one the user added. */
data class Dhikr(
    val id: String,
    val name: String,
    val target: Int,
    val count: Int = 0,
    val isPreset: Boolean = true,
)

/** Built-in adhkar with their usual targets. */
val PresetDhikrs: List<Dhikr> = listOf(
    Dhikr(id = "preset_1", name = "سبحان الله", target = 33),
    Dhikr(id = "preset_2", name = "الحمد لله", target = 33),
    Dhikr(id = "preset_3", name = "الله أكبر", target = 33),
    Dhikr(id = "preset_4", name = "لا إله إلا الله", target = 100),
    Dhikr(
        id = "preset_5",
        name = "لا إله إلا الله وحده لا شريك له له الملك وله الحمد وهو على كل شيء قدير",
        target = 100,
    ),
    Dhikr(id = "preset_6", name = "سبحان الله وبحمده", target = 100),
    Dhikr(id = "preset_7", name = "سبحان الله وبحمده سبحان الله العظيم", target = 100),
    Dhikr(id = "preset_8", name = "أستغفر الله", target = 100),
    Dhikr(id = "preset_9", name = "لا حول ولا قوة إلا بالله", target = 100),
    Dhikr(id = "preset_10", name = "اللهم صل وسلم على نبينا محمد", target = 100),
)
