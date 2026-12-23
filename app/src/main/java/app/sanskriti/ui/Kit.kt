@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
package app.sanskriti.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import app.sanskriti.*
import app.sanskriti.R
import app.sanskriti.data.TextMeta

val Bg = Color(0xFF0B0A0C); val Card = Color(0xFF1A181D); val Card2 = Color(0xFF27242B); val Fg = Color(0xFFFFF7EA); val Mut = Color(0xFFB3ACB8); val Ink = Color(0xFF17110A); val Saffron = Color(0xFFFFA23F); val Paper = Color(0xFFFFF6E3)

private fun f(id: Int, w: Int) = Font(id, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
val Anek = FontFamily(f(R.font.anek_deva, 400), f(R.font.anek_deva, 500), f(R.font.anek_deva, 600), f(R.font.anek_deva, 700), f(R.font.anek_deva, 800))
val Serif = FontFamily(f(R.font.noto_serif_deva, 500), f(R.font.noto_serif_deva, 600), f(R.font.noto_serif_deva, 700))

@Composable fun T(s: String, size: Int = 18, color: Color = Fg, w: Int = 500, m: Modifier = Modifier, lines: Int = Int.MAX_VALUE, align: TextAlign? = null, lh: Float = 1.3f) =
    Text(s, m, style = TextStyle(color = color, fontSize = size.sp, fontFamily = Anek, fontWeight = FontWeight(w), lineHeight = (size * lh).sp, letterSpacing = 0.sp, lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)), maxLines = lines, overflow = TextOverflow.Ellipsis, textAlign = align)

/** every touch: a small press, never a surprise */
@Composable fun Modifier.tap(label: String? = null, onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }; val p by src.collectIsPressedAsState(); val s by animateFloatAsState(if (p) .97f else 1f, label = "tap")
    return this.graphicsLayer { scaleX = s; scaleY = s }.clickable(src, null, onClickLabel = label, role = Role.Button, onClick = onClick)
}
@Composable fun Sym(id: Int, size: Dp, m: Modifier = Modifier) = Image(painterResource(id), null, m.size(size))
fun candy(c: Int): Brush { val k = Color(c); return Brush.linearGradient(listOf(lerp(k, Color.White, .22f), k, lerp(k, Color.Black, .1f))) }
@Composable fun Round(icon: ImageVector, label: String, bg: Color = Card2, fg: Color = Fg, size: Dp = 52.dp, onClick: () -> Unit) = Box(Modifier.size(size).tap(label, onClick).clip(CircleShape).background(bg), Alignment.Center) { Icon(icon, label, Modifier.size(size * .5f), tint = fg) }
@Composable fun Chip(s: String, on: Boolean, color: Color = Saffron, onClick: () -> Unit) = Box(Modifier.heightIn(min = 48.dp).tap(s, onClick).clip(CircleShape).background(if (on) color else Card2).padding(horizontal = 20.dp, vertical = 10.dp), Alignment.Center) { T(s, 18, if (on) Ink else Fg, 600, Modifier.padding(top = 3.dp)) }
@Composable fun Big(s: String, icon: ImageVector? = null, bg: Color = Saffron, fg: Color = Ink, m: Modifier = Modifier, onClick: () -> Unit) = Row(m.heightIn(min = 60.dp).tap(s, onClick).clip(RoundedCornerShape(22.dp)).background(bg).padding(horizontal = 20.dp, vertical = 12.dp), Arrangement.Center, Alignment.CenterVertically) { if (icon != null) { Icon(icon, null, Modifier.size(26.dp), tint = fg); Spacer(Modifier.width(10.dp)) }; T(s, 20, fg, 700, Modifier.padding(top = 4.dp)) }
@Composable fun Head(s: String, more: String? = null, onMore: () -> Unit = {}) = Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 28.dp, bottom = 12.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
    T(s, 23, Fg, 700, Modifier.weight(1f)); if (more != null) Box(Modifier.heightIn(min = 44.dp).tap(more, onMore).padding(horizontal = 8.dp), Alignment.Center) { T(more, 17, Saffron, 600) }
}
/** titles: a long Sanskrit word gets a smaller size, never a break in the middle */
fun fit(s: String, size: Int): Int { val w = s.split(' ').maxOf { x -> x.count { !(it in '\u093A'..'\u094F' || it in "ँंः") } }; return if (w > 11) size * 11 / w else size }
/** one text in a list */
@Composable fun TextRow(x: TextMeta, sub: String? = null, god: Boolean = true, tail: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val l = look(x.god)
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).heightIn(min = 80.dp).tap(x.name, onClick).clip(RoundedCornerShape(24.dp)).background(Card).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(candy(l.color)), Alignment.Center) { Sym(l.sym, 44.dp) }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            T(x.name, 20, Fg, 600, lines = 2, lh = 1.25f)
            T(sub ?: listOfNotNull(kindWord(x.kind), if (god && x.god != "all") godName(x.god) else null, t("${x.minutes} मिनट", "${x.minutes} min")).joinToString(" · "), 16, Mut, lines = if (sub != null) 2 else 1)
        }
        if (tail != null) tail() else Icon(Icons.Rounded.ChevronRight, null, Modifier.size(28.dp), tint = Mut)
    }
}
@Composable fun Top(title: String, back: () -> Unit, m: Modifier = Modifier, end: @Composable RowScope.() -> Unit = {}) = Row(m.fillMaxWidth().padding(vertical = 10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) { Round(Icons.AutoMirrored.Rounded.ArrowBack, t("वापस", "Back"), onClick = back); T(title, 24, Fg, 700, Modifier.weight(1f).padding(top = 4.dp), 1); end() }
@Composable fun Switchy(title: String, sub: String, on: Boolean, set: (Boolean) -> Unit) = Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).tap(title) { set(!on) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) { T(title, 20, Fg, 600); if (sub.isNotEmpty()) T(sub, 16, Mut) }
    Box(Modifier.padding(start = 12.dp).size(60.dp, 36.dp).clip(CircleShape).background(if (on) Saffron else Card2).padding(4.dp), if (on) Alignment.CenterEnd else Alignment.CenterStart) { Box(Modifier.size(28.dp).clip(CircleShape).background(if (on) Ink else Mut)) }
}
