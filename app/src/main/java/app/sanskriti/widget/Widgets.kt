package app.sanskriti.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.*
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.*
import androidx.glance.action.*
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.*
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import app.sanskriti.*
import app.sanskriti.R
import app.sanskriti.data.*
import app.sanskriti.ui.TextRow
import app.sanskriti.ui.comingDays
import kotlinx.coroutines.*
import java.time.LocalDate

private const val INK = 0xFF17110A.toInt(); private const val BG = 0xFF121014.toInt(); private const val CARD = 0xFF211E25.toInt(); private const val FG = 0xFFFFF7EA.toInt(); private const val MUT = 0xFFB3ACB8.toInt(); private const val SAFF = 0xFFFFA23F.toInt()
private fun k(c: Int) = ColorProvider(androidx.compose.ui.graphics.Color(c))
private fun mix(a: Int, b: Int, t: Float) = Color.rgb((Color.red(a) * (1 - t) + Color.red(b) * t).toInt(), (Color.green(a) * (1 - t) + Color.green(b) * t).toInt(), (Color.blue(a) * (1 - t) + Color.blue(b) * t).toInt())
/** the same soft candy shade as in the app */
private fun candy(c: Int): Bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).also { Canvas(it).drawRect(0f, 0f, 96f, 96f, Paint().apply { shader = LinearGradient(0f, 0f, 96f, 96f, intArrayOf(mix(c, Color.WHITE, .22f), c, mix(c, Color.BLACK, .1f)), null, Shader.TileMode.CLAMP) }) }
/** 108 beads around the count */
private fun beads(n: Int, c: Int): Bitmap = Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888).also { b -> val g = Canvas(b); val p = Paint(1); for (i in 0 until 108) { val a = -Math.PI / 2 + 2 * Math.PI * i / 108; p.color = if (i < n) c else 0xFF3A3540.toInt(); g.drawCircle((210 + 196 * Math.cos(a)).toFloat(), (210 + 196 * Math.sin(a)).toFloat(), if (i < n) 5.4f else 3.8f, p) } }

@Composable private fun W(s: String, size: Int, c: Int = FG, bold: Boolean = false, lines: Int = 1, m: GlanceModifier = GlanceModifier, center: Boolean = false) = Text(s, m, TextStyle(k(c), size.sp, if (bold) FontWeight.Bold else FontWeight.Medium, textAlign = if (center) TextAlign.Center else null), lines)
private fun open(c: Context, to: String): Action = actionStartActivity(MainActivity.link(c, to))
@Composable private fun Sym(id: Int, s: Dp) = Image(ImageProvider(id), null, GlanceModifier.size(s))
@Composable private fun Shell(bg: Int?, god: Int?, to: String, pad: Dp = 14.dp, body: @Composable () -> Unit) { val c = LocalContext.current
    Box((if (god != null) GlanceModifier.background(ImageProvider(candy(god)), ContentScale.FillBounds) else GlanceModifier.background(k(bg ?: BG))).fillMaxSize().appWidgetBackground().cornerRadius(28.dp).clickable(open(c, to)).padding(pad)) { body() } }

abstract class Base : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) { withContext(Dispatchers.Default) { Store.init(context); Library.load(context) }; provideContent { Store.rollover(); Body(LocalContext.current, Today(LocalDate.now())) } }
    @Composable abstract fun Body(c: Context, d: Today)
}
@Composable private fun Pill(c: Context, x: TextMeta, color: Int, m: GlanceModifier = GlanceModifier) = Row(m.background(k(INK)).cornerRadius(20.dp).clickable(open(c, "text/${x.id}")).padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Column(GlanceModifier.defaultWeight()) { W(kindWord(x.kind), 13, color, true); W(x.name, 17, FG, true) }; W("›", 24, color, true) }

/** आज के भगवान: the god of the day with three straight doors */
class TodayWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val s = LocalSize.current; val n = ((s.height.value - 106) / 60).toInt().coerceIn(0, d.quick.size)
    Shell(null, d.look.color, "god/${d.god}") { Column(GlanceModifier.fillMaxSize()) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Column(GlanceModifier.defaultWeight()) { W(d.line, 15, INK, true); W(godName(d.god), 26, INK, true); W(d.greeting.substringBefore(','), 15, INK) }; Sym(d.look.sym, 76.dp) }
        if (n == 0) return@Column; Spacer(GlanceModifier.defaultWeight())
        for (x in d.quick.take(n)) { Pill(c, x, d.look.color, GlanceModifier.fillMaxWidth().height(56.dp)); Spacer(GlanceModifier.height(4.dp)) }
    } } } }

/** पूरी संस्कृति: everything on one long card */
class AllWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val h = LocalSize.current.height.value; val path = Store.path.mapNotNull { Library.get(it) }; val next = comingDays(d.date.plusDays(1)).firstOrNull(); val room = ((h - 262) / 50).toInt().coerceIn(0, 6)
    Shell(BG, null, "home", 12.dp) { Column(GlanceModifier.fillMaxSize()) {
        Row(GlanceModifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) { Column(GlanceModifier.defaultWeight()) { W(dateLine(d.date), 18, FG, true); W(tithiLine(d.date), 14, SAFF, true) }; Box(GlanceModifier.size(48.dp).background(k(CARD)).cornerRadius(24.dp).clickable(open(c, "search")), Alignment.Center) { Image(ImageProvider(R.drawable.ic_search), t("खोजें", "Search"), GlanceModifier.size(24.dp)) } }
        Spacer(GlanceModifier.height(8.dp))
        Column(GlanceModifier.fillMaxWidth().background(ImageProvider(candy(d.look.color)), ContentScale.FillBounds).cornerRadius(24.dp).clickable(open(c, "god/${d.god}")).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.fillMaxWidth()) { Column(GlanceModifier.defaultWeight()) { W(d.line, 13, INK, true); W(godName(d.god), 23, INK, true) }; Sym(d.look.sym, 56.dp) }
            Spacer(GlanceModifier.height(6.dp)); Row(GlanceModifier.fillMaxWidth()) { d.quick.forEachIndexed { i, x -> if (i > 0) Spacer(GlanceModifier.width(6.dp)); Box(GlanceModifier.defaultWeight().height(44.dp).background(k(INK)).cornerRadius(18.dp).clickable(open(c, "text/${x.id}")), Alignment.Center) { W(kindWord(x.kind), 16, FG, true) } } } }
        Spacer(GlanceModifier.height(8.dp))
        if (path.isNotEmpty()) for (x in path.sortedBy { it.id in Store.done }.take(room)) Tick(c, x)
        else for (x in Library.texts.filter { it.rank == 1 && it.kind == "chalisa" }.take(room)) Tick(c, x, false)
        Spacer(GlanceModifier.defaultWeight())
        Row(GlanceModifier.fillMaxWidth()) {
            if (next != null) Row(GlanceModifier.defaultWeight().height(62.dp).background(k(CARD)).cornerRadius(22.dp).clickable(open(c, next.to)).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) { Sym(look(next.god).sym, 36.dp); Column(GlanceModifier.padding(start = 8.dp)) { W(next.name, 15, FG, true); W(inDays(next.date, d.date), 13, MUT) } }
            Spacer(GlanceModifier.width(8.dp)); Column(GlanceModifier.width(76.dp).height(62.dp).background(k(SAFF)).cornerRadius(22.dp).clickable(open(c, "jaap")), Alignment.CenterVertically, Alignment.CenterHorizontally) { Sym(R.drawable.sym_mala, 32.dp); W(t("जाप", "Jaap"), 14, INK, true) } }
    } } } }
@Composable private fun Tick(c: Context, x: TextMeta, box: Boolean = true) { val on = x.id in Store.done
    Column { Row(GlanceModifier.fillMaxWidth().height(45.dp).background(k(CARD)).cornerRadius(18.dp).clickable(open(c, "text/${x.id}")).padding(start = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) { Sym(look(x.god).sym, 30.dp); W(x.name, 17, if (on) MUT else FG, true, m = GlanceModifier.defaultWeight().padding(start = 10.dp)); if (box) Box(GlanceModifier.size(44.dp).clickable(actionRunCallback<TickAction>(actionParametersOf(ID to x.id))), Alignment.Center) { Image(ImageProvider(if (on) R.drawable.ic_on else R.drawable.ic_off), t("पढ़ लिया", "Done"), GlanceModifier.size(26.dp)) } }; Spacer(GlanceModifier.height(5.dp)) } }

/** मेरा नित्य पाठ */
class PathWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val h = LocalSize.current.height.value; val path = Store.path.mapNotNull { Library.get(it) }; val left = path.count { it.id !in Store.done }
    Shell(BG, null, "mine", 12.dp) { Column(GlanceModifier.fillMaxSize()) { Row(GlanceModifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp)) { W(t("मेरा नित्य पाठ", "My daily path"), 18, FG, true, m = GlanceModifier.defaultWeight()); W(if (path.isEmpty()) "" else if (left == 0) t("पूरा हुआ", "Done") else t("$left बाकी", "$left left"), 15, SAFF, true) }; Spacer(GlanceModifier.height(8.dp))
        if (path.isEmpty()) Box(GlanceModifier.fillMaxSize(), Alignment.Center) { W(t("यहाँ छूकर अपना पाठ चुनिए", "Tap to choose your texts"), 17, MUT, lines = 2, center = true) } else for (x in path.sortedBy { it.id in Store.done }.take(((h - 58) / 50).toInt().coerceIn(1, 7))) Tick(c, x) } } } }

/** one prayer, chosen when the widget is placed */
class OneWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val x = Library.get(currentState<androidx.datastore.preferences.core.Preferences>()[ONE]) ?: Store.favs.firstNotNullOfOrNull { Library.get(it) } ?: Library.get("hanuman-chalisa") ?: d.quick.firstOrNull() ?: return Shell(BG, null, "home") {}
    Shell(null, look(x.god).color, "text/${x.id}") { Column(GlanceModifier.fillMaxSize()) { Sym(look(x.god).sym, (LocalSize.current.height.value * .38f).coerceIn(40f, 96f).dp); Spacer(GlanceModifier.defaultWeight()); W(kindWord(x.kind), 14, INK, true); W(x.name, if (LocalSize.current.width > 220.dp) 21 else 18, INK, true, 2) } } } }

/** आज का श्लोक */
class ShlokaWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val all = Library.texts.filter { it.kind == "shloka" && it.length < 190 && it.hasMeaning }.sortedBy { it.id }; val x = all.getOrNull((d.date.toEpochDay() % maxOf(1, all.size)).toInt()) ?: return Shell(BG, null, "home") {}; val s = Library.sections(c, x.id).firstOrNull(); val tall = LocalSize.current.height.value
    Shell(BG, null, "text/${x.id}", 16.dp) { Column(GlanceModifier.fillMaxSize()) { W(t("आज का श्लोक", "Today's shloka"), 14, look(x.god).color, true); Spacer(GlanceModifier.defaultWeight()); W(s?.lines.orEmpty().joinToString("\n"), if (x.length > 110) 16 else 18, FG, true, 4); if (tall > 150) { Spacer(GlanceModifier.height(6.dp)); W(t(s?.meaning.orEmpty(), s?.meaningEn.orEmpty()), 15, MUT, lines = ((tall - 120) / 22).toInt().coerceIn(1, 6)) }; Spacer(GlanceModifier.defaultWeight()) } } } }

/** जाप माला: every tap on the widget is a bead */
class JaapWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val s = LocalSize.current; val r = minOf(s.width.value, s.height.value) - 20
    Box(GlanceModifier.fillMaxSize().appWidgetBackground().background(k(BG)).cornerRadius(28.dp).clickable(actionRunCallback<BeadAction>()), Alignment.Center) { Image(ImageProvider(beads(Store.jaap, SAFF)), null, GlanceModifier.size(r.dp)); Column(horizontalAlignment = Alignment.CenterHorizontally) { W("${Store.jaap}", 40, FG, true); W(t("${Store.malas} माला", "${Store.malas} malas"), 15, SAFF, true) } } } }

/** अगला पर्व */
class FestivalWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val x = comingDays(d.date).firstOrNull { it.festival } ?: comingDays(d.date).firstOrNull() ?: return Shell(BG, null, "calendar") {}
    Shell(null, look(x.god).color, x.to) { Column(GlanceModifier.fillMaxSize()) { Row(GlanceModifier.fillMaxWidth()) { Column(GlanceModifier.defaultWeight()) { W("${x.date.dayOfMonth}", 34, INK, true); W(monthName(x.date), 14, INK, true) }; Sym(look(x.god).sym, 58.dp) }; Spacer(GlanceModifier.defaultWeight()); W(x.name, 18, INK, true, 2); W(inDays(x.date, d.date), 15, INK) } } } }

/** सभी भगवान */
class GodsWidget : Base() { @Composable override fun Body(c: Context, d: Today) { val s = LocalSize.current; val rows = if (s.height.value > 150) 2 else 1; val g = listOf("ganesh", "shiv", "hanuman", "krishna", "ram", "durga", "lakshmi", "vishnu")
    Shell(BG, null, "gods", 10.dp) { Column(GlanceModifier.fillMaxSize()) { for ((i, r) in g.chunked(4).take(rows).withIndex()) { if (i > 0) Spacer(GlanceModifier.height(8.dp)); Row(GlanceModifier.fillMaxWidth().defaultWeight()) { r.forEachIndexed { j, x -> if (j > 0) Spacer(GlanceModifier.width(8.dp)); Column(GlanceModifier.defaultWeight().fillMaxHeight().background(ImageProvider(candy(look(x).color)), ContentScale.FillBounds).cornerRadius(20.dp).clickable(open(c, "god/$x")), Alignment.CenterVertically, Alignment.CenterHorizontally) { Sym(look(x).sym, 46.dp); W(godName(x).removePrefix("श्री "), 13, INK, true) } } } } } } } }

/** आज की तिथि */
class DateWidget : Base() { @Composable override fun Body(c: Context, d: Today) = Shell(BG, null, "calendar", 10.dp) { Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) { Sym(d.look.sym, 44.dp); Column(GlanceModifier.defaultWeight().padding(start = 12.dp)) { W(dateLine(d.date), 18, FG, true); W(tithiLine(d.date), 15, SAFF, true) } } } }

val ONE = stringPreferencesKey("one"); private val ID = ActionParameters.Key<String>("id")
class TickAction : ActionCallback { override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) { Store.init(context); parameters[ID]?.let { Store.tick(it) }; PathWidget().updateAll(context); AllWidget().updateAll(context) } }
class BeadAction : ActionCallback { override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) { Store.init(context); val full = Store.bead(); Sound.tap(context, if (full) 400 else 18); if (full) Sound.bell(); JaapWidget().update(context, glanceId) } }

class TodayWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = TodayWidget() }
class AllWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = AllWidget() }
class PathWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = PathWidget() }
class OneWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = OneWidget() }
class ShlokaWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = ShlokaWidget() }
class JaapWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = JaapWidget() }
class FestivalWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = FestivalWidget() }
class GodsWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = GodsWidget() }
class DateWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = DateWidget() }

object Widgets {
    val all: List<Pair<GlanceAppWidget, Class<out GlanceAppWidgetReceiver>>> get() = listOf(TodayWidget() to TodayWidgetReceiver::class.java, AllWidget() to AllWidgetReceiver::class.java, PathWidget() to PathWidgetReceiver::class.java, OneWidget() to OneWidgetReceiver::class.java, ShlokaWidget() to ShlokaWidgetReceiver::class.java, JaapWidget() to JaapWidgetReceiver::class.java, FestivalWidget() to FestivalWidgetReceiver::class.java, GodsWidget() to GodsWidgetReceiver::class.java, DateWidget() to DateWidgetReceiver::class.java)
    fun refresh(c: Context) { val a = c.applicationContext; CoroutineScope(Dispatchers.Default).launch { runCatching { all.forEach { it.first.updateAll(a) } } } }
    fun refreshNow(c: Context) = runBlocking { runCatching { withTimeout(8000) { all.forEach { it.first.updateAll(c) } } }; Unit }
    /** the phone's own "add to home screen" box */
    fun pin(c: Context, r: Class<*>) { val m = c.getSystemService(AppWidgetManager::class.java); if (m.isRequestPinAppWidgetSupported) m.requestPinAppWidget(android.content.ComponentName(c, r), null, null) }
}
/** which prayer should the small widget open? */
class PickActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b); enableEdgeToEdge(); Store.init(this); Library.load(this); val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0); if (id == 0) return finish(); setResult(RESULT_CANCELED)
        val list = (Store.favs + Store.path).distinct().mapNotNull { Library.get(it) } + Library.texts.filter { it.rank <= 2 && it.kind in setOf("aarti", "chalisa", "stotra", "mantra") }
        setContent { LazyColumn(contentPadding = PaddingValues(16.dp, 60.dp, 16.dp, 60.dp)) { item { app.sanskriti.ui.T(t("कौन सा पाठ चाहिए?", "Which text?"), 28, w = 800) }; items(list.distinctBy { it.id }, { it.id }) { x -> TextRow(x) { MainScope().launch { val g = GlanceAppWidgetManager(this@PickActivity).getGlanceIdBy(id); updateAppWidgetState(this@PickActivity, g) { it[ONE] = x.id }; OneWidget().update(this@PickActivity, g); setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)); finish() } } } } } }
}
