package app.sanskriti

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.VibrationEffect
import android.os.Vibrator
import kotlin.math.*

/** A temple bell made from sine waves, so nothing has to be downloaded or licensed. */
object Sound {
    private const val RATE = 44100
    private val wave by lazy {
        val parts = listOf(Triple(.5, .35, 1.0), Triple(1.0, 1.0, 1.25), Triple(1.004, .6, 1.3), Triple(2.0, .55, 1.9), Triple(2.76, .45, 2.6), Triple(4.07, .3, 3.6), Triple(5.4, .22, 5.0), Triple(8.93, .12, 9.0))
        ShortArray((RATE * 2.8).toInt()) { i -> val t = i / RATE.toDouble(); val a = min(1.0, t * 400) * min(1.0, (2.8 - t) * 5)
            (parts.sumOf { (f, g, d) -> g * exp(-d * t) * sin(2 * PI * 640 * f * t) } * a / 3.6 * 22000).toInt().toShort() }
    }
    private var last: AudioTrack? = null
    fun bell() = runCatching {
        last?.release(); val w = wave
        last = AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(w.size * 2).build().apply { write(w, 0, w.size); play() }
    }
    fun tap(c: Context, ms: Long = 18) = runCatching { c.getSystemService(Vibrator::class.java).vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)) }
}
