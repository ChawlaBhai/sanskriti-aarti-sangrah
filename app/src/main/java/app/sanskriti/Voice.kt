package app.sanskriti

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.*
import java.util.Locale

/** Reads aloud with the phone's own Hindi voice, one stanza at a time. */
class Voice(private val c: Context) {
    var on by mutableStateOf(false); private set
    var at by mutableIntStateOf(-1); private set
    var missing by mutableStateOf(false); private set
    private var tts: TextToSpeech? = null; private var ok = false; private val main = android.os.Handler(android.os.Looper.getMainLooper())
    fun play(parts: List<String>, from: Int) {
        on = true; missing = false
        if (ok) return speak(parts, from)
        tts?.shutdown()
        tts = TextToSpeech(c.applicationContext) { st -> main.post {
            val r = if (st == TextToSpeech.SUCCESS) tts?.setLanguage(Locale("hi", "IN")) ?: -2 else -2
            ok = r >= 0; if (!ok) { on = false; missing = true } else if (on) speak(parts, from)
        } }
    }
    private fun speak(parts: List<String>, from: Int) {
        val e = tts ?: return; e.setSpeechRate(.8f)
        e.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String) { main.post { if (on) at = id.toInt() } }
            override fun onDone(id: String) { main.post { if (id.toInt() == parts.lastIndex) stop() } }
            @Deprecated("") override fun onError(id: String) { main.post { stop() } }
        })
        e.stop(); for (i in from until parts.size) e.speak(parts[i].ifBlank { " " }, TextToSpeech.QUEUE_ADD, null, "$i")
    }
    fun stop() { on = false; at = -1; tts?.stop() }
    fun close() { stop(); tts?.shutdown(); tts = null; ok = false }
}
