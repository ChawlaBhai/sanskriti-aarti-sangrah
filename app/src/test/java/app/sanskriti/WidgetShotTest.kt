package app.sanskriti
import android.graphics.*
import android.view.View
import android.widget.FrameLayout
import androidx.compose.ui.unit.*
import androidx.glance.ExperimentalGlanceApi
import androidx.glance.appwidget.compose
import app.sanskriti.data.Library
import app.sanskriti.widget.*
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*
import java.io.File

@RunWith(RobolectricTestRunner::class) @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(sdk = [34], qualifiers = "w400dp-h800dp-xhdpi")
class WidgetShotTest {
    /** software drawing ignores rounded outlines, so clip them here */
    private fun paint(v: View, g: Canvas) { if (v.visibility != View.VISIBLE) return; g.save(); g.translate(v.left.toFloat(), v.top.toFloat())
        val o = Outline(); if (v.clipToOutline) { v.outlineProvider?.getOutline(v, o); if (o.radius > 0) g.clipPath(Path().apply { addRoundRect(0f, 0f, v.width.toFloat(), v.height.toFloat(), o.radius, o.radius, Path.Direction.CW) }) }
        if (v is android.view.ViewGroup) { v.background?.let { it.setBounds(0, 0, v.width, v.height); it.draw(g) }; for (i in 0 until v.childCount) paint(v.getChildAt(i), g) } else v.draw(g); g.restore() }
    @OptIn(ExperimentalGlanceApi::class) @Test fun widgets() {
        val a = Robolectric.buildActivity(android.app.Activity::class.java).setup().get(); Store.init(a); Library.load(a)
        Library.texts.filter { it.rank == 1 && it.length > 200 }.take(4).forEach { if (it.id !in Store.path) Store.path(it.id) }; Store.path.firstOrNull()?.let { Store.tick(it, true) }; repeat(67) { Store.bead() }
        val out = File(System.getProperty("shots") ?: "build/shots", "../wshots").apply { mkdirs() }
        val four = 364.dp; val two = 176.dp
        for ((n, w, s) in listOf(Triple("today", TodayWidget(), DpSize(four, 270.dp)), Triple("today-s", TodayWidget(), DpSize(four, 176.dp)), Triple("all", AllWidget(), DpSize(four, 470.dp)), Triple("path", PathWidget(), DpSize(four, 270.dp)), Triple("one", OneWidget(), DpSize(two, 176.dp)), Triple("shloka", ShlokaWidget(), DpSize(four, 200.dp)), Triple("jaap", JaapWidget(), DpSize(two, 176.dp)), Triple("festival", FestivalWidget(), DpSize(two, 176.dp)), Triple("gods", GodsWidget(), DpSize(four, 176.dp)), Triple("date", DateWidget(), DpSize(four, 76.dp)))) {
            val rv = runBlocking { w.compose(a, size = s) }; val dn = a.resources.displayMetrics.density; val W = (s.width.value * dn).toInt(); val H = (s.height.value * dn).toInt()
            val f = FrameLayout(a); f.addView(rv.apply(a, f)); a.setContentView(f); f.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY)); f.layout(0, 0, W, H)
            val b = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888); val g = Canvas(b); g.clipPath(Path().apply { addRoundRect(0f, 0f, W.toFloat(), H.toFloat(), 28 * dn, 28 * dn, Path.Direction.CW) }); paint(f, g); File(out, "$n.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
