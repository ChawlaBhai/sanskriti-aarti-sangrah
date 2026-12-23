package app.sanskriti.data

import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.*

/** The Hindu calendar, worked out on the phone. Drik (true positions), Lahiri ayanamsa, sunrise at New Delhi. */
object Panchang {
    class Day(val date: LocalDate, /** 1..30, 1..15 shukla, 16..30 krishna */ val tithi: Int, /** 0 Chaitra.. 11 Phalgun, purnimant (North India) */ val month: Int, val adhik: Boolean) {
        val shukla get() = tithi <= 15
        val inPaksha get() = if (tithi <= 15) tithi else tithi - 15
        val special: Special? get() = when { tithi == 15 -> Special.PURNIMA; tithi == 30 -> Special.AMAVASYA; inPaksha == 11 -> Special.EKADASHI; else -> null }
    }
    enum class Special(val hi: String, val en: String) { EKADASHI("एकादशी", "Ekadashi"), PURNIMA("पूर्णिमा", "Purnima"), AMAVASYA("अमावस्या", "Amavasya") }

    val TITHI = listOf("प्रतिपदा","द्वितीया","तृतीया","चतुर्थी","पंचमी","षष्ठी","सप्तमी","अष्टमी","नवमी","दशमी","एकादशी","द्वादशी","त्रयोदशी","चतुर्दशी")
    val TITHI_EN = listOf("Pratipada","Dwitiya","Tritiya","Chaturthi","Panchami","Shashthi","Saptami","Ashtami","Navami","Dashami","Ekadashi","Dwadashi","Trayodashi","Chaturdashi")
    val MONTH = listOf("चैत्र","वैशाख","ज्येष्ठ","आषाढ़","श्रावण","भाद्रपद","आश्विन","कार्तिक","मार्गशीर्ष","पौष","माघ","फाल्गुन")
    val MONTH_EN = listOf("Chaitra","Vaishakh","Jyeshtha","Ashadh","Shravan","Bhadrapad","Ashwin","Kartik","Margashirsha","Paush","Magh","Phalgun")

    private const val LAT = 28.6139; private const val LON = 77.2090
    private fun rad(d: Double) = Math.toRadians(d)
    private fun norm(d: Double) = ((d % 360) + 360) % 360
    private fun jd(d: LocalDate) = d.atStartOfDay().toEpochSecond(ZoneOffset.UTC) / 86400.0 + 2440587.5
    /** UT to dynamical time, about 70 s these years */
    private fun century(jd: Double) = (jd + 70.0 / 86400 - 2451545.0) / 36525

    fun sun(jd: Double): Double {
        val t = century(jd); val m = rad(357.52911 + 35999.05029 * t - .0001537 * t * t)
        val c = (1.914602 - .004817 * t) * sin(m) + (.019993 - .000101 * t) * sin(2 * m) + .000289 * sin(3 * m)
        return norm(280.46646 + 36000.76983 * t + .0003032 * t * t + c - .00569)
    }
    // D, M, M', F, coefficient (1e-6 degrees): the largest terms of Meeus table 47.A
    private val MOON = arrayOf(
        intArrayOf(0,0,1,0,6288774), intArrayOf(2,0,-1,0,1274027), intArrayOf(2,0,0,0,658314), intArrayOf(0,0,2,0,213618), intArrayOf(0,1,0,0,-185116),
        intArrayOf(0,0,0,2,-114332), intArrayOf(2,0,-2,0,58793), intArrayOf(2,-1,-1,0,57066), intArrayOf(2,0,1,0,53322), intArrayOf(2,-1,0,0,45758),
        intArrayOf(0,1,-1,0,-40923), intArrayOf(1,0,0,0,-34720), intArrayOf(0,1,1,0,-30383), intArrayOf(2,0,0,-2,15327), intArrayOf(0,0,1,2,-12528),
        intArrayOf(0,0,1,-2,10980), intArrayOf(4,0,-1,0,10675), intArrayOf(0,0,3,0,10034), intArrayOf(4,0,-2,0,8548), intArrayOf(2,1,-1,0,-7888),
        intArrayOf(2,1,0,0,-6766), intArrayOf(1,0,-1,0,-5163), intArrayOf(1,1,0,0,4987), intArrayOf(2,-1,1,0,4036), intArrayOf(2,0,2,0,3994),
        intArrayOf(4,0,0,0,3861), intArrayOf(2,0,-3,0,3665), intArrayOf(0,1,-2,0,-2689), intArrayOf(2,0,-1,2,-2602), intArrayOf(2,-1,-2,0,2390),
        intArrayOf(1,0,1,0,-2348), intArrayOf(2,-2,0,0,2236), intArrayOf(0,1,2,0,-2120), intArrayOf(0,2,0,0,-2069), intArrayOf(2,-2,-1,0,2048),
        intArrayOf(2,0,1,-2,-1773), intArrayOf(2,0,0,2,-1595), intArrayOf(4,-1,-1,0,1215), intArrayOf(0,0,2,2,-1110), intArrayOf(3,0,-1,0,-892))
    fun moon(jd: Double): Double {
        val t = century(jd)
        val l = 218.3164477 + 481267.88123421 * t - .0015786 * t * t
        val d = 297.8501921 + 445267.1114034 * t - .0018819 * t * t; val m = 357.5291092 + 35999.0502909 * t
        val mp = 134.9633964 + 477198.8675055 * t + .0087414 * t * t; val f = 93.272095 + 483202.0175233 * t - .0036539 * t * t
        val e = 1 - .002516 * t; var s = 0.0
        for (k in MOON) s += k[4] * sin(rad(k[0] * d + k[1] * m + k[2] * mp + k[3] * f)) * (if (abs(k[1]) == 1) e else if (abs(k[1]) == 2) e * e else 1.0)
        s += 3958 * sin(rad(119.75 + 131.849 * t)) + 1962 * sin(rad(l - f)) + 318 * sin(rad(53.09 + 479264.29 * t))
        return norm(l + s / 1e6)
    }
    private fun ayanamsa(jd: Double) = 23.85309 + 1.396971 * century(jd)
    /** Moon ahead of Sun, 0..360 */
    fun phase(jd: Double) = norm(moon(jd) - sun(jd))

    /** Sunrise at Delhi as a UT Julian day */
    fun sunrise(date: LocalDate): Double {
        var t = jd(date) + .02
        repeat(3) {
            val l = rad(sun(t)); val eps = rad(23.4393 - .013 * century(t)); val dec = asin(sin(eps) * sin(l))
            val ra = norm(Math.toDegrees(atan2(cos(eps) * sin(l), cos(l))))
            val h = Math.toDegrees(acos((sin(rad(-.833)) - sin(rad(LAT)) * sin(dec)) / (cos(rad(LAT)) * cos(dec))))
            val gmst = norm(280.46061837 + 360.98564736629 * (t - 2451545.0)); var ha = norm(gmst + LON - ra); if (ha > 180) ha -= 360
            t += (-h - ha) / 360.98564736629
        }
        return t
    }
    /** the new moon before (dir -1) or after (dir 1) t */
    private fun newMoon(t: Double, dir: Int): Double {
        val p = phase(t); var x = if (dir < 0) t - p / 12.190749 else t + (360 - p) / 12.190749
        repeat(6) { var q = phase(x); if (q > 180) q -= 360; x -= q / 12.190749 }
        return x
    }
    private fun rashi(jd: Double) = (norm(sun(jd) - ayanamsa(jd)) / 30).toInt()

    private val cache = HashMap<LocalDate, Day>()
    @Synchronized fun of(date: LocalDate): Day = cache.getOrPut(date) {
        val t = sunrise(date); val tithi = (phase(t) / 12).toInt() + 1
        val a = newMoon(t, -1); val b = newMoon(t, 1); val ra = rashi(a); val adhik = ra == rashi(b)
        val amant = (ra + 1) % 12
        Day(date, tithi, if (tithi > 15 && !adhik) (amant + 1) % 12 else amant, adhik)
    }
    /** Days on which the vrat is usually kept: tithi at sunrise. A tithi that never touches a sunrise is kept on the day it falls. */
    fun next(from: LocalDate, what: Special, limit: Int = 40): LocalDate? {
        val want = when (what) { Special.PURNIMA -> setOf(15); Special.AMAVASYA -> setOf(30); Special.EKADASHI -> setOf(11, 26) }
        var prev = of(from.minusDays(1)).tithi
        for (i in 0..limit) {
            val d = from.plusDays(i.toLong()); val now = of(d).tithi
            if (now in want && prev != now) return d
            val skipped = prev % 30 + 1
            if (skipped != now && prev != now && skipped in want) return d.minusDays(1).takeIf { !it.isBefore(from) } ?: d
            prev = now
        }
        return null
    }
}
