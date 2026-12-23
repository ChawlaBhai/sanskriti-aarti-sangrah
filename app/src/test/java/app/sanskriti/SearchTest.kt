package app.sanskriti
import app.sanskriti.data.Library
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class SearchTest {
    @Test fun everydaySpellings() {
        val c = RuntimeEnvironment.getApplication(); Library.load(c); val bad = ArrayList<String>()
        for ((q, id) in listOf("hanuman chalisa" to "hanuman-chalisa", "hanumaan chaleesa" to "hanuman-chalisa", "हनुमान चालीसा" to "hanuman-chalisa", "हनुमान चालिसा" to "hanuman-chalisa", "chalisa hanuman" to "hanuman-chalisa", "bajrang baan" to "bajrang-baan", "बजरंग बाण" to "bajrang-baan",
            "om jai jagdish" to "om-jai-jagdish-aarti", "jai jagdish hare" to "om-jai-jagdish-aarti", "ॐ जय जगदीश" to "om-jai-jagdish-aarti", "ओम जय जगदीश हरे" to "om-jai-jagdish-aarti", "jai ganesh deva" to "ganesh-aarti", "ganesh aarti" to "ganesh-aarti", "ganesh arti" to "ganesh-aarti", "गणेश आरती" to "ganesh-aarti",
            "shiv tandav" to "shiv-tandav-stotram", "shiva tandava" to "shiv-tandav-stotram", "lingashtakam" to "lingashtakam", "लिंगाष्टकम" to "lingashtakam", "gayatri mantra" to "gayatri-mantra", "mahamrityunjay" to "mahamrityunjaya-mantra", "maha mrityunjaya mantra" to "mahamrityunjaya-mantra",
            "satyanarayan katha" to "satyanarayan-vrat-katha", "sunderkand" to "sundarkand", "sundar kand" to "sundarkand", "vishnu sahasranamam" to "vishnu-sahasranama", "lakshmi aarti" to "lakshmi-aarti", "laxmi aarti" to "lakshmi-aarti", "kunj bihari" to "kunj-bihari-aarti", "ambe gauri" to "jai-ambe-gauri-aarti", "durga chalisa" to "durga-chalisa",
            "gita" to "gita-01", "geeta" to "gita-01", "karwa chauth" to "karwa-chauth-puja", "vaishnav jan" to "vaishnav-jan-to-tene-kahiye", "diwali puja" to "diwali-lakshmi-puja", "shani dev aarti" to "shani-aarti", "राम रक्षा" to "ram-raksha-stotra", "भूत पिसाच निकट" to "hanuman-chalisa", "bhoot pisach nikat" to "hanuman-chalisa", "shankar aarti" to "shankar-aarti", "krishna bhajan" to "")) {
            val t0 = System.nanoTime(); val h = Library.search(c, q); val ms = (System.nanoTime() - t0) / 1000000; val i = h.indexOfFirst { it.t.id == id }
            if (id.isNotEmpty() && i !in 0..2 || h.isEmpty()) bad += "$q -> want $id at $i, got ${h.take(4).map { it.t.id }} (${ms}ms)"
        }
        println("MISSES ${bad.size}"); bad.forEach { println("MISS $it") }; assertTrue(bad.isEmpty())
    }
}
