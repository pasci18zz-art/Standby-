package de.standby.data

import de.standby.Prefs

/**
 * Bauzeit-Timer (Stoppuhr): läuft weiter, auch wenn die App geschlossen wird,
 * und kann per Einstellungen um Zeit ergänzt oder gekürzt werden.
 */
object BuildTimer {
    /** Bereits angesammelte Zeit in Millisekunden (ohne den gerade laufenden Abschnitt). */
    var accumMs by Prefs.P("timer_accum", 0L)

    /** Startzeitpunkt (Epoch-Millis) des laufenden Abschnitts, 0 = gestoppt. */
    var runningSince by Prefs.P("timer_since", 0L)

    var label by Prefs.P("timer_label", "RS 6 AVANT")

    val running: Boolean get() = runningSince > 0L

    fun elapsed(nowMs: Long = System.currentTimeMillis()): Long =
        accumMs + if (running) (nowMs - runningSince).coerceAtLeast(0L) else 0L

    fun start() {
        if (!running) runningSince = System.currentTimeMillis()
    }

    fun stop() {
        if (running) {
            val now = System.currentTimeMillis()
            accumMs = elapsed(now)
            runningSince = 0L
        }
    }

    fun reset() {
        accumMs = 0L
        runningSince = 0L
    }

    /** Zeit ergänzen (positiv) oder abziehen (negativ); nie unter 0. */
    fun add(ms: Long) {
        val now = System.currentTimeMillis()
        val total = (elapsed(now) + ms).coerceAtLeast(0L)
        accumMs = total
        if (running) runningSince = now
    }

    fun fmt(ms: Long): String {
        val m = ms / 60_000
        return "${m / 60} Std. ${(m % 60).toString().padStart(2, '0')} Min."
    }
}
