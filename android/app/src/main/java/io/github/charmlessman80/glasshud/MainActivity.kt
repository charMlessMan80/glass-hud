package io.github.charmlessman80.glasshud

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Réglages d'affichage de l'horloge, groupés ici pour rester faciles à changer en un seul
 * endroit : la position et la taille vont bouger (docs/glass-hud-facts.md, contrainte « centre
 * libre ») et seront ajustées par le pilote après une première session réelle sur l'appareil.
 */
private object ClockDisplay {
  /** Centre pour ce premier test uniquement — motif : juge la lisibilité et la transparence
   * (docs/glass-hud-facts.md). Ira en périphérie de l'écran une fois ce point vérifié. */
  val alignment = Alignment.Center

  /** Taille de départ, non mesurée pour la lisibilité à la distance apparente des lunettes —
   * choisie pour occuper une fraction visible de l'écran 1920×1080 (D005) sans le remplir.
   * À ajuster devant l'écran. */
  val fontSize = 120.sp

  /** false : affichage à la minute, pas à la seconde — moins de recompositions, moins de
   * clignotement dans le champ de vision (docs/glass-hud-evidence.md, livrable 23, point 2). */
  const val SHOW_SECONDS = false
}

private val ClockFormatter = DateTimeFormatter.ofPattern(if (ClockDisplay.SHOW_SECONDS) "HH:mm:ss" else "HH:mm")

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    // Empêche la mise en veille de l'écran tant que l'activité est visible. Ne demande aucune
    // permission (contrairement à un PowerManager.WakeLock) : docs/glass-hud-evidence.md, livrable 23.
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

    // Masque barre de statut et barre de navigation : mécanisme courant (API 30+), remplace
    // l'ancien View.setSystemUiVisibility()/SYSTEM_UI_FLAG_FULLSCREEN. Réapparition possible par
    // un balayage depuis le bord (BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE), pas de blocage total.
    val insetsController = WindowCompat.getInsetsController(window, window.decorView)
    insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    insetsController.hide(WindowInsetsCompat.Type.systemBars())

    setContent { ClockScreen() }
  }
}

@Composable
fun ClockScreen(modifier: Modifier = Modifier) {
  // Fond noir pur (pas dérivé d'un thème Material qui pourrait ne pas l'être) : P5, le noir est
  // perçu comme transparent à travers les optiques ; tout pixel non noir occulte la vision.
  var now by remember { mutableStateOf(LocalDateTime.now()) }

  LaunchedEffect(Unit) {
    while (isActive) {
      now = LocalDateTime.now()
      delay(millisUntilNextTick(now))
    }
  }

  Box(modifier = modifier.fillMaxSize().background(Color.Black), contentAlignment = ClockDisplay.alignment) {
    Text(text = now.format(ClockFormatter), color = Color.White, fontSize = ClockDisplay.fontSize)
  }
}

/**
 * Délai jusqu'à la prochaine minute (ou seconde) pleine, recalculé à chaque tour sur l'horloge
 * réelle plutôt qu'accumulé — évite la dérive d'un `delay(60_000)` répété.
 */
private fun millisUntilNextTick(now: LocalDateTime): Long {
  val next = if (ClockDisplay.SHOW_SECONDS) now.plusSeconds(1).withNano(0) else now.plusMinutes(1).withSecond(0).withNano(0)
  return Duration.between(now, next).toMillis().coerceAtLeast(0)
}
