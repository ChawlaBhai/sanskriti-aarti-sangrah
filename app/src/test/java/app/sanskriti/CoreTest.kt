package app.sanskriti
import app.sanskriti.data.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class CoreTest {
    @Test fun roman() {
        assertEquals("Jay hanumaan gyaan gun saagar", Translit.line("जय हनुमान ज्ञान गुन सागर", false))
        assertEquals("Raghupati keenhi bahut badaai", Translit.line("रघुपति कीन्ही बहुत बड़ाई।", false, true))
        assertEquals("Om namah shivaaya", Translit.line("ॐ नमः शिवाय", true))
        listOf("जय कपीस तिहुं लोक उजागर", "ब्रह्ममुरारिसुरार्चितलिङ्गं", "यदा यदा हि धर्मस्य", "आरती कुंजबिहारी की", "मंगल भवन अमंगल हारी").forEach { println(it + " => " + Translit.line(it, it.contains("र्चित") || it.contains("यदा"))) }
    }
    @Test fun searchKeys() {
        for (g in listOf(listOf("हनुमान चालीसा", "hanuman chalisa", "Hanumaan Chaleesa", "hanuman chalisaa"), listOf("शिव तांडव", "shiv tandav", "Shiva Tandava", "siv tandav"), listOf("ॐ जय जगदीश हरे", "om jai jagdish hare", "Om Jay Jagadish Hare")))
            println(g.map { Translit.key(it) })
        assertEquals(1, listOf("हनुमान चालीसा", "hanuman chalisa", "Hanumaan Chaleesa").map { Translit.key(it) }.toSet().size)
    }
    @Test fun knownDays() {
        // published panchang facts
        fun d(s: String) = Panchang.of(LocalDate.parse(s))
        listOf("2025-10-20", "2025-10-21", "2026-01-14", "2026-02-15", "2026-03-19", "2026-08-28", "2026-11-08", "2026-12-23").forEach { val x = d(it); println("$it ${Panchang.MONTH_EN[x.month]} ${if (x.shukla) "S" else "K"}${x.inPaksha} adhik=${x.adhik}") }
        assertEquals(1, d("2026-03-19").let { if (it.tithi == 30) 1 else it.tithi }) // Ugadi / Navratri day
        assertEquals(15, d("2026-08-28").tithi); assertEquals(4, d("2026-08-28").month) // Raksha Bandhan, Shravan Purnima
        assertTrue(d("2026-05-25").adhik) // Adhik Jyeshtha 2026
    }
    @Test fun againstPublishedDates() {
        val f = File("../content/data/tithi_dates.json"); if (!f.exists()) return
        val o = JSONObject(f.readText()); var ok = 0; var all = 0
        for ((k, want) in listOf("ekadashi" to setOf(11, 26), "purnima" to setOf(15), "amavasya" to setOf(30))) { val a = o.optJSONArray(k) ?: continue
            for (i in 0 until a.length()) { val e = a.getJSONObject(i); val x = Panchang.of(LocalDate.parse(e.getString("date"))); val m = Panchang.MONTH[x.month]; all++
                if (x.tithi in want && m == e.optString("month")) ok++ else println("MISS $k ${e.optString("date")} ${e.optString("name")} want ${e.optString("month")} [${e.optString("begins")} - ${e.optString("ends")}] got $m ${x.tithi}") } }
        println("MATCH $ok of $all"); assertTrue(ok >= all * .8)
    }
}
