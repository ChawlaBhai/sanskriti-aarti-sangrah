package app.sanskriti

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import java.time.LocalDate

/** What the app remembers. Only on this phone. */
object Store {
    private lateinit var p: SharedPreferences
    var english by mutableStateOf(false); private set
    var size by mutableIntStateOf(30); private set
    var paper by mutableStateOf(false); private set
    var meaning by mutableStateOf(false); private set
    var roman by mutableStateOf(false); private set
    var speed by mutableIntStateOf(3); private set
    var favs by mutableStateOf(listOf<String>()); private set
    var path by mutableStateOf(listOf<String>()); private set
    var recent by mutableStateOf(listOf<String>()); private set
    var done by mutableStateOf(setOf<String>()); private set
    var ready by mutableStateOf(true); private set
    var mantra by mutableStateOf(""); private set
    var jaap by mutableIntStateOf(0); private set
    var malas by mutableIntStateOf(0); private set
    var morning by mutableIntStateOf(-1); private set
    var evening by mutableIntStateOf(-1); private set
    private var day = ""

    fun init(c: Context) { if (!::p.isInitialized) p = c.applicationContext.getSharedPreferences("sanskriti", Context.MODE_PRIVATE); load() }
    private fun list(k: String) = p.getString(k, "").orEmpty().split(' ').filter { it.isNotBlank() }
    private fun load() {
        english = p.getBoolean("english", false); size = p.getInt("size", 30); paper = p.getBoolean("paper", false); meaning = p.getBoolean("meaning", false); roman = p.getBoolean("roman", false); speed = p.getInt("speed", 3)
        favs = list("favs"); path = list("path"); recent = list("recent"); ready = p.getBoolean("ready", false); mantra = p.getString("mantra", "").orEmpty(); morning = p.getInt("morning", -1); evening = p.getInt("evening", -1)
        jaap = p.getInt("jaap", 0); rollover()
    }
    /** ticks and mala count start again every morning */
    fun rollover() {
        val t = LocalDate.now().toString(); if (t == day) return; day = t
        if (p.getString("day", "") != t) p.edit().putString("day", t).putString("done", "").putInt("malas", 0).putInt("jaap", 0).apply()
        done = list("done").toSet(); malas = p.getInt("malas", 0); jaap = p.getInt("jaap", 0)
    }
    private fun put(f: SharedPreferences.Editor.() -> Unit) = p.edit().apply(f).apply()
    fun english(v: Boolean) { english = v; put { putBoolean("english", v) } }
    fun size(v: Int) { size = v.coerceIn(18, 60); put { putInt("size", size) } }
    fun paper(v: Boolean) { paper = v; put { putBoolean("paper", v) } }
    fun meaning(v: Boolean) { meaning = v; put { putBoolean("meaning", v) } }
    fun roman(v: Boolean) { roman = v; put { putBoolean("roman", v) } }
    fun speed(v: Int) { speed = v.coerceIn(1, 9); put { putInt("speed", speed) } }
    fun fav(id: String) { favs = if (id in favs) favs - id else listOf(id) + favs; put { putString("favs", favs.joinToString(" ")) } }
    fun path(id: String) { path = if (id in path) path - id else path + id; put { putString("path", path.joinToString(" ")) } }
    fun opened(id: String) { recent = (listOf(id) + (recent - id)).take(12); put { putString("recent", recent.joinToString(" ")) } }
    fun tick(id: String, on: Boolean = id !in done) { rollover(); done = if (on) done + id else done - id; put { putString("done", done.joinToString(" ")) } }
    fun ready() { ready = true; put { putBoolean("ready", true) } }
    fun mantra(id: String) { mantra = id; jaap = 0; put { putString("mantra", id); putInt("jaap", 0) } }
    /** true when a mala of 108 is complete */
    fun bead(): Boolean { rollover(); jaap++; val full = jaap >= 108; if (full) { jaap = 0; malas++ }; put { putInt("jaap", jaap); putInt("malas", malas) }; return full }
    fun resetJaap() { jaap = 0; put { putInt("jaap", 0) } }
    fun remind(morningMin: Int = morning, eveningMin: Int = evening) { morning = morningMin; evening = eveningMin; put { putInt("morning", morning); putInt("evening", evening) } }
    fun place(id: String) = p.getInt("at_$id", 0)
    fun place(id: String, section: Int) = put { if (section <= 0) remove("at_$id") else putInt("at_$id", section) }
}
fun t(hi: String, en: String) = if (Store.english) en else hi
