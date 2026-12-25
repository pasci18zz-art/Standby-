package de.standby.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.standby.data.BuildTimer
import kotlinx.coroutines.delay

private val AudiRed = Color(0xFFF50537)
private val Silver = Color(0xFFC9CDD4)

/** Vier ineinandergreifende Ringe. */
@Composable
fun AudiRings(modifier: Modifier = Modifier, color: Color = Silver) {
    Canvas(modifier.aspectRatio(2.86f)) {
        val d = size.height
        val stroke = d * 0.09f
        val step = d * 0.62f
        for (i in 0..3) {
            drawCircle(color, radius = d / 2 - stroke / 2, center = Offset(d / 2 + step * i, d / 2), style = Stroke(stroke))
        }
    }
}

/** Seite mit dem Bauzeit-Timer in groß. */
@Composable
fun TimerPage() {
    Box(Modifier.fillMaxSize().padding(horizontal = 40.dp, vertical = 28.dp), contentAlignment = Alignment.Center) {
        TimerCard(Modifier.fillMaxSize(), big = true)
    }
}

/**
 * Bauzeit-Timer im Audi-Stil: dunkles Graphit, rote Akzentlinie, vier Ringe, Klappzahlen
 * und eine LED-Leiste (jedes Segment = 3 Minuten der laufenden Stunde).
 * Aktualisiert sich nur einmal pro Minute – genau dann, wenn sich die Anzeige ändert.
 */
@Composable
fun TimerCard(modifier: Modifier = Modifier, big: Boolean = false) {
    val running = BuildTimer.running
    val accum = BuildTimer.accumMs
    val since = BuildTimer.runningSince
    val nowMs by produceState(System.currentTimeMillis(), running, accum, since) {
        while (true) {
            val n = System.currentTimeMillis()
            value = n
            if (!BuildTimer.running) break
            delay(60_000L - BuildTimer.elapsed(n) % 60_000L + 30L)
        }
    }
    val elapsed = BuildTimer.elapsed(nowMs)
    val totalMin = (elapsed / 60_000L).toInt()
    val hours = (totalMin / 60).toString().padStart(2, '0')
    val minutes = (totalMin % 60).toString().padStart(2, '0')
    val lit = (totalMin % 60) / 3

    val shape = RoundedCornerShape(if (big) 36.dp else 28.dp)
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val rawW: Dp = if (big) {
            minOf((maxWidth - 140.dp) / 2, (maxHeight - 250.dp) / 0.7f)
        } else {
            minOf(150.dp, (maxWidth - 64.dp) / 2)
        }
        val cardW = rawW.coerceAtLeast(70.dp)
        val pad = if (big) 28.dp else 18.dp

        Column(
            Modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF1B1C21), Color(0xFF0B0B0E))))
                .border(1.dp, Color.White.copy(alpha = 0.09f), shape)
                .padding(pad),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Kopf: Ringe, Name, Status
            Row(Modifier.width(cardW * 2 + 24.dp), verticalAlignment = Alignment.CenterVertically) {
                AudiRings(Modifier.height(if (big) 30.dp else 22.dp))
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(
                        BuildTimer.label.uppercase(), color = Color.White, fontWeight = FontWeight.Bold,
                        fontSize = if (big) 20.sp else 15.sp, letterSpacing = 3.sp, maxLines = 1,
                    )
                    Text("BAUZEIT", color = Color.White.copy(alpha = 0.5f), fontSize = if (big) 13.sp else 11.sp, letterSpacing = 5.sp)
                }
                Box(Modifier.size(9.dp).background(if (running) AudiRed else Color.White.copy(alpha = 0.25f), CircleShape))
                Text(
                    if (running) "  läuft" else if (elapsed > 0) "  pausiert" else "  bereit",
                    color = Color.White.copy(alpha = 0.7f), fontSize = if (big) 15.sp else 13.sp,
                )
            }
            Spacer(Modifier.height(if (big) 14.dp else 10.dp))
            Box(
                Modifier.width(cardW * 2 + 24.dp).height(2.dp)
                    .background(Brush.horizontalGradient(listOf(AudiRed, AudiRed.copy(alpha = 0.15f)))),
            )
            Spacer(Modifier.height(if (big) 20.dp else 14.dp))

            // Klappzahlen
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Column {
                    FlipCard(hours, Modifier.width(cardW).height(cardW * 0.7f))
                    Text("STUNDEN", color = Color.White.copy(alpha = 0.5f), fontSize = if (big) 13.sp else 11.sp, letterSpacing = 4.sp, modifier = Modifier.padding(start = 6.dp, top = 6.dp))
                }
                Column {
                    FlipCard(minutes, Modifier.width(cardW).height(cardW * 0.7f))
                    Text("MINUTEN", color = Color.White.copy(alpha = 0.5f), fontSize = if (big) 13.sp else 11.sp, letterSpacing = 4.sp, modifier = Modifier.padding(start = 6.dp, top = 6.dp))
                }
            }
            Spacer(Modifier.height(if (big) 18.dp else 12.dp))

            // LED-Leiste
            Row(Modifier.width(cardW * 2 + 24.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0 until 20) {
                    Box(
                        Modifier.weight(1f).height(if (big) 7.dp else 5.dp).clip(RoundedCornerShape(2.dp))
                            .background(if (i < lit || (i == lit && running)) AudiRed else Color.White.copy(alpha = 0.1f)),
                    )
                }
            }
            Spacer(Modifier.height(if (big) 20.dp else 12.dp))

            // Bedienung
            var confirm by remember { mutableStateOf(false) }
            LaunchedEffect(confirm) {
                if (confirm) {
                    delay(4000)
                    confirm = false
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = { if (running) BuildTimer.stop() else BuildTimer.start(); confirm = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (running) Color(0xFF3A3D47) else AudiRed,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.height(if (big) 56.dp else 44.dp),
                ) {
                    Text(
                        if (running) "Stopp" else if (elapsed > 0) "Weiter" else "Start",
                        fontSize = if (big) 20.sp else 16.sp, fontWeight = FontWeight.Bold,
                    )
                }
                if (!running && elapsed > 0) {
                    TextButton({ if (confirm) { BuildTimer.reset(); confirm = false } else confirm = true }) {
                        Text(
                            if (confirm) "Wirklich auf 0?" else "Zurücksetzen",
                            color = if (confirm) AudiRed else Color.White.copy(alpha = 0.6f),
                            fontSize = if (big) 16.sp else 14.sp,
                        )
                    }
                }
            }
        }
    }
}
