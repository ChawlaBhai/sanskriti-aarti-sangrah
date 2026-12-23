package app.sanskriti.ui

import android.app.Activity
import android.content.Intent
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import app.sanskriti.*
import app.sanskriti.R
import app.sanskriti.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.distinctUntilChanged

/** the page itself: a book serif with room for matras above and below */
fun verse(size: Int, color: Color, w: Int = 600) = TextStyle(color = color, fontSize = size.sp, fontFamily = Serif, fontWeight = FontWeight(w), lineHeight = (size * 1.72f).sp, letterSpacing = 0.sp, lineBreak = LineBreak.Heading, lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None))

private fun label(s: Section): String = s.label.ifEmpty { when (s.type) { "doha" -> "दोहा"; "sortha" -> "सोरठा"; "chhand" -> "छंद"; else -> "" } }

@Composable fun Reader(id: String) {
    val c = LocalContext.current; val x = Library.get(id) ?: return LaunchedEffect(id) { Nav.back() }; val secs = remember(id) { Library.sections(c, id) }
    val l = look(x.god); val paper = Store.paper; val bg = if (paper) Paper else Bg; val fg = if (paper) Color(0xFF24170A) else Fg; val mut = if (paper) Color(0xFF6B5846) else Mut
    val accent = if (paper) lerp(Color(l.color), Color.Black, .5f) else Color(l.color)
    val st = rememberLazyListState(remember(id) { Store.place(id).let { if (it in 1..secs.size) it else 0 } })
    var run by remember { mutableStateOf(false) }; var more by remember { mutableStateOf(false) }; val voice = remember { Voice(c) }; val view = LocalView.current; val dens = LocalDensity.current
    DisposableEffect(id) { Store.opened(id); val w = (view.context as? Activity)?.window; w?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); onDispose { w?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); voice.close(); Store.place(id, if (st.canScrollForward) st.firstVisibleItemIndex else 0) } }
    LaunchedEffect(run, Store.speed) { if (run) { var last = withFrameNanos { it }; var carry = 0f; while (run) { val n = withFrameNanos { it }; carry += (n - last) / 1e9f * with(dens) { (5 + Store.speed * 6).dp.toPx() }; last = n; if (carry >= 1f) { val d = carry.toInt(); carry -= d; if (st.scrollBy(d.toFloat()) == 0f && !st.canScrollForward) run = false } } } }
    val scope = rememberCoroutineScope()
    DisposableEffect(st) { Nav.page = { dir -> if (voice.on) false else { scope.launch { st.animateScrollBy(dir * st.layoutInfo.viewportSize.height * .8f) }; true } }; onDispose { Nav.page = null } }
    LaunchedEffect(voice) { snapshotFlow { voice.at }.distinctUntilChanged().collect { if (it >= 0) st.animateScrollToItem(it + 1, -with(dens) { 60.dp.toPx() }.toInt()) } }
    LaunchedEffect(st) { snapshotFlow { st.canScrollForward to st.lastScrolledForward }.collect { (f, d) -> if (!f && d && id in Store.path) Store.tick(id, true) } }
    Column(Modifier.fillMaxSize().background(bg).systemBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp, 8.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) { val b = if (paper) Color(0xFFF0E2C6) else Card2
            Round(Icons.AutoMirrored.Rounded.ArrowBack, t("वापस", "Back"), b, fg) { Nav.back() }; T(x.name, 18, fg, 700, Modifier.weight(1f), 2, lh = 1.2f)
            val on = id in Store.favs; Round(if (on) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, t("मनपसंद", "Favourite"), b, if (on) Color(0xFFFF5C7A) else fg) { Store.fav(id); Sound.tap(c) }; Round(Icons.Rounded.MoreVert, t("और", "More"), b, fg) { more = !more } }
        Box(Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize(), st, PaddingValues(bottom = 60.dp)) {
                item { Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp).clip(RoundedCornerShape(32.dp)).background(candy(l.color)).padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { T(kindWord(x.kind), 17, Ink.copy(alpha = .8f), 700); T(x.name, fit(x.name, 30), Ink, 800, lh = 1.2f); if (x.author.isNotEmpty() && !Store.english) T(x.author, 17, Ink.copy(alpha = .8f), 600) }; Sym(l.sym, 104.dp, Modifier.tap(t("घंटी", "Bell")) { Sound.bell(); Sound.tap(c) }) }
                    T(t(x.about, x.aboutEn), 18, Ink, 500, Modifier.padding(top = 8.dp), lh = 1.4f); if (x.time.isNotEmpty() && !Store.english) T("कब: ${x.time}", 17, Ink.copy(alpha = .85f), 700, Modifier.padding(top = 6.dp)) }
                    if (x.samagri.isNotEmpty()) Column(Modifier.fillMaxWidth().padding(22.dp, 16.dp, 22.dp, 0.dp)) { T(t("पूजा का सामान", "What you need"), 21, accent, 800); for (s in x.samagri) Row(Modifier.padding(top = 6.dp)) { T("•", 19, accent, 800, Modifier.width(20.dp)); T(s, 19, fg) } }
                    Spacer(Modifier.height(10.dp)) }
                itemsIndexed(secs, key = { i, _ -> i }) { i, s -> Stanza(x, s, i, secs.getOrNull(i - 1), voice.at == i, fg, mut, accent, paper) }
                item { Column(Modifier.fillMaxWidth().padding(20.dp, 30.dp), horizontalAlignment = Alignment.CenterHorizontally) { Sym(R.drawable.sym_diya, 96.dp, Modifier.tap(t("घंटी", "Bell")) { Sound.bell() }); T(Library.gods[x.god]?.jaikara.orEmpty().ifEmpty { "॥ इति ॥" }, 24, accent, 800, align = TextAlign.Center)
                    if (x.sources.isNotEmpty()) T((if (x.oneSource) t("एक स्रोत से मिलाया: ", "Checked with one source: ") else t("मिलाया गया: ", "Checked with: ")) + x.sources.joinToString(", "), 15, mut, m = Modifier.padding(top = 12.dp), align = TextAlign.Center)
                    val next = Store.path.mapNotNull { Library.get(it) }.firstOrNull { id in Store.path && it.id !in Store.done && it.id != id } ?: if (x.kind == "chalisa" || x.kind == "katha" || x.kind == "puja") Library.best(x.god, "aarti") else null
                    if (next != null) Big(t("अब: ${next.title}", "Next: ${next.titleEn}"), Icons.AutoMirrored.Rounded.ArrowForward, m = Modifier.padding(top = 18.dp).fillMaxWidth()) { Nav.back(); Nav.go("text/${next.id}") }
                } }
            }
            if (more) Box(Modifier.matchParentSize().background(Color(0x99000000)).clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { more = false }, Alignment.BottomCenter) { More(x, secs) { more = false } }
        }
        AnimatedVisibility(voice.missing) { Row(Modifier.fillMaxWidth().background(Saffron).padding(16.dp, 10.dp), verticalAlignment = Alignment.CenterVertically) { T(t("फ़ोन में हिन्दी आवाज़ नहीं है।", "This phone has no Hindi voice."), 17, Ink, 600, Modifier.weight(1f)); Chip(t("जोड़ें", "Add"), false) { runCatching { c.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } } } }
        AnimatedVisibility(run) { Row(Modifier.fillMaxWidth().background(if (paper) Color(0xFFF0E2C6) else Card).padding(16.dp, 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) { Chip(t("धीरे", "Slower"), false) { Store.speed(Store.speed - 1) }; T(t("गति ${Store.speed}", "Speed ${Store.speed}"), 20, fg, 700); Chip(t("तेज़", "Faster"), false) { Store.speed(Store.speed + 1) } } }
        Row(Modifier.fillMaxWidth().padding(12.dp, 8.dp).clip(RoundedCornerShape(32.dp)).background(Color(0xFF2B2830)).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Tool(t("छोटा", "Smaller"), glyph = "अ−") { Store.size(Store.size - 2) }; Tool(t("बड़ा", "Bigger"), glyph = "अ+") { Store.size(Store.size + 2) }
            Tool(if (paper) t("रात", "Night") else t("कागज़", "Paper"), if (paper) Icons.Rounded.DarkMode else Icons.AutoMirrored.Rounded.MenuBook) { Store.paper(!paper) }
            Tool(if (run) t("रोकें", "Stop") else t("चलाएँ", "Scroll"), if (run) Icons.Rounded.Pause else Icons.Rounded.KeyboardDoubleArrowDown, on = run) { voice.stop(); run = !run }
            Tool(if (voice.on) t("रोकें", "Stop") else t("सुनें", "Listen"), if (voice.on) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp, on = voice.on) { run = false; if (voice.on) voice.stop() else voice.play(secs.map { s -> (listOf(s.title, s.todo) + s.lines).filter { it.isNotEmpty() }.joinToString("\n") }, (st.firstVisibleItemIndex - 1).coerceIn(0, (secs.size - 1).coerceAtLeast(0))) }
        }
    }
}
@Composable private fun RowScope.Tool(s: String, icon: ImageVector? = null, glyph: String? = null, on: Boolean = false, f: () -> Unit) = Column(Modifier.weight(1f).tap(s, f).clip(RoundedCornerShape(26.dp)).background(if (on) Saffron else Color.Transparent).padding(vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) { val k = if (on) Ink else Fg; Box(Modifier.height(32.dp), Alignment.Center) { if (glyph != null) T(glyph, 23, k, 800, lines = 1, lh = 1f) else Icon(icon!!, null, Modifier.size(30.dp), tint = k) }; T(s, 15, k, 600, lines = 1) }

@Composable private fun Stanza(x: TextMeta, s: Section, i: Int, prev: Section?, on: Boolean, fg: Color, mut: Color, accent: Color, paper: Boolean) {
    val k = Store.size; val small = (k * .68f).toInt().coerceAtLeast(17)
    Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp).clip(RoundedCornerShape(22.dp)).background(if (on) accent.copy(alpha = .16f) else Color.Transparent).padding(start = 12.dp, end = 12.dp, top = if (s.type == "name") 5.dp else if (s.n > 0 && s.type != "step") 24.dp else 12.dp, bottom = if (s.type == "name") 5.dp else 4.dp)) {
        val lab = label(s); if (lab.isNotEmpty() && (prev == null || label(prev) != lab)) T(lab, 19, accent, 800, Modifier.padding(bottom = 4.dp, top = 6.dp))
        if (s.type == "step") { Row { T("${s.n.takeIf { it > 0 } ?: (i + 1)}.", (k * .85f).toInt(), accent, 800, Modifier.padding(end = 10.dp)); T(s.title, (k * .85f).toInt(), fg, 800) }; T(s.todo, (k * .78f).toInt(), fg, m = Modifier.padding(top = 4.dp), lh = 1.5f) } else if (s.title.isNotEmpty()) T(s.title, (k * .85f).toInt(), accent, 800)
        val color = if (s.type == "refrain" || s.type == "step") accent else fg; val w = if (s.type == "refrain" || s.type == "doha" || s.type == "sortha") 700 else 600
        if (s.n > 0 && s.type != "step" && s.type != "name") Box(Modifier.align(Alignment.End).height(0.dp).wrapContentHeight(Alignment.Bottom, true)) { T(deva(s.n), 16, accent, 800, lh = 1.3f) }
        for (line in s.lines) {
            val style = if (s.type == "para") verse((k * .84f).toInt(), color, 500).copy(lineHeight = (k * .84f * 1.6f).sp) else verse(k, color, w)
            if (s.type == "para") Text(line, style = style) else Line(line, style)
            if (Store.roman && s.type != "para") T(Translit.line(line, x.sanskrit, x.lang == "awa" || x.lang == "braj"), small, mut, m = Modifier.padding(bottom = 6.dp)) }
        for (z in s.links.mapNotNull { Library.get(it) }) Big(z.name, Icons.AutoMirrored.Rounded.MenuBook, look(z.god).let { Color(it.color) }, m = Modifier.fillMaxWidth().padding(top = 10.dp)) { Nav.go("text/${z.id}") }
        val m = t(s.meaning, s.meaningEn); if (m.isNotEmpty() && (Store.meaning || s.type == "name")) T(m, small, mut, m = Modifier.padding(top = 4.dp), lh = 1.5f)
    }
}
/** A long line breaks where the singer breathes, at the comma, and the second half is set in a little. */
@Composable private fun Line(s: String, style0: TextStyle) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val m = rememberTextMeasurer(); val w = constraints.maxWidth
    val one = remember(s, style0, w) { m.measure(s, style0, softWrap = false, maxLines = 1).size.width }
    val style = if (one > w && one * .9f <= w) style0.copy(fontSize = style0.fontSize * (w / one.toFloat() * .995f)) else style0 // just too long: a hair smaller beats a broken line
    val parts = remember(s, style, w) { if (one * .9f <= w) listOf(s) else { val mid = s.length / 2; val at = s.indices.filter { s[it] in ",;" && it > 5 && it < s.length - 6 }.minByOrNull { kotlin.math.abs(it - mid) }; if (at == null) listOf(s) else listOf(s.substring(0, at + 1), s.substring(at + 1).trim()) } }
    Column(Modifier.fillMaxWidth()) { parts.forEachIndexed { i, p -> Text(p, Modifier.padding(start = if (i > 0) 22.dp else 0.dp), style = style) } }
}
private fun deva(n: Int) = n.toString().map { '०' + (it - '0') }.joinToString("")

@Composable private fun More(x: TextMeta, secs: List<Section>, close: () -> Unit) { val c = LocalContext.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Card).clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {}.verticalScroll(rememberScrollState()).padding(20.dp, 12.dp)) {
        val inPath = x.id in Store.path; Switchy(t("मेरे नित्य पाठ में", "In my daily path"), t("पहले पन्ने पर दिखेगा", "Shows on the first page"), inPath) { Store.path(x.id) }
        if (x.hasMeaning) Switchy(t("अर्थ दिखाएँ", "Show meaning"), "", Store.meaning) { Store.meaning(it) }
        Switchy(t("अंग्रेज़ी अक्षरों में भी", "Roman letters too"), "", Store.roman) { Store.roman(it) }
        Big(t("परिवार को भेजें", "Send to family"), Icons.Rounded.Share, Card2, Fg, Modifier.fillMaxWidth().padding(vertical = 10.dp)) { close(); val s = x.title + "\n\n" + secs.joinToString("\n\n") { (listOf(it.title, it.todo) + it.lines).filter { l -> l.isNotEmpty() }.joinToString("\n") }; runCatching { c.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, s.take(60000)), null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    } }
