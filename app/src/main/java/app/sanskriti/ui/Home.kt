package app.sanskriti.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sanskriti.*
import app.sanskriti.R
import app.sanskriti.data.*
import java.time.LocalDate

@Composable fun App() {
    val keep = rememberSaveableStateHolder()
    Box(Modifier.fillMaxSize().background(Bg)) {
        if (!Store.ready) Welcome() else {
            AnimatedContent(Nav.now, transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) }, label = "nav") { r -> keep.SaveableStateProvider(r) { Screen(r) } }
            if (Nav.now in TABS) NavPill(Modifier.align(Alignment.BottomCenter))
        }
    }
}
private val TABS = setOf("home", "gods", "calendar", "mine")
@Composable fun Screen(r: String) {
    val id = r.substringAfter('/', "")
    when (r.substringBefore('/')) { "gods" -> Shelves(); "calendar" -> Calendar(); "mine" -> Mine(); "search" -> Search(); "settings" -> Settings(); "jaap" -> Jaap(); "widgets" -> WidgetPage(); "text" -> Reader(id); "god" -> GodPage(id); "shelf" -> ShelfPage(id); "fest" -> FestivalPage(id); else -> Home() }
}

@Composable fun NavPill(m: Modifier = Modifier) {
    val today = remember(LocalDate.now()) { Today(LocalDate.now()) }
    Box(m.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Bg.copy(alpha = .94f)))).navigationBarsPadding().padding(start = 14.dp, end = 14.dp, top = 26.dp, bottom = 10.dp)) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(38.dp)).background(Color(0xFF2B2830)).border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(38.dp)).padding(6.dp), Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
            Tab(Icons.Rounded.Home, t("घर", "Home"), "home"); Tab(Icons.Rounded.GridView, t("संग्रह", "Library"), "gods")
            Column(Modifier.weight(1.15f).tap(t("जाप", "Jaap")) { Nav.go("jaap") }.clip(RoundedCornerShape(32.dp)).background(Saffron).padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) { Sym(R.drawable.sym_mala, 34.dp); T(t("जाप", "Jaap"), 15, Ink, 700, lines = 1) }
            Tab(Icons.Rounded.CalendarMonth, t("तिथि", "Dates"), "calendar"); Tab(Icons.Rounded.Favorite, t("मेरा", "Mine"), "mine")
        }
    }
}
@Composable private fun RowScope.Tab(i: ImageVector, s: String, r: String) { val on = Nav.now == r
    Column(Modifier.weight(1f).tap(s) { Nav.tab(r) }.clip(RoundedCornerShape(32.dp)).background(if (on) Color.White else Color.Transparent).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(i, null, Modifier.size(28.dp), tint = if (on) Ink else Fg); T(s, 15, if (on) Ink else Fg, 600, lines = 1) } }

/** One question on the first day, and never again. */
@Composable fun Welcome() = Column(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Row(Modifier.fillMaxWidth(), Arrangement.End) { Chip(if (Store.english) "हिन्दी" else "English", false) { Store.english(!Store.english) } }
    Sym(R.drawable.sym_diya, 92.dp); T(t("संस्कृति", "Sanskriti"), 36, Fg, 800, lh = 1.2f); T(t("आपका अपना आरती संग्रह", "Your own aarti book"), 20, Mut, align = TextAlign.Center)
    T(t("कौन सा अक्षर साफ़ दिखता है?", "Which size is easy to read?"), 23, Fg, 700, Modifier.padding(top = 20.dp, bottom = 12.dp), align = TextAlign.Center)
    for (s in listOf(24, 30, 38)) { val on = Store.size == s
        Box(Modifier.fillMaxWidth().padding(bottom = 12.dp).tap("$s") { Store.size(s) }.clip(RoundedCornerShape(26.dp)).background(if (on) Color.White else Card).padding(vertical = 8.dp), Alignment.Center) { androidx.compose.material3.Text("ॐ जय जगदीश हरे", style = verse(s, if (on) Ink else Fg)) } }
    Big(t("शुरू करें", "Start"), m = Modifier.fillMaxWidth().padding(top = 10.dp)) { if (Store.size !in listOf(24, 30, 38)) Store.size(30); Store.ready() }
    T(t("न विज्ञापन, न इंटरनेट, न लॉगिन।", "No ads, no internet, no login."), 17, Mut, m = Modifier.padding(top = 16.dp), align = TextAlign.Center)
}

@Composable fun Home() {
    val d = Today(LocalDate.now()); val c = Color(d.look.color)
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 150.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f).padding(start = 4.dp)) { T(dateLine(d.date), 25, Fg, 700, lines = 2, lh = 1.15f); T(tithiLine(d.date), 18, Saffron, 600) }; Round(Icons.Rounded.Settings, t("सेटिंग", "Settings"), Card) { Nav.go("settings") } } }
        item { Row(Modifier.padding(top = 14.dp).fillMaxWidth().height(62.dp).tap(t("खोजें", "Search")) { Nav.go("search") }.clip(CircleShape).background(Card).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Search, null, Modifier.size(28.dp), tint = Saffron); T(t("आरती, चालीसा या भगवान का नाम", "Aarti, chalisa or a god's name"), 18, Mut, m = Modifier.padding(start = 12.dp), lines = 1) } }
        item { Hero(d) }
        val list = Store.path.mapNotNull { Library.get(it) }
        item { Path(list) }
        val rec = Store.recent.mapNotNull { Library.get(it) }.filter { it.id !in Store.path }.take(2)
        if (rec.isNotEmpty()) { item { Head(t("पिछली बार पढ़ा", "Last read")) }; items(rec, { "r" + it.id }) { x -> TextRow(x) { Nav.go("text/${x.id}") } } }
        item { Head(t("आने वाले दिन", "Coming up"), t("सभी", "All")) { Nav.tab("calendar") }; Coming(d.date) }
        item { Head(t("पूरा संग्रह", "Library")); ShelfGrid() }
        item { Head(t("भगवान", "Gods"), t("सभी", "All")) { Nav.tab("gods") }; GodGrid(MAIN_GODS) }
    }
}
val MAIN_GODS = listOf("ganesh", "shiv", "hanuman", "krishna", "ram", "durga", "lakshmi", "vishnu", "saraswati", "surya", "shani", "sai")

@Composable private fun Hero(d: Today) = Column(Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(34.dp)).background(candy(d.look.color)).padding(18.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            T(d.line, 18, Ink.copy(alpha = .82f), 600, lines = 2)
            T(godName(d.god), 34, Ink, 800, lh = 1.15f); T(d.greeting, 20, Ink, 600, lh = 1.3f)
        }
        Sym(d.look.sym, 128.dp, Modifier.tap(t("घंटी", "Bell")) { Sound.bell() })
    }
    Spacer(Modifier.height(12.dp))
    for (x in d.quick) Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).heightIn(min = 78.dp).tap(x.name) { Nav.go("text/${x.id}") }.clip(RoundedCornerShape(24.dp)).background(Ink).padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { T(kindWord(x.kind), 15, Color(d.look.color), 700); T(x.name, 21, Fg, 600, lines = 1) }; Icon(Icons.Rounded.ChevronRight, null, Modifier.size(30.dp), tint = Color(d.look.color)) }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        val fest = d.festival
        if (fest != null) Pale(t("पर्व के बारे में", "About the day"), Modifier.weight(1f)) { Nav.go("fest/${fest.id}") }
        Pale(t("सब कुछ देखें", "See everything"), Modifier.weight(1f)) { Nav.go("god/${d.god}") }
    }
}
@Composable private fun Pale(s: String, m: Modifier, f: () -> Unit) = Box(m.heightIn(min = 52.dp).tap(s, f).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = .38f)).padding(10.dp), Alignment.Center) { T(s, 18, Ink, 700, align = TextAlign.Center) }

/** the white card: your own daily reading, ticked as you go */
@Composable private fun Path(list: List<TextMeta>) = Column(Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(Color.White).padding(18.dp)) {
    val left = list.count { it.id !in Store.done }
    Row(verticalAlignment = Alignment.CenterVertically) { T(t("मेरा नित्य पाठ", "My daily path"), 23, Ink, 800, Modifier.weight(1f)); if (list.isNotEmpty()) Box(Modifier.clip(CircleShape).background(if (left == 0) Color(0xFF8FE3A5) else Color(0xFFFFD9A8)).padding(horizontal = 14.dp, vertical = 5.dp)) { T(if (left == 0) t("पूरा हुआ", "All done") else t("$left बाकी", "$left left"), 16, Ink, 700) } }
    if (list.isEmpty()) { T(t("जो रोज़ पढ़ते हैं, उसे यहाँ रख लीजिए। फिर खोजना नहीं पड़ेगा।", "Keep what you read every day here, so you never have to look for it."), 18, Color(0xFF5B5149), m = Modifier.padding(vertical = 8.dp)); Big(t("पाठ चुनें", "Choose"), Icons.Rounded.Add, Ink, Fg, Modifier.fillMaxWidth()) { Nav.tab("mine") } }
    for (x in list) { val on = x.id in Store.done
        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).tap(x.name) { Nav.go("text/${x.id}") }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) { Sym(look(x.god).sym, 40.dp); T(x.name, 20, if (on) Color(0xFF8B8178) else Ink, 600, Modifier.padding(start = 12.dp), 2) }
            Box(Modifier.size(52.dp).tap(t("पढ़ लिया", "Done")) { Store.tick(x.id) }, Alignment.Center) { Box(Modifier.size(36.dp).clip(CircleShape).background(if (on) Color(0xFF2FA85A) else Color.Transparent).border(2.5.dp, if (on) Color(0xFF2FA85A) else Color(0xFFB8AEA4), CircleShape), Alignment.Center) { if (on) Icon(Icons.Rounded.Check, null, tint = Color.White) } }
        } }
}
class Coming(val date: LocalDate, val name: String, val god: String, val to: String, val festival: Boolean = false)
fun comingDays(from: LocalDate): List<Coming> = (Library.festivals.flatMap { f -> f.dates.filter { !it.isBefore(from) }.map { Coming(it, t(f.name, f.nameEn), f.gods.firstOrNull() ?: "all", "fest/${f.id}", true) } } +
    Library.vratsFrom(from).map { v -> Coming(v.date, t(v.name, v.nameEn), when (v.kind) { "ekadashi" -> "vishnu"; "purnima" -> "chandra"; "pradosh" -> "shiv"; "sankashti" -> "ganesh"; else -> "all" }, if (v.katha.isNotEmpty()) "text/${v.katha}" else "fest/" + when (v.kind) { "purnima" -> "satyanarayan-purnima"; "sankashti" -> "sankashti-chaturthi"; else -> v.kind }) }).sortedBy { it.date }
@Composable private fun Coming(d: LocalDate) = Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(10.dp)) {
    for (x in remember(d, Store.english) { comingDays(d.plusDays(1)).take(8) }) Column(Modifier.width(168.dp).height(196.dp).tap(x.name) { Nav.go(x.to) }.clip(RoundedCornerShape(26.dp)).background(Card).padding(14.dp), Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { Column { T("${x.date.dayOfMonth}", 34, Color(look(x.god).color), 800, lh = 1f); T(monthName(x.date), 15, Mut, 600) }; Sym(look(x.god).sym, 50.dp) }
        Column { T(x.name, 19, Fg, 600, lines = 2, lh = 1.2f); T(inDays(x.date, d), 15, Mut) } }
}
@Composable fun ShelfGrid() = Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { for (r in SHELVES.chunked(2)) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { for (k in r) { val n = Library.texts.count { k.has(it) }
    Box(Modifier.weight(1f).height(142.dp).tap(k.name) { Nav.go("shelf/${k.id}") }.clip(RoundedCornerShape(28.dp)).background(candy(k.color)).padding(14.dp)) { Sym(k.sym, 66.dp, Modifier.align(Alignment.TopEnd)); Column(Modifier.align(Alignment.BottomStart)) { T(k.name, 21, Ink, 800, lines = 1); T("$n", 16, Ink.copy(alpha = .75f), 700) } } } }
    if (Library.texts.any { it.gita }) Row(Modifier.fillMaxWidth().heightIn(min = 96.dp).tap(GITA.name) { Nav.go("shelf/gita") }.clip(RoundedCornerShape(28.dp)).background(candy(GITA.color)).padding(14.dp, 8.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { T(GITA.name, 23, Ink, 800); T(t("पूरे 18 अध्याय", "All 18 chapters"), 16, Ink.copy(alpha = .8f), 700) }; Sym(GITA.sym, 78.dp) } }
@Composable fun GodGrid(ids: List<String>) = Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { for (r in ids.chunked(3)) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { for (g in r) { val l = look(g)
    Column(Modifier.weight(1f).tap(godName(g)) { Nav.go("god/$g") }, horizontalAlignment = Alignment.CenterHorizontally) { Box(Modifier.fillMaxWidth().aspectRatio(1.12f).clip(RoundedCornerShape(28.dp)).background(candy(l.color)), Alignment.Center) { Sym(l.sym, 82.dp) }; T(godName(g), 17, Fg, 600, Modifier.padding(top = 6.dp), 1, TextAlign.Center) } }; repeat(3 - r.size) { Spacer(Modifier.weight(1f)) } } }
