package app.sanskriti.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class TextMeta(o: JSONObject) {
    val id: String = o.getString("id"); val kind: String = o.getString("kind"); val god: String = o.getString("god")
    val also = o.strings("also"); val title: String = o.getString("title"); val titleEn: String = o.getString("title_en"); val alt = o.strings("alt")
    val lang: String = o.optString("lang"); val author: String = o.optString("author"); val rank = o.optInt("rank", 3)
    val about: String = o.optString("about"); val aboutEn: String = o.optString("about_en"); val time: String = o.optString("when")
    val days = o.optJSONArray("days")?.let { a -> List(a.length()) { a.getInt(it) } } ?: emptyList(); val festivals = o.strings("festivals")
    val jaap = o.optInt("jaap", 0); val moment: String = o.optString("moment"); val mood: String = o.optString("mood"); val samagri = o.strings("samagri")
    val sources = o.strings("src"); val oneSource = o.optInt("one") == 1
    val sections = o.optInt("n"); val length = o.optInt("len"); val hasMeaning = o.optInt("m") == 1
    val sanskrit get() = lang == "sa"
    /** unhurried recitation */
    val gita get() = id.length == 7 && id.startsWith("gita-")
    val minutes get() = maxOf(1, Math.round(length / (if (kind == "katha") 620f else 430f)))
    val gods get() = listOf(god) + also
    val keys by lazy { (listOf(title, titleEn) + alt).map { Translit.key(it) } }
}
class Section(o: JSONObject) {
    val type: String = o.optString("type"); val label: String = o.optString("label"); val lines = o.strings("lines"); val n = o.optInt("n", 0)
    val meaning: String = o.optString("meaning"); val meaningEn: String = o.optString("meaning_en"); val title: String = o.optString("title"); val todo: String = o.optString("do"); val links = o.strings("links")
}
class God(o: JSONObject) {
    val id: String = o.getString("id"); val name: String = o.optString("name"); val nameEn: String = o.optString("name_en"); val alt = o.strings("alt")
    val about: String = o.optString("about"); val aboutEn: String = o.optString("about_en"); val mantra: String = o.optString("mantra"); val jaikara: String = o.optString("jaikara")
    val flower: String = o.optString("flower"); val bhog: String = o.optString("bhog"); val vahan: String = o.optString("vahan")
    val keys by lazy { (listOf(name, nameEn) + alt).map { Translit.key(it) } }
}
class WeekDay(val god: String, val gods: List<String>, val greeting: String, val why: String, val fast: String, val offer: String)
class Festival(val id: String, val alt: List<String>, val name: String, val nameEn: String, val dates: List<LocalDate>, val gods: List<String>, val about: String, val aboutEn: String, val puja: String, val katha: String) {
    val ids get() = alt + id
    fun next(from: LocalDate) = dates.firstOrNull { !it.isBefore(from) }
}

class Vrat(val date: LocalDate, val kind: String, val name: String, val nameEn: String, val month: String, val paksha: String, val katha: String)

fun JSONObject.strings(k: String): List<String> = when (val v = opt(k)) {
    is JSONArray -> List(v.length()) { v.optString(it) }.filter { it.isNotBlank() }
    is String -> if (v.isBlank()) emptyList() else listOf(v)
    else -> emptyList()
}

/** Everything lives inside the app. There is no internet permission. */
object Library {
    /** what almost every home reaches for first */
    private val TOP = listOf("hanuman-chalisa", "om-jai-jagdish-aarti", "ganesh-aarti", "shiv-omkara-aarti", "jai-ambe-gauri-aarti", "lakshmi-aarti", "hanuman-aarti", "kunj-bihari-aarti", "shiv-chalisa", "durga-chalisa", "gayatri-mantra", "mahamrityunjaya-mantra", "lingashtakam", "shiv-tandav-stotram", "satyanarayan-aarti", "satyanarayan-vrat-katha", "santoshi-aarti", "shani-aarti", "saraswati-aarti", "sundarkand")
    private val ORDER = listOf("ganesh", "shiv", "hanuman", "krishna", "ram", "durga", "lakshmi", "vishnu", "saraswati", "surya", "shani", "all")
    var texts: List<TextMeta> = emptyList(); private set
    var gods: Map<String, God> = emptyMap(); private set
    var days: List<WeekDay> = emptyList(); private set
    var festivals: List<Festival> = emptyList(); private set
    /** Published dates (New Delhi) while they last, then worked out by Panchang. */
    var vrats: List<Vrat> = emptyList(); private set
    private var byId: Map<String, TextMeta> = emptyMap()
    private val open = object : LinkedHashMap<String, List<Section>>(16, .75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<String, List<Section>>?) = size > 12 }
    private var body: List<Pair<String, String>>? = null

    private fun read(c: Context, f: String) = c.assets.open(f).bufferedReader().use { it.readText() }
    private fun <T> JSONArray.map(f: (JSONObject) -> T) = List(length()) { f(getJSONObject(it)) }

    @Synchronized fun load(c: Context) {
        if (texts.isNotEmpty()) return
        val t = JSONArray(read(c, "index.json")).map(::TextMeta).sortedWith(compareBy({ TOP.indexOf(it.id).let { i -> if (i < 0) 999 else i } }, { if (it.gita) 1 else it.rank }, { ORDER.indexOf(it.god).let { i -> if (i < 0) 99 else i } }, { if (it.gita) it.id else it.title }))
        byId = t.associateBy { it.id }
        gods = JSONArray(read(c, "gods.json")).map(::God).associateBy { it.id }
        val fallback = listOf("surya", "shiv", "hanuman", "ganesh", "vishnu", "lakshmi", "shani")
        val dj = JSONArray(read(c, "days.json"))
        days = List(7) { i ->
            val o = (0 until dj.length()).map { dj.getJSONObject(it) }.firstOrNull { it.optInt("day", -1) == i }
            val g = o?.strings("gods").orEmpty().ifEmpty { listOf(fallback[i]) }
            WeekDay(g[0], g, o?.optString("greeting").orEmpty(), o?.optString("why").orEmpty(), o?.strings("fast").orEmpty().joinToString(" "), o?.strings("offer").orEmpty().joinToString(", "))
        }
        festivals = JSONArray(read(c, "festivals.json")).map { o ->
            val d = o.optJSONObject("dates"); val l = d?.keys()?.asSequence()?.mapNotNull { runCatching { LocalDate.parse(d.getString(it).take(10)) }.getOrNull() }?.sorted()?.toList().orEmpty()
            Festival(o.getString("id"), o.strings("alt"), o.optString("name"), o.optString("name_en"), l, o.strings("gods"), o.optString("about"), o.optString("about_en"), o.optString("puja").takeIf { it in byId }.orEmpty(), o.optString("katha").takeIf { it in byId }.orEmpty())
        }
        val td = JSONObject(read(c, "tithi_dates.json"))
        vrats = listOf(Triple("ekadashi", "एकादशी", "Ekadashi"), Triple("purnima", "पूर्णिमा", "Purnima"), Triple("amavasya", "अमावस्या", "Amavasya"), Triple("pradosh", "प्रदोष व्रत", "Pradosh Vrat"), Triple("sankashti", "संकष्टी चतुर्थी", "Sankashti Chaturthi")).flatMap { (k, hi, en) ->
            td.optJSONArray(k)?.map { o -> val m = o.optString("month")
                Vrat(LocalDate.parse(o.getString("date")), k, o.optString("name").ifEmpty { "$m $hi" }, en, m, o.optString("paksha"), o.optString("katha").takeIf { it in byId }.orEmpty()) }.orEmpty()
        }.sortedBy { it.date }
        texts = t
    }
    fun get(id: String?) = byId[id]
    @Synchronized fun sections(c: Context, id: String): List<Section> = open.getOrPut(id) { runCatching { JSONArray(read(c, "t/$id.json")).map(::Section) }.getOrDefault(emptyList()) }
    fun of(god: String, kind: String? = null) = texts.filter { (kind == null || it.kind == kind) && it.god == god } + texts.filter { (kind == null || it.kind == kind) && god in it.also && it.god != god }
    fun best(god: String, vararg kinds: String): TextMeta? { for (k in kinds) texts.firstOrNull { it.kind == k && it.god == god }?.let { return it }; return null }
    fun today(d: LocalDate = LocalDate.now()) = days[d.dayOfWeek.value % 7]
    fun upcoming(from: LocalDate, n: Int) = festivals.mapNotNull { f -> f.next(from)?.let { it to f } }.sortedBy { it.first }.take(n)

    fun vratsFrom(from: LocalDate): List<Vrat> {
        val known = vrats.filter { !it.date.isBefore(from) }; if (known.size >= 6) return known
        val out = known.toMutableList(); val start = maxOf(from, vrats.lastOrNull()?.date?.plusDays(1) ?: from)
        for (s in Panchang.Special.entries) { var d = start; repeat(3) { val n = Panchang.next(d, s) ?: return@repeat; val p = Panchang.of(n); val m = Panchang.MONTH[p.month]
            out += Vrat(n, s.name.lowercase(), if (s == Panchang.Special.EKADASHI) "$m ${if (p.shukla) "शुक्ल" else "कृष्ण"} ${s.hi}" else "$m ${s.hi}", s.en, m, "", ""); d = n.plusDays(5) } }
        return out.sortedBy { it.date }
    }

    class Hit(val t: TextMeta, val line: String?)
    fun search(c: Context, q: String): List<Hit> {
        val k = Translit.key(q); if (k.isEmpty()) return emptyList(); val w = k.split(' ')
        val scored = texts.mapNotNull { t ->
            val g = t.gods.mapNotNull { gods[it] }
            val s = when {
                t.keys.any { it == k } -> 0; t.keys.any { it.startsWith(k) } -> 1; t.keys.any { x -> w.all { x.contains(it) } } -> 2
                w.all { p -> t.keys.any { it.contains(p) } || g.any { y -> y.keys.any { it.startsWith(p) } } || KIND_KEYS[t.kind]?.startsWith(p) == true } -> 3
                else -> return@mapNotNull null
            }
            (s * 10 + if (t.gita) 1 else t.rank) to Hit(t, null)
        }.sortedBy { it.first }.map { it.second }
        if (k.length < 4) return scored
        val have = scored.mapTo(HashSet()) { it.t.id }
        val b = body ?: read(c, "search.tsv").lines().filter { '\t' in it }.map { it.substringBefore('\t') to it.substringAfter('\t') }.also { body = it }
        val deva = q.any { it in '\u0900'..'\u097F' }
        val inside = b.asSequence().filter { it.first !in have }.mapNotNull { (id, s) ->
            val at = if (deva) s.indexOf(q.trim()) else -1
            if (deva && at < 0) return@mapNotNull null
            val t = byId[id] ?: return@mapNotNull null
            if (!deva) { val f = FIRST.getOrPut(id) { Translit.key(s.take(1600)) }; if (!f.contains(k)) return@mapNotNull null; Hit(t, null) }
            else Hit(t, s.substring(maxOf(0, s.lastIndexOf('।', at) + 1), minOf(s.length, at + 60)).trim())
        }.take(30).toList()
        return scored + inside
    }
    private val FIRST = HashMap<String, String>()
    private val KIND_KEYS = mapOf("aarti" to "arti", "chalisa" to "calis", "stotra" to "stotr", "mantra" to "nantr", "bhajan" to "bajan", "katha" to "kat", "puja" to "puj", "shloka" to "slok", "namavali" to "nan")
}
