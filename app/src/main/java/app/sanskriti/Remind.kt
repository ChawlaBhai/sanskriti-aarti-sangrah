package app.sanskriti

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import app.sanskriti.data.Library
import app.sanskriti.widget.Widgets
import java.time.*

/** Morning and evening reminders, and a fresh set of widgets after midnight. */
object Remind {
    private fun pi(c: Context, what: String, code: Int) = PendingIntent.getBroadcast(c, code, Intent(c, RemindReceiver::class.java).setAction("app.sanskriti.$what"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun nextAt(min: Int): Long { val z = ZoneId.systemDefault(); val now = ZonedDateTime.now(z); var t = now.toLocalDate().atTime(min / 60, min % 60).atZone(z); if (!t.isAfter(now)) t = now.toLocalDate().plusDays(1).atTime(min / 60, min % 60).atZone(z); return t.toInstant().toEpochMilli() }
    fun schedule(c: Context) {
        Store.init(c); val am = c.getSystemService(AlarmManager::class.java)
        for ((i, x) in listOf("MORNING" to Store.morning, "EVENING" to Store.evening).withIndex()) { val p = pi(c, x.first, i); if (x.second < 0) am.cancel(p) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextAt(x.second), p) }
        am.setWindow(AlarmManager.RTC, nextAt(1), 10 * 60_000L, pi(c, "NEWDAY", 2))
    }
    fun notify(c: Context, evening: Boolean) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        Library.load(c); val d = Today(LocalDate.now()); val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("path", t("पाठ की याद", "Prayer reminders"), NotificationManager.IMPORTANCE_DEFAULT))
        val x = if (evening) d.aarti ?: d.chalisa else Store.path.firstNotNullOfOrNull { Library.get(it) } ?: d.chalisa ?: d.aarti
        val open = PendingIntent.getActivity(c, if (evening) 11 else 10, MainActivity.link(c, if (x != null) "text/${x.id}" else "home"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        nm.notify(if (evening) 2 else 1, Notification.Builder(c, "path").setSmallIcon(R.drawable.ic_diya).setColor(d.look.color).setContentTitle(if (evening) t("संध्या आरती का समय", "Time for evening aarti") else t("सुप्रभात, पाठ का समय", "Good morning, time for your path")).setContentText(x?.name ?: d.greeting).setContentIntent(open).setAutoCancel(true).build())
    }
}
class RemindReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        Store.init(c); val pending = goAsync()
        Thread { try { when (i.action) { "app.sanskriti.MORNING" -> Remind.notify(c, false); "app.sanskriti.EVENING" -> Remind.notify(c, true) }; Remind.schedule(c); Widgets.refreshNow(c) } finally { pending.finish() } }.start()
    }
}
