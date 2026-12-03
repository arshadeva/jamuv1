package id.oscarmandala.jamu.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import id.oscarmandala.jamu.R

/**
 * Tema tampilan (Kamu > Tema). Semuanya "Organic Liquid Glass": kaca iOS di atas hijau emerald, sage, dan amber hangat.
 * Nama field lama (navy, blue, accent...) dipertahankan supaya renderer poster/Warp tetap kompatibel:
 * navy = dasar tergelap, navyMid = permukaan, blue = sage tua, blueBright = sage terang, accent = amber.
 */
enum class AppTheme(
    val label: String, val desc: String,
    val navy: Color, val navyMid: Color, val blue: Color, val blueBright: Color, val accent: Color, val accentSoft: Color,
) {
    ORGANIC("Organic Glass", "Emerald pekat, sage lembut, amber hangat (bawaan)",
        Color(0xFF04261E), Color(0xFF0B4D3A), Color(0xFF2E7D5B), Color(0xFF9DB59A), Color(0xFFF2B84B), Color(0xFFFFD98A)),
    SAGE("Sage Mist", "Hijau sage berkabut, tenang dan segar",
        Color(0xFF16231D), Color(0xFF2A4136), Color(0xFF5E8068), Color(0xFFB9CDB4), Color(0xFFE9C46A), Color(0xFFF6E2A8)),
    AMBER("Amber Dusk", "Hutan senja dengan kilau amber lebih hangat",
        Color(0xFF14201A), Color(0xFF2B3A26), Color(0xFF7A8F4A), Color(0xFFC9CF8E), Color(0xFFFF9F43), Color(0xFFFFCB8A)),
}

object ThemeState {
    var current by mutableStateOf(AppTheme.ORGANIC)
    fun set(idx: Int) { current = AppTheme.values().getOrElse(idx) { AppTheme.ORGANIC } }
}

// Nama semantik Jamu. Dibaca lewat state, jadi layar otomatis tergambar ulang saat tema diganti.
val Emerald: Color get() = ThemeState.current.navy          // dasar tergelap
val EmeraldMid: Color get() = ThemeState.current.navyMid    // permukaan
val SageDeep: Color get() = ThemeState.current.blue
val Sage: Color get() = ThemeState.current.blueBright
val Amber: Color get() = ThemeState.current.accent
val AmberSoft: Color get() = ThemeState.current.accentSoft
val Cream = Color(0xFFF4EFD8)

/** Inter (SIL OFL) untuk teks. Ukuran besar memakai Inter Display, padanan terdekat SF Pro Display yang bisa disertakan bebas lisensi. */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

val InterDisplay = FontFamily(
    Font(R.font.interdisplay_semibold, FontWeight.Normal),
    Font(R.font.interdisplay_semibold, FontWeight.Medium),
    Font(R.font.interdisplay_semibold, FontWeight.SemiBold),
    Font(R.font.interdisplay_bold, FontWeight.Bold),
    Font(R.font.interdisplay_extrabold, FontWeight.ExtraBold),
)

/** Rubik (SIL OFL) - pilihan huruf di Video Lirik. */
val Rubik = FontFamily(
    Font(R.font.rubik_regular, FontWeight.Normal),
    Font(R.font.rubik_medium, FontWeight.Medium),
    Font(R.font.rubik_bold, FontWeight.Bold),
    Font(R.font.rubik_black, FontWeight.ExtraBold),
)

@Composable
fun JamuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Amber, onPrimary = Emerald, secondary = Sage,
            background = Emerald, surface = EmeraldMid, onSurface = Cream, onBackground = Cream,
        ),
        content = content,
    )
}
