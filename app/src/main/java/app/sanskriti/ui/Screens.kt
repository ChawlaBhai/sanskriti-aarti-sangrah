package app.sanskriti.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import app.sanskriti.*
import app.sanskriti.R
import app.sanskriti.data.*
import app.sanskriti.widget.*
import kotlinx.coroutines.*
import java.time.LocalDate

private val pad = PaddingValues(16.dp, 4.dp, 16.dp, 150.dp)

@Composable fun Shelves() = LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = pad) {
    item { T(t("पूरा संग्रह", "Library"), 32, Fg, 800, Modifier.padding(4.dp, 10.dp, 4.dp, 14.dp)); ShelfGrid() }
    item { Head(t("भगवान के नाम से", "By god")); GodGrid(remember { val have = Library.texts.flatMapTo(HashSet()) { it.gods }; MAIN_GODS.filter { it in have } + LOOKS.keys.filter { it in have && it !in MAIN_GODS && it != "all" && Library.of(it).isNotEmpty() } }) }
}
@Composable fun ShelfPage(id: String) { val k = shelf(id); val all = remember(id) { Library.texts.filter { k.has(it) }.let { l -> if (id == "gita") l.sortedBy { it.id } else l } }; var g by rememberSaveable { mutableStateOf("") }
    val gods = remember(all) { all.groupingBy { it.god }.eachCount().entries.sortedByDescending { it.value }.map { it.key }.filter { it != "all" } }; val list = if (g.isEmpty()) all else all.filter { g in it.gods }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = pad) {
        item { Banner(k.name, t("${all.size} पाठ", "${all.size} texts"), k.color, k.sym) }
        item { Row(Modifier.padding(vertical = 14.dp).horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) { Chip(t("सभी", "All"), g.isEmpty(), Color(k.color)) { g = "" }; for (x in gods) Chip(godName(x), g == x, Color(k.color)) { g = if (g == x) "" else x } } }
        items(list, { it.id }) { x -> TextRow(x) { Nav.go("text/${x.id}") } }
    } }
@Composable private fun Banner(title: String, sub: String, color: Int, sym: Int, big: Boolean = false) = Column(Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(34.dp)).background(candy(color)).padding(16.dp)) {
    Round(Icons.AutoMirrored.Rounded.ArrowBack, t("वापस", "Back"), Ink, Fg) { Nav.back() }
    Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { T(title, 33, Ink, 800, lh = 1.15f); if (sub.isNotEmpty()) T(sub, 19, Ink.copy(alpha = .8f), 600) }; Sym(sym, if (big) 132.dp else 112.dp) } }

@Composable fun GodPage(id: String) { val g = Library.gods[id]; val l = look(id); val all = remember(id) { Library.of(id) }; val c = Color(l.color)
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = pad) {
        item { Banner(godName(id), g?.jaikara.orEmpty(), l.color, l.sym, true) }
        if (g != null) item { Column(Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Card).padding(18.dp)) {
            if (g.mantra.isNotEmpty()) { Text(g.mantra, style = verse(27, c, 700)); Spacer(Modifier.height(10.dp)) }
            T(t(g.about, g.aboutEn), 19, Fg, lh = 1.45f)
            val day = Library.today(); if (day.god == id && !Store.english) { T("आज ${weekday(LocalDate.now())}", 18, c, 700, Modifier.padding(top = 12.dp)); T(day.why, 18, Fg, lh = 1.45f); if (day.offer.isNotEmpty()) T("चढ़ाएँ: ${day.offer}", 18, Fg, m = Modifier.padding(top = 4.dp), lh = 1.45f) }
            for ((a, b) in listOf(t("भोग", "Bhog") to g.bhog, t("फूल", "Flower") to g.flower, t("वाहन", "Vahan") to g.vahan)) if (b.isNotEmpty()) Row(Modifier.padding(top = 8.dp)) { T(a, 18, c, 700, Modifier.width(76.dp)); T(b, 18, Fg, m = Modifier.weight(1f)) }
        } }
        for (k in SHELVES) { val x = all.filter { k.has(it) }; if (x.isEmpty()) continue; item { Head(k.name) }; items(x, { it.id }) { y -> TextRow(y, god = y.god != id) { Nav.go("text/${y.id}") } } }
    } }

@Composable fun Calendar() { val now = LocalDate.now(); var w by rememberSaveable { mutableStateOf("") }
    val all = remember(now, Store.english) { comingDays(now) }
    val list = all.filter { when (w) { "" -> true; "fest" -> it.festival; else -> !it.festival } }.take(120)
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = pad) {
        item { T(t("तिथि और त्योहार", "Dates & festivals"), 32, Fg, 800, Modifier.padding(4.dp, 10.dp, 4.dp, 12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color.White).padding(18.dp)) { T(t("आज", "Today"), 17, Color(0xFF7A6B5C), 700); T(dateLine(now), 26, Ink, 800, lh = 1.2f); T(tithiLine(now), 20, Color(0xFF9A4B00), 700); T(t("सूर्योदय के समय की तिथि, नई दिल्ली", "Tithi at sunrise, New Delhi"), 15, Color(0xFF7A6B5C)) }
            Row(Modifier.padding(top = 14.dp).horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) { for ((k, s) in listOf("" to t("सभी", "All"), "fest" to t("त्योहार", "Festivals"), "vrat" to t("एकादशी, पूर्णिमा, व्रत", "Ekadashi, Purnima, Vrat"))) Chip(s, w == k) { w = k } } }
        var last = 0; for ((i, x) in list.withIndex()) { val m = x.date.year * 12 + x.date.monthValue; if (m != last) { last = m; item { Head("${monthName(x.date)} ${x.date.year}") } }
            item(key = "$i${x.to}${x.date}") { Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).heightIn(min = 80.dp).tap(x.name) { Nav.go(x.to) }.clip(RoundedCornerShape(24.dp)).background(Card).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.width(66.dp), horizontalAlignment = Alignment.CenterHorizontally) { T("${x.date.dayOfMonth}", 30, Color(look(x.god).color), 800, lh = 1f); T(weekday(x.date).removeSuffix("वार").take(if (Store.english) 3 else 9), 15, Mut, 600, lines = 1) }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { T(x.name, 20, Fg, 600, lines = 2, lh = 1.25f); T(inDays(x.date, now), 16, Mut) }; Sym(look(x.god).sym, 46.dp) } } }
    } }
@Composable fun FestivalPage(id: String) { val f = Library.festivals.firstOrNull { id in it.ids } ?: return; val g = f.gods.firstOrNull() ?: "all"; val l = look(g); val d = f.next(LocalDate.now())
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = pad) {
        item { Banner(t(f.name, f.nameEn), d?.let { dateLine(it) + " · " + inDays(it) }.orEmpty(), l.color, l.sym) }
        item { T(t(f.about, f.aboutEn), 21, Fg, m = Modifier.padding(4.dp, 18.dp), lh = 1.5f) }
        val own = listOfNotNull(Library.get(f.katha), Library.get(f.puja)) + Library.texts.filter { it.festivals.any { z -> z in f.ids } && it.id != f.katha && it.id != f.puja }; val more = f.gods.flatMap { x -> Library.of(x, "aarti").take(2) + Library.of(x, "chalisa").take(1) }.filter { it !in own }.distinct()
        items((own + more).distinctBy { it.id }, { it.id }) { x -> TextRow(x) { Nav.go("text/${x.id}") } }
    } }

@Composable fun Mine() { var pick by rememberSaveable { mutableStateOf(false) }
    val ideas = remember { listOf("ganesh", "hanuman", "shiv", "vishnu", "durga", "lakshmi", "ram", "krishna").flatMap { g -> listOfNotNull(Library.best(g, "aarti"), Library.best(g, "chalisa")) }.sortedBy { it.rank }.distinctBy { it.id } }
    val path = Store.path.mapNotNull { Library.get(it) }; val fav = Store.favs.mapNotNull { Library.get(it) }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = pad) {
        item { T(t("मेरा", "Mine"), 32, Fg, 800, Modifier.padding(4.dp, 10.dp, 4.dp, 0.dp)); Head(t("नित्य पाठ", "Daily path"), if (path.isEmpty()) null else if (pick) t("हो गया", "Done") else t("बदलें", "Change")) { pick = !pick } }
        if (path.isEmpty()) item { T(t("जो रोज़ पढ़ते हैं, उसके आगे + दबाइए। वह पहले पन्ने पर रहेगा।", "Tap + on what you read daily. It will stay on the first page."), 18, Mut, m = Modifier.padding(4.dp, 0.dp, 4.dp, 14.dp)) }
        items(path, { "p" + it.id }) { x -> TextRow(x, tail = if (pick) ({ Round(Icons.Rounded.Remove, t("हटाएँ", "Remove")) { Store.path(x.id) } }) else null) { Nav.go("text/${x.id}") } }
        if (path.isEmpty() || pick) items(ideas.filter { it !in path }, { "i" + it.id }) { x -> TextRow(x, tail = { Round(Icons.Rounded.Add, t("जोड़ें", "Add"), Saffron, Ink) { Store.path(x.id); pick = true } }) { Nav.go("text/${x.id}") } }
        item { Head(t("मनपसंद", "Favourites")) }
        if (fav.isEmpty()) item { T(t("किसी भी पाठ में ♥ दबाइए, वह यहाँ आ जाएगा।", "Tap ♥ in any text and it will appear here."), 18, Mut, m = Modifier.padding(start = 4.dp)) }
        items(fav, { "f" + it.id }) { x -> TextRow(x) { Nav.go("text/${x.id}") } }
    } }

@Composable fun Search() { val c = LocalContext.current; var q by rememberSaveable { mutableStateOf("") }; var hits by remember { mutableStateOf<List<Library.Hit>>(emptyList()) }; val fr = remember { FocusRequester() }
    LaunchedEffect(q) { delay(120); hits = withContext(Dispatchers.Default) { Library.search(c, q) } }
    LaunchedEffect(Unit) { if (q.isEmpty()) runCatching { fr.requestFocus() } }
    val mic = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r -> if (r.resultCode == Activity.RESULT_OK) r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { q = it } }
    val speak = remember { Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN").putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM) }; val canSpeak = remember { speak.resolveActivity(c.packageManager) != null }
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().padding(horizontal = 16.dp)) {
        Row(Modifier.padding(vertical = 10.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) { Round(Icons.AutoMirrored.Rounded.ArrowBack, t("वापस", "Back")) { Nav.back() }
            Box(Modifier.weight(1f).height(60.dp).clip(CircleShape).background(Color.White).padding(horizontal = 20.dp), Alignment.CenterStart) { if (q.isEmpty()) T(t("जैसे: हनुमान चालीसा", "e.g. hanuman chalisa"), 19, Color(0xFF7A7068), lines = 1); BasicTextField(q, { q = it }, Modifier.fillMaxWidth().focusRequester(fr), singleLine = true, textStyle = TextStyle(Ink, 21.sp, androidx.compose.ui.text.font.FontWeight(600), fontFamily = Anek), cursorBrush = SolidColor(Ink), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)) }
            if (q.isNotEmpty()) Round(Icons.Rounded.Close, t("मिटाएँ", "Clear")) { q = "" } else if (canSpeak) Round(Icons.Rounded.Mic, t("बोलकर खोजें", "Speak"), Saffron, Ink) { runCatching { mic.launch(speak) } } }
        LazyColumn(contentPadding = PaddingValues(top = 6.dp, bottom = 40.dp)) {
            if (q.isBlank()) { item { T(t("हिन्दी या English, दोनों में लिख सकते हैं", "Type in Hindi or English"), 18, Mut, m = Modifier.padding(4.dp, 4.dp, 4.dp, 14.dp)) }; items(Library.texts.take(16), { it.id }) { x -> TextRow(x) { Nav.go("text/${x.id}") } } }
            else if (hits.isEmpty()) item { Column(Modifier.fillMaxWidth().padding(top = 50.dp), horizontalAlignment = Alignment.CenterHorizontally) { Sym(R.drawable.sym_book, 110.dp); T(t("यह नहीं मिला। भगवान का नाम लिखकर देखिए।", "Not found. Try the god's name."), 20, Mut, align = TextAlign.Center) } }
            else items(hits, { it.t.id }) { h -> TextRow(h.t, h.line) { Nav.go("text/${h.t.id}") } } }
    } }

@Composable fun Jaap() { val c = LocalContext.current; val all = remember { (Library.texts.filter { it.jaap > 0 } + Library.texts.filter { it.kind == "mantra" && it.length < 160 }).distinctBy { it.id } }; val x = Library.get(Store.mantra) ?: Today(LocalDate.now()).mantra?.takeIf { it.length < 160 } ?: all.firstOrNull(); var pick by rememberSaveable { mutableStateOf(false) }
    if (pick) return LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = pad) { item { Top(t("मंत्र चुनें", "Choose a mantra"), { pick = false }) }; items(all, { it.id }) { y -> TextRow(y, y.about.takeIf { it.isNotEmpty() && !Store.english }) { Store.mantra(y.id); pick = false } } }
    val l = look(x?.god ?: "all"); val k = Color(l.color); val lines = x?.let { Library.sections(c, it.id).firstOrNull()?.lines }.orEmpty().joinToString("\n").ifEmpty { "ॐ" }
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Top(t("जाप", "Jaap"), { Nav.back() }) { Chip(t("मंत्र बदलें", "Change"), false) { pick = true } }
        Column(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(34.dp)).background(Card).tap(t("एक मनका", "One bead")) { Sound.tap(c); if (Store.bead()) { Sound.bell(); Sound.tap(c, 400) } }.padding(18.dp), Arrangement.SpaceEvenly, Alignment.CenterHorizontally) {
            Column(Modifier.heightIn(max = 210.dp).verticalScroll(rememberScrollState())) { Text(lines, Modifier.fillMaxWidth(), style = verse(if (lines.length > 60) 25 else 32, k, 700).copy(textAlign = TextAlign.Center)) }
            Box(contentAlignment = Alignment.Center) { val n = Store.jaap
                Canvas(Modifier.size(286.dp)) { val r = size.minDimension / 2 - 10.dp.toPx(); for (i in 0 until 108) { val a = -Math.PI / 2 + 2 * Math.PI * i / 108; val on = i < n; drawCircle(if (on) k else Color(0xFF3A3540), if (i == n) 6.5.dp.toPx() else if (on) 4.6.dp.toPx() else 3.4.dp.toPx(), center.copy(center.x + (r * Math.cos(a)).toFloat(), center.y + (r * Math.sin(a)).toFloat())) } }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { T("$n", 88, Fg, 800, lh = 1f); T(t("108 में से", "of 108"), 19, Mut, 600) } }
            T(t("कहीं भी छूएँ", "Tap anywhere"), 20, Mut, 600)
        }
        Row(Modifier.padding(vertical = 14.dp), Arrangement.spacedBy(10.dp)) { Box(Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(22.dp)).background(Color.White), Alignment.Center) { T(t("आज ${Store.malas} माला", "${Store.malas} malas today"), 21, Ink, 800) }; Big(t("फिर से", "Reset"), Icons.Rounded.Refresh, Card2, Fg) { Store.resetJaap() } }
    } }

@Composable fun Settings() { val c = LocalContext.current; val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun set(m: Int = Store.morning, e: Int = Store.evening) { Store.remind(m, e); Remind.schedule(c); if ((m >= 0 || e >= 0) && Build.VERSION.SDK_INT >= 33) runCatching { ask.launch(Manifest.permission.POST_NOTIFICATIONS) } }
    Column(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Top(t("सेटिंग", "Settings"), { Nav.back() })
        Panel { T(t("अक्षर का आकार", "Text size"), 20, Fg, 700); Text("ॐ जय जगदीश हरे", Modifier.padding(vertical = 10.dp), style = verse(Store.size, Saffron, 700)); Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Big(t("छोटा", "Smaller"), Icons.Rounded.Remove, Card2, Fg, Modifier.weight(1f)) { Store.size(Store.size - 2) }; Big(t("बड़ा", "Bigger"), Icons.Rounded.Add, m = Modifier.weight(1f)) { Store.size(Store.size + 2) } } }
        Panel { T(t("भाषा", "Language"), 20, Fg, 700, Modifier.padding(bottom = 10.dp)); Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Chip("हिन्दी", !Store.english) { Store.english(false) }; Chip("English", Store.english) { Store.english(true) } } }
        Panel { Switchy(t("अर्थ दिखाएँ", "Show meaning"), t("जहाँ अर्थ लिखा है", "Where we have one"), Store.meaning) { Store.meaning(it) }; Switchy(t("अंग्रेज़ी अक्षरों में भी", "Roman letters too"), "Jay hanumaan gyaan gun saagar", Store.roman) { Store.roman(it) }; Switchy(t("सफ़ेद पन्ना", "White page"), t("किताब जैसा", "Like a book"), Store.paper) { Store.paper(it) } }
        Panel { Alarm(t("सुबह की याद", "Morning reminder"), Store.morning, 6 * 60, 3 * 60, 11 * 60 + 30) { set(m = it) }; Spacer(Modifier.height(8.dp)); Alarm(t("शाम की याद", "Evening reminder"), Store.evening, 18 * 60 + 30, 15 * 60, 22 * 60) { set(e = it) } }
        Big(t("होम स्क्रीन पर लगाएँ", "Put on home screen"), Icons.Rounded.Widgets, Color.White, Ink, Modifier.fillMaxWidth().padding(bottom = 12.dp)) { Nav.go("widgets") }
        Panel { T(t("आभार", "Credits"), 20, Fg, 700); T(t("सुन्दरकाण्ड का पाठ DharmicData से (ODbL 1.0)। अक्षर: Noto Serif Devanagari और Anek Devanagari (SIL OFL)।", "Sundarkand text from DharmicData (ODbL 1.0). Fonts: Noto Serif Devanagari and Anek Devanagari (SIL OFL)."), 16, Mut, m = Modifier.padding(top = 6.dp)) }
        T(t("संस्कृति में न विज्ञापन है, न इंटरनेट, न लॉगिन। जो भी आप पढ़ते हैं, वह इसी फ़ोन में रहता है।", "Sanskriti has no ads, no internet and no login. What you read stays on this phone."), 17, Mut, m = Modifier.padding(8.dp, 16.dp), lh = 1.45f)
    } }
@Composable private fun Panel(f: @Composable ColumnScope.() -> Unit) = Column(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(28.dp)).background(Card).padding(18.dp), content = f)
@Composable private fun Alarm(s: String, v: Int, def: Int, lo: Int, hi: Int, set: (Int) -> Unit) { Switchy(s, if (v >= 0) "" else t("बंद है", "Off"), v >= 0) { set(if (it) def else -1) }
    if (v >= 0) Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Round(Icons.Rounded.Remove, t("पहले", "Earlier")) { set((v - 15).coerceAtLeast(lo)) }; T(clock(v), 26, Saffron, 800); Round(Icons.Rounded.Add, t("बाद में", "Later")) { set((v + 15).coerceAtMost(hi)) } } }

class WidgetInfo(val hi: String, val en: String, val pic: Int, val cls: Class<*>)
@Composable fun WidgetPage() { val c = LocalContext.current
    val list = remember { listOf(WidgetInfo("पूरी संस्कृति", "Everything", R.drawable.w_all, AllWidgetReceiver::class.java), WidgetInfo("आज के भगवान", "God of the day", R.drawable.w_today, TodayWidgetReceiver::class.java), WidgetInfo("मेरा नित्य पाठ", "My daily path", R.drawable.w_path, PathWidgetReceiver::class.java), WidgetInfo("मेरा एक पाठ", "One prayer", R.drawable.w_one, OneWidgetReceiver::class.java), WidgetInfo("आज का श्लोक", "Shloka of the day", R.drawable.w_shloka, ShlokaWidgetReceiver::class.java), WidgetInfo("सभी भगवान", "All gods", R.drawable.w_gods, GodsWidgetReceiver::class.java), WidgetInfo("जाप माला", "Jaap mala", R.drawable.w_jaap, JaapWidgetReceiver::class.java), WidgetInfo("अगला पर्व", "Next festival", R.drawable.w_festival, FestivalWidgetReceiver::class.java), WidgetInfo("आज की तिथि", "Today's date", R.drawable.w_date, DateWidgetReceiver::class.java)) }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 60.dp)) {
        item { Top(t("होम स्क्रीन पर लगाएँ", "Home screen widgets"), { Nav.back() }) }
        items(list) { w -> Column(Modifier.fillMaxWidth().padding(bottom = 14.dp).clip(RoundedCornerShape(30.dp)).background(Card).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(androidx.compose.ui.res.painterResource(w.pic), null, Modifier.heightIn(max = 250.dp)); T(t(w.hi, w.en), 22, Fg, 700, Modifier.padding(top = 12.dp)); Big(t("लगाएँ", "Add"), Icons.Rounded.Add, m = Modifier.fillMaxWidth().padding(top = 8.dp)) { Widgets.pin(c, w.cls) } } }
    } }
