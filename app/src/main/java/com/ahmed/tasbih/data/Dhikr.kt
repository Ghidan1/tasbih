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

/**
 * The virtue / reward of each preset dhikr, shown on the golden completion
 * card. Keyed by preset id. Custom adhkar have no entry and show only
 * "تقبل الله". Texts are quoted exactly as given.
 */
val DhikrVirtues: Map<String, String> = mapOf(
    "preset_1" to "«أيعجز أحدكم أن يكسب كل يوم ألف حسنة؟ يسبح مئة تسبيحة، فيكتب له ألف حسنة، أو يحط عنه ألف خطيئة» (رواه مسلم)",
    "preset_2" to "«والحمد لله تملأ الميزان» (رواه مسلم)",
    "preset_3" to "«أحب الكلام إلى الله أربع: سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر» (رواه مسلم)",
    "preset_4" to "«أفضل الذكر: لا إله إلا الله» (رواه الترمذي)",
    "preset_5" to "«كانت له عدل عشر رقاب، وكتبت له مئة حسنة، ومحيت عنه مئة سيئة، وكانت له حرزًا من الشيطان» (متفق عليه)",
    "preset_6" to "«من قال سبحان الله وبحمده في يوم مئة مرة حُطَّت خطاياه وإن كانت مثل زبد البحر» (متفق عليه)",
    "preset_7" to "«كلمتان خفيفتان على اللسان، ثقيلتان في الميزان، حبيبتان إلى الرحمن: سبحان الله وبحمده، سبحان الله العظيم» (متفق عليه)",
    "preset_8" to "«من لزم الاستغفار جعل الله له من كل ضيق مخرجًا، ومن كل هم فرجًا، ورزقه من حيث لا يحتسب» (رواه أبو داود)",
    "preset_9" to "«لا حول ولا قوة إلا بالله كنز من كنوز الجنة» (متفق عليه)",
    "preset_10" to "«من صلى عليَّ صلاة واحدة صلى الله عليه بها عشرًا» (رواه مسلم)",
)
