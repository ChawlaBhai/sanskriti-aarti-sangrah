package app.sanskriti

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.sanskriti.data.Library
import app.sanskriti.ui.App
import app.sanskriti.widget.Widgets

/** Where we are: "home", "gods", "calendar", "mine", "search", "settings", "jaap", "text/<id>", "god/<id>", "shelf/<id>", "fest/<id>". */
object Nav {
    val stack = mutableStateListOf("home")
    /** the reader's page turn, for the volume keys: wet or kumkum hands can still read */
    var page: ((Int) -> Boolean)? = null
    val now get() = stack.last()
    fun go(r: String) { if (now != r) stack.add(r) }
    fun tab(r: String) { stack.clear(); stack.add("home"); if (r != "home") stack.add(r) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
}
class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        installSplashScreen(); super.onCreate(b)
        enableEdgeToEdge(SystemBarStyle.dark(0), SystemBarStyle.dark(0))
        Store.init(this); Library.load(this); Remind.schedule(this); if (b == null) follow(intent)
        setContent { BackHandler(Nav.stack.size > 1) { Nav.back() }; App() }
    }
    override fun onNewIntent(i: Intent) { super.onNewIntent(i); follow(i) }
    private fun follow(i: Intent?) { val r = i?.data?.takeIf { it.scheme == "sanskriti" }?.toString()?.removePrefix("sanskriti://") ?: return; Nav.tab("home"); if (r != "home") Nav.go(r) }
    override fun onKeyDown(k: Int, e: android.view.KeyEvent): Boolean { val d = when (k) { android.view.KeyEvent.KEYCODE_VOLUME_DOWN -> 1; android.view.KeyEvent.KEYCODE_VOLUME_UP -> -1; else -> 0 }; return (d != 0 && Nav.page?.invoke(d) == true) || super.onKeyDown(k, e) }
    override fun onResume() { super.onResume(); Store.rollover() }
    override fun onStop() { super.onStop(); Widgets.refresh(this) }
    companion object { fun link(c: Context, to: String): Intent = Intent(c, MainActivity::class.java).setAction(Intent.ACTION_VIEW).setData(Uri.parse("sanskriti://$to")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
}
