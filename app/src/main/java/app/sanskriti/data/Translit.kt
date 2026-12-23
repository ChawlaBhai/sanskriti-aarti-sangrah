package app.sanskriti.data

/** Devanagari to easy Roman, the way people type Hindi on WhatsApp ("jai hanuman gyan gun sagar"). */
object Translit {
    private val C = mapOf('क' to "k",'ख' to "kh",'ग' to "g",'घ' to "gh",'ङ' to "n",'च' to "ch",'छ' to "chh",'ज' to "j",'झ' to "jh",'ञ' to "n",'ट' to "t",'ठ' to "th",'ड' to "d",'ढ' to "dh",'ण' to "n",
        'त' to "t",'थ' to "th",'द' to "d",'ध' to "dh",'न' to "n",'प' to "p",'फ' to "ph",'ब' to "b",'भ' to "bh",'म' to "m",'य' to "y",'र' to "r",'ल' to "l",'ळ' to "l",'व' to "v",'श' to "sh",'ष' to "sh",'स' to "s",'ह' to "h",
        '\u0958' to "q",'\u0959' to "kh",'\u095A' to "gh",'\u095B' to "z",'\u095C' to "d",'\u095D' to "dh",'\u095E' to "f")
    private val V = mapOf('अ' to "a",'आ' to "aa",'इ' to "i",'ई' to "ee",'उ' to "u",'ऊ' to "oo",'ऋ' to "ri",'ॠ' to "ri",'ए' to "e",'ऐ' to "ai",'ओ' to "o",'औ' to "au",'ऑ' to "o",'ऍ' to "e")
    private val M = mapOf('ा' to "aa",'ि' to "i",'ी' to "ee",'ु' to "u",'ू' to "oo",'ृ' to "ri",'ॄ' to "ri",'े' to "e",'ै' to "ai",'ो' to "o",'ौ' to "au",'ॉ' to "o",'ॅ' to "e",'ॢ' to "li")
    private val NUKTA = mapOf('क' to "q",'ख' to "kh",'ग' to "gh",'ज' to "z",'ड' to "d",'ढ' to "dh",'फ' to "f")
    private class Ak(val c: String, var v: String, val inherent: Boolean, var tail: String = "")

    /** verse: Awadhi and Braj are sung with their inner vowels, "Raghupati", not "Raghupti" */
    fun line(s: String, sanskrit: Boolean, verse: Boolean = false): String {
        val out = StringBuilder(); val w = StringBuilder()
        fun flush() { if (w.isNotEmpty()) { out.append(word(w.toString(), sanskrit, verse)); w.clear() } }
        for (ch in s) if (ch in '\u0900'..'\u0963' || ch in '\u0970'..'\u097F' || ch == '\u200d' || ch == '\u200c') w.append(ch) else {
            flush(); out.append(when (ch) { '।', '॥' -> ""; in '०'..'९' -> '0' + (ch - '०'); else -> ch })
        }
        flush(); val r = out.toString().trim()
        val i = r.indexOfFirst { it.isLetter() }; return if (i < 0) r else r.substring(0, i) + r[i].uppercaseChar() + r.substring(i + 1)
    }
    private fun word(w: String, sa: Boolean, verse: Boolean): String {
        if (w == "ॐ") return "Om"
        val a = ArrayList<Ak>(); var i = 0
        while (i < w.length) {
            val ch = w[i]
            when {
                ch in C -> {
                    var c = C[ch]!!; i++
                    if (i < w.length && w[i] == '़') { c = NUKTA[ch] ?: c; i++ }
                    if (ch == 'ज' && w.startsWith("्ञ", i)) { c = "gy"; i += 2 }
                    while (i < w.length && (w[i] == '\u200d' || w[i] == '\u200c')) i++
                    if (i < w.length && w[i] == '्') { a += Ak(c, "", false); i++ } else if (i < w.length && w[i] in M) { a += Ak(c, M[w[i]]!!, false); i++ } else a += Ak(c, "a", true)
                }
                ch in V -> { a += Ak("", V[ch]!!, false); i++ }
                ch == 'ं' || ch == 'ँ' -> { val n = w.getOrNull(i + 1); a.lastOrNull()?.let { it.tail += if (n != null && n in "पफबभम") "m" else if (sa && n == null) "m" else "n" }; i++ }
                ch == 'ः' -> { a.lastOrNull()?.let { it.tail += "h" }; i++ }
                ch == 'ॐ' -> { a += Ak("", "om", false); i++ }
                ch == 'ऽ' -> { a += Ak("'", "", false); i++ }
                else -> i++
            }
        }
        if (!sa) { // the silent "a" of Hindi: at the end of a word, and between two sounded syllables
            val n = a.size
            if (n > 1 && a[n - 1].inherent && a[n - 1].tail.isEmpty() && !(a[n - 2].v.isEmpty() && a[n - 1].c in listOf("y", "r", "v"))) a[n - 1].v = ""
            var k = if (verse) 0 else n - 2
            while (k > 0) { val x = a[k]; if (x.inherent && x.v == "a" && x.tail.isEmpty() && a[k - 1].v.isNotEmpty() && a[k + 1].v.isNotEmpty()) { x.v = ""; k-- }; k-- }
        }
        val r = a.mapIndexed { x, it -> it.c + (if (x != a.size - 1) it.v else if (it.v == "aa") "a" else if (it.v == "ee") "i" else it.v) + it.tail }.joinToString("")
        return r
    }

    /** One rough key for both scripts and most spellings, so "hanumaan chaleesa", "Hanuman Chalisa" and "हनुमान चालीसा" all match. */
    fun key(s: String): String {
        val r = (if (s.any { it in '\u0900'..'\u097F' }) line(s, false) else s).lowercase()
        return r.replace("chh", "c").replace("ch", "c").replace("sh", "s").replace("ph", "f").replace("bh", "b").replace("dh", "d").replace("gh", "g").replace("kh", "k").replace("th", "t").replace("jh", "j")
            .replace("ee", "i").replace("oo", "u").replace("aa", "a").replace("ou", "au").replace('w', 'v').replace('z', 'j').replace('y', 'i').replace('m', 'n').replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("(.)\\1+"), "$1").replace(Regex("a\\b"), "").replace(Regex(" +"), " ").trim()
    }
}
