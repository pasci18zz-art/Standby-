package de.standby.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Hochzählen, wenn es etwas Neues zu zeigen gibt – der Hinweis erscheint dann einmal nach dem Update. */
const val RELEASE = 15

private val news = listOf(
    "Bauzeit-Timer im Audi-Stil" to "Stoppuhr mit Start, Stopp und Weiter – läuft auch bei geschlossener App weiter. Als eigene Seite und im Tablet-Startbild unten links statt der Lernzeit. Zeit nachtragen oder abziehen: Einstellungen → Bauzeit-Timer.",
    "Startseite wählbar" to "Standardmäßig gibt es nur noch die Uhr-Seite. Weitere Seiten und die Startseite stellst du unter Einstellungen → Seiten & Start ein.",
    "Bessere Musik-Erkennung" to "Wechselt zuverlässiger zwischen mehreren Playern, findet Cover auch über Bildadressen und behält beim Titelwechsel die Farben, statt kurz auf Standard zu springen. Beendete Wiedergabe verschwindet.",
    "Aufgeräumte Einstellungen" to "Die Bereiche sind jetzt einklappbar und thematisch sortiert.",
    "Hinweis" to "Weil sich die Standardseiten geändert haben, wurden Startbild, „Uhr + Musik“ und „Infos“ einmalig ausgeschaltet. Du kannst sie in den Einstellungen wieder zuschalten.",
)

@Composable
fun WhatsNew(onClose: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f))
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .widthIn(max = 640.dp)
                .padding(24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF17181D))
                .padding(24.dp),
        ) {
            Text("Neu in dieser Version", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Column(
                Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()).padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                news.forEach { (title, text) ->
                    Column {
                        Text(title, color = Color(0xFFF50537), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
                Button(onClose) { Text("Los geht's") }
            }
        }
    }
}
