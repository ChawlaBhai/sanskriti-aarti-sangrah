package app.sanskriti

import app.sanskriti.data.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** One colour and one symbol for every god, the same everywhere: tile, reader, widget. */
class Look(val color: Int, val sym: Int)
private fun c(v: Long) = v.toInt()
val LOOKS: Map<String, Look> = mapOf(
    "ganesh" to Look(c(0xFFFF9A3D), R.drawable.sym_modak), "shiv" to Look(c(0xFF9A88FF), R.drawable.sym_trishul), "hanuman" to Look(c(0xFFFF6B52), R.drawable.sym_gada), "krishna" to Look(c(0xFF3FCDB4), R.drawable.sym_flute),
    "ram" to Look(c(0xFF6BA6FF), R.drawable.sym_bow), "vishnu" to Look(c(0xFFFFCB45), R.drawable.sym_chakra), "lakshmi" to Look(c(0xFFFF86B6), R.drawable.sym_lotus), "saraswati" to Look(c(0xFFBC98FF), R.drawable.sym_veena),
    "durga" to Look(c(0xFFFF6A80), R.drawable.sym_sword), "surya" to Look(c(0xFFFF8C3A), R.drawable.sym_sun), "shani" to Look(c(0xFF8492FF), R.drawable.sym_saturn), "chandra" to Look(c(0xFF93A2FF), R.drawable.sym_crescent),
    "navgrah" to Look(c(0xFFFF8FBE), R.drawable.sym_planets), "tulsi" to Look(c(0xFF6FCF6A), R.drawable.sym_tulsi), "satyanarayan" to Look(c(0xFFFFCB45), R.drawable.sym_kalash), "guru" to Look(c(0xFFFFB35C), R.drawable.sym_book),
    "kali" to Look(c(0xFFFF6A80), R.drawable.sym_sword), "parvati" to Look(c(0xFFFF9CB0), R.drawable.sym_lotus), "sita" to Look(c(0xFFFFA9C9), R.drawable.sym_lotus), "radha" to Look(c(0xFFFF9AC8), R.drawable.sym_flute),
    "gayatri" to Look(c(0xFFFFB04A), R.drawable.sym_sun), "santoshi" to Look(c(0xFFFF8F7A), R.drawable.sym_kalash), "sai" to Look(c(0xFFFFA45C), R.drawable.sym_diya), "bhairav" to Look(c(0xFFA598FF), R.drawable.sym_trishul),
    "kartikeya" to Look(c(0xFF62C8F0), R.drawable.sym_bow), "dattatreya" to Look(c(0xFFFFB35C), R.drawable.sym_mala), "ganga" to Look(c(0xFF62C8F0), R.drawable.sym_kalash), "yamuna" to Look(c(0xFF6BA6FF), R.drawable.sym_kalash), "narmada" to Look(c(0xFF5FD0C0), R.drawable.sym_kalash),
    "gau" to Look(c(0xFFFFC98A), R.drawable.sym_bell), "khatu-shyam" to Look(c(0xFF6BA6FF), R.drawable.sym_bow), "jagannath" to Look(c(0xFFFFCB45), R.drawable.sym_chakra), "vitthal" to Look(c(0xFFFF9A3D), R.drawable.sym_flute), "ramdev" to Look(c(0xFFFFA45C), R.drawable.sym_bell),
    "vishwakarma" to Look(c(0xFFFFB04A), R.drawable.sym_book), "brahma" to Look(c(0xFFFFC98A), R.drawable.sym_lotus), "vaishno" to Look(c(0xFFFF7A6E), R.drawable.sym_trishul), "sheetla" to Look(c(0xFF62C8F0), R.drawable.sym_kalash), "khodiyar" to Look(c(0xFFFF8FBE), R.drawable.sym_trishul),
    "annapurna" to Look(c(0xFFFFB35C), R.drawable.sym_kalash), "narasimha" to Look(c(0xFFFFB04A), R.drawable.sym_chakra), "kuber" to Look(c(0xFFFFCB45), R.drawable.sym_coins), "yam" to Look(c(0xFF93A2FF), R.drawable.sym_diya),
    "mangal" to Look(c(0xFFFF6B52), R.drawable.sym_planets), "budh" to Look(c(0xFF6FCF6A), R.drawable.sym_planets), "brihaspati" to Look(c(0xFFFFCB45), R.drawable.sym_planets), "shukra" to Look(c(0xFFFFA9C9), R.drawable.sym_planets), "rahu" to Look(c(0xFF93A2FF), R.drawable.sym_planets), "ketu" to Look(c(0xFFFFC98A), R.drawable.sym_planets),
    "all" to Look(c(0xFFFFB35C), R.drawable.sym_om))
fun look(god: String) = LOOKS[god] ?: LOOKS.getValue("all")

class Kind(val id: String, val hi: String, val en: String, val color: Int, val sym: Int, val kinds: List<String>) { val name get() = t(hi, en); fun has(x: TextMeta) = if (id == "gita") x.gita else x.kind in kinds && !x.gita }
val SHELVES = listOf(
    Kind("aarti", "आरती", "Aarti", c(0xFFFFA23F), R.drawable.sym_diya, listOf("aarti")), Kind("chalisa", "चालीसा", "Chalisa", c(0xFFFF6B52), R.drawable.sym_gada, listOf("chalisa")),
    Kind("mantra", "मंत्र, श्लोक", "Mantras", c(0xFFFFCB45), R.drawable.sym_mala, listOf("mantra", "shloka")), Kind("stotra", "स्तोत्र", "Stotra", c(0xFF9A88FF), R.drawable.sym_shivling, listOf("stotra")),
    Kind("bhajan", "भजन", "Bhajan", c(0xFF3FCDB4), R.drawable.sym_dholak, listOf("bhajan")), Kind("puja", "पूजा विधि", "Puja Vidhi", c(0xFF6BA6FF), R.drawable.sym_kalash, listOf("puja")),
    Kind("katha", "व्रत कथा", "Vrat Katha", c(0xFFFF86B6), R.drawable.sym_book, listOf("katha")), Kind("namavali", "108 नाम", "108 Names", c(0xFFBC98FF), R.drawable.sym_bell, listOf("namavali")))
val GITA = Kind("gita", "श्रीमद्भगवद्गीता", "Bhagavad Gita", c(0xFFFFB04A), R.drawable.sym_shankh, emptyList())
fun shelf(id: String) = if (id == "gita") GITA else SHELVES.firstOrNull { it.id == id || id in it.kinds } ?: SHELVES[0]
/** short word for a text's kind */
fun kindWord(k: String) = when (k) { "mantra" -> t("मंत्र", "Mantra"); "shloka" -> t("श्लोक", "Shloka"); "namavali" -> t("नाम", "Names"); "katha" -> t("कथा", "Katha"); "puja" -> t("पूजा", "Puja"); else -> shelf(k).name }
fun godName(g: String) = Library.gods[g]?.let { t(it.name, it.nameEn) } ?: if (g == "all") t("सभी देवता", "All gods") else g.replaceFirstChar { it.uppercase() }
val TextMeta.name get() = t(title, titleEn)

val WEEK = listOf("रविवार","सोमवार","मंगलवार","बुधवार","गुरुवार","शुक्रवार","शनिवार")
private val WEEK_EN = listOf("Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday")
private val MON = listOf("जनवरी","फ़रवरी","मार्च","अप्रैल","मई","जून","जुलाई","अगस्त","सितंबर","अक्टूबर","नवंबर","दिसंबर")
private val MON_EN = listOf("January","February","March","April","May","June","July","August","September","October","November","December")
fun weekday(d: LocalDate) = t(WEEK[d.dayOfWeek.value % 7], WEEK_EN[d.dayOfWeek.value % 7])
fun monthName(d: LocalDate) = t(MON[d.monthValue - 1], MON_EN[d.monthValue - 1])
fun dateLine(d: LocalDate) = "${weekday(d)}, ${d.dayOfMonth} ${monthName(d)}"
fun tithiLine(d: LocalDate): String {
    Library.vrats.firstOrNull { it.date == d && it.kind in setOf("purnima", "amavasya", "ekadashi") }?.let { return t(it.name, it.month.let { m -> Panchang.MONTH.indexOf(m).takeIf { i -> i >= 0 }?.let { i -> Panchang.MONTH_EN[i] + " " }.orEmpty() } + it.nameEn) }
    val p = Panchang.of(d); val n = when (p.tithi) { 15 -> t("पूर्णिमा", "Purnima"); 30 -> t("अमावस्या", "Amavasya"); else -> t(Panchang.TITHI[p.inPaksha - 1], Panchang.TITHI_EN[p.inPaksha - 1]) }
    val m = (if (p.adhik) t("अधिक ", "Adhik ") else "") + t(Panchang.MONTH[p.month], Panchang.MONTH_EN[p.month])
    return if (p.tithi == 15 || p.tithi == 30) "$m $n" else "$m ${if (p.shukla) t("शुक्ल", "Shukla") else t("कृष्ण", "Krishna")} $n"
}
fun inDays(d: LocalDate, from: LocalDate = LocalDate.now()): String = when (val n = ChronoUnit.DAYS.between(from, d).toInt()) { 0 -> t("आज", "Today"); 1 -> t("कल", "Tomorrow"); else -> t("$n दिन बाद", "in $n days") }
fun clock(min: Int): String { val h = min / 60; val m = min % 60; val s = "%d:%02d".format(if (h % 12 == 0) 12 else h % 12, m); return when { h < 4 -> t("रात $s", "$s am"); h < 12 -> t("सुबह $s", "$s am"); h < 16 -> t("दोपहर $s", "$s pm"); h < 19 -> t("शाम $s", "$s pm"); else -> t("रात $s", "$s pm") } }

private val BIG = setOf("mahashivratri", "holi", "holika-dahan", "ram-navami", "hanuman-jayanti", "janmashtami", "ganesh-chaturthi", "chaitra-navratri", "sharad-navratri", "durga-ashtami", "maha-navami", "dussehra", "dhanteras", "diwali", "govardhan-puja", "vasant-panchami", "guru-purnima", "chhath-puja", "raksha-bandhan", "makar-sankranti")
/** Today at a glance: what home and every widget show. */
class Today(val date: LocalDate) {
    val day = Library.today(date)
    val festival = Library.festivals.filter { date in it.dates }.let { l -> l.firstOrNull { it.id in BIG } ?: l.firstOrNull() }
    val vrat = Library.vrats.firstOrNull { it.date == date } ?: Panchang.of(date).special?.takeIf { Library.vrats.isEmpty() || Library.vrats.last().date.isBefore(date) }?.let { Vrat(date, it.name.lowercase(), it.hi, it.en, "", "", "") }
    /** only the big days take the place of the weekday's god */
    val big = festival?.takeIf { it.id in BIG }
    val god = big?.gods?.firstOrNull { it in LOOKS } ?: day.god
    val look = look(god)
    /** "Wednesday · Dattatreya Jayanti", or just the festival on its own big day */
    val line get() = big?.let { t("आज ${it.name}", it.nameEn + " today") } ?: listOfNotNull(weekday(date), festival?.let { t(it.name, it.nameEn) } ?: vrat?.let { t(it.name, it.nameEn) }).joinToString(" · ")
    val greeting = if (big == null && day.greeting.isNotEmpty()) day.greeting else Library.gods[god]?.jaikara.orEmpty().ifEmpty { "जय श्री ${Library.gods[god]?.name.orEmpty()}" }
    val aarti = Library.best(god, "aarti"); val chalisa = Library.best(god, "chalisa"); val mantra = Library.best(god, "mantra", "shloka"); val stotra = Library.best(god, "stotra", "bhajan")
    val quick get() = listOfNotNull(aarti, chalisa, mantra, stotra).take(3)
}
