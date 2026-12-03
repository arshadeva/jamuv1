package id.oscarmandala.jamu.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private const val STROKE = 1.75f

/** Ikon garis minimalis (kotak 24, ujung & sudut membulat). Dibuat sekali lalu dipakai ulang. */
private fun line(name: String, d: String, fill: Boolean = false, width: Float = STROKE): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(
        pathData = PathParser().parsePathString(d).toNodes(),
        pathFillType = PathFillType.NonZero,
        fill = if (fill) SolidColor(Color.Black) else null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()

/** Lingkaran kecil terisi (titik) tanpa garis, dipakai untuk ikon "lainnya". */
private fun dots(name: String, d: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(
        pathData = PathParser().parsePathString(d).toNodes(),
        fill = SolidColor(Color.Black),
    ).build()

object Ic {
    // Transport: segitiga/batang terisi dengan sudut membulat supaya tetap tegas di tombol kecil
    val Play by lazy { line("play", "M7.5,4.8L18.5,12L7.5,19.2Z", fill = true, width = 2.4f) }
    val Pause by lazy { line("pause", "M7.2,5.2h2.6v13.6H7.2zM14.2,5.2h2.6v13.6h-2.6z", fill = true, width = 2f) }
    val Next by lazy { line("next", "M6.5,5.5L15,12L6.5,18.5ZM18,5.5V18.5", fill = true, width = 2.2f) }
    val Prev by lazy { line("prev", "M17.5,5.5L9,12L17.5,18.5ZM6,5.5V18.5", fill = true, width = 2.2f) }
    val Rewind by lazy { line("rewind", "M11,6.5L3.8,12L11,17.5ZM20.2,6.5L13,12L20.2,17.5Z", fill = true, width = 2f) }
    val Forward by lazy { line("forward", "M13,6.5L20.2,12L13,17.5ZM3.8,6.5L11,12L3.8,17.5Z", fill = true, width = 2f) }

    val Shuffle by lazy { line("shuffle", "M2,18h1.4c1.3,0 2.5,-0.6 3.3,-1.7l6.1,-8.6c0.7,-1.1 2,-1.7 3.3,-1.7H22M18,2l4,4 -4,4M2,6h1.9c1.5,0 2.9,0.9 3.6,2.2M22,18h-5.9c-1.3,0 -2.6,-0.7 -3.3,-1.8l-0.5,-0.8M18,14l4,4 -4,4") }
    val Repeat by lazy { line("repeat", "M17,2l4,4 -4,4M3,11v-1a4,4 0 0 1 4,-4h14M7,22l-4,-4 4,-4M21,13v1a4,4 0 0 1 -4,4H3") }
    val RepeatOne by lazy { line("repeat_one", "M17,2l4,4 -4,4M3,11v-1a4,4 0 0 1 4,-4h14M7,22l-4,-4 4,-4M21,13v1a4,4 0 0 1 -4,4H3M11,10h1v4") }

    val Home by lazy { line("home", "M3,10.5L12,3l9,7.5M5,9v10.5a1,1 0 0 0 1,1h3.5v-6h5v6H18a1,1 0 0 0 1,-1V9") }
    val Search by lazy { line("search", "M11,4a7,7 0 1 0 0,14a7,7 0 1 0 0,-14M20.5,20.5l-4.6,-4.6") }
    val Library by lazy { line("library", "M4,4v16M8,8v12M12,6v14M16.2,6.2l3.8,13.8") }
    val Person by lazy { line("person", "M12,3.5a4,4 0 1 0 0,8a4,4 0 1 0 0,-8M4.5,20.5v-0.5a6,6 0 0 1 6,-6h3a6,6 0 0 1 6,6v0.5") }

    val Heart by lazy { line("heart", "M19,14c1.5,-1.46 3,-3.21 3,-5.5A5.5,5.5 0 0 0 16.5,3c-1.76,0 -3,0.5 -4.5,2 -1.5,-1.5 -2.74,-2 -4.5,-2A5.5,5.5 0 0 0 2,8.5c0,2.3 1.5,4.05 3,5.5l7,7Z", fill = true) }
    val HeartOutline by lazy { line("heart_outline", "M19,14c1.5,-1.46 3,-3.21 3,-5.5A5.5,5.5 0 0 0 16.5,3c-1.76,0 -3,0.5 -4.5,2 -1.5,-1.5 -2.74,-2 -4.5,-2A5.5,5.5 0 0 0 2,8.5c0,2.3 1.5,4.05 3,5.5l7,7Z") }
    val Add by lazy { line("add", "M12,5v14M5,12h14") }
    val Close by lazy { line("close", "M18,6L6,18M6,6l12,12") }
    val Down by lazy { line("down", "M6,9l6,6 6,-6") }
    val Moon by lazy { line("moon", "M12,3a6,6 0 0 0 9,9 9,9 0 1 1 -9,-9Z") }
    val Image by lazy { line("image", "M5,3h14a2,2 0 0 1 2,2v14a2,2 0 0 1 -2,2H5a2,2 0 0 1 -2,-2V5a2,2 0 0 1 2,-2zM9,8a1.5,1.5 0 1 0 0,3a1.5,1.5 0 1 0 0,-3M21,15l-5,-5L5,21") }
    val Download by lazy { line("download", "M21,15v4a2,2 0 0 1 -2,2H5a2,2 0 0 1 -2,-2v-4M7,10l5,5 5,-5M12,15V3") }
    val More by lazy { dots("more", "M12,5.2a1.7,1.7 0 1 0 0,3.4a1.7,1.7 0 1 0 0,-3.4M12,10.3a1.7,1.7 0 1 0 0,3.4a1.7,1.7 0 1 0 0,-3.4M12,15.4a1.7,1.7 0 1 0 0,3.4a1.7,1.7 0 1 0 0,-3.4") }
    val Delete by lazy { line("delete", "M3,6h18M8,6V4a2,2 0 0 1 2,-2h4a2,2 0 0 1 2,2v2M19,6l-1,14a2,2 0 0 1 -2,2H8a2,2 0 0 1 -2,-2L5,6M10,11v6M14,11v6") }
    val Edit by lazy { line("edit", "M12,20h9M16.5,3.5a2.12,2.12 0 0 1 3,3L7,19l-4,1 1,-4z") }
    val Queue by lazy { line("queue", "M21,15V6M18.5,18a2.5,2.5 0 1 0 0,-5a2.5,2.5 0 0 0 0,5ZM12,12H3M16,6H3M12,18H3") }
    val Share by lazy { line("share", "M18,2a3,3 0 1 0 0,6a3,3 0 1 0 0,-6M6,9a3,3 0 1 0 0,6a3,3 0 1 0 0,-6M18,16a3,3 0 1 0 0,6a3,3 0 1 0 0,-6M8.6,13.5l6.8,4M15.4,6.5l-6.8,4") }
    val Lyrics by lazy { line("lyrics", "M4,6h16M4,12h16M4,18h10") }
    val Lock by lazy { line("lock", "M6,11h12a1.5,1.5 0 0 1 1.5,1.5v7A1.5,1.5 0 0 1 18,21H6a1.5,1.5 0 0 1 -1.5,-1.5v-7A1.5,1.5 0 0 1 6,11zM8,11V7.5a4,4 0 0 1 8,0V11") }
    val Send by lazy { line("send", "M22,2L11,13M22,2l-7,20 -4,-9 -9,-4z") }
    val Bolt by lazy { line("bolt", "M13,2L3.5,13.5H12L11,22l9.5,-11.5H12z") }
    val Smile by lazy { line("smile", "M12,3a9,9 0 1 0 0,18a9,9 0 1 0 0,-18M8,14s1.5,2 4,2 4,-2 4,-2M9,9.5h0.01M15,9.5h0.01", width = 2f) }
    val Dumbbell by lazy { line("dumbbell", "M6.5,6.5v11M17.5,6.5v11M3,9.5v5M21,9.5v5M6.5,12h11") }
    val Drop by lazy { line("drop", "M12,2.7S5.5,9.3 5.5,14a6.5,6.5 0 0 0 13,0C18.5,9.3 12,2.7 12,2.7z") }
    val Target by lazy { line("target", "M12,3a9,9 0 1 0 0,18a9,9 0 1 0 0,-18M12,7a5,5 0 1 0 0,10a5,5 0 1 0 0,-10M12,11a1,1 0 1 0 0,2a1,1 0 1 0 0,-2") }
    val Star by lazy { line("star", "M12,2.5l3.1,6.3 6.9,1 -5,4.9 1.2,6.9 -6.2,-3.3 -6.2,3.3 1.2,-6.9 -5,-4.9 6.9,-1z") }
    val Sparkle by lazy { line("sparkle", "M12,3l1.9,5.1L19,10l-5.1,1.9L12,17l-1.9,-5.1L5,10l5.1,-1.9zM19,16.2l0.6,1.6 1.6,0.6 -1.6,0.6 -0.6,1.6 -0.6,-1.6 -1.6,-0.6 1.6,-0.6z") }
    val Flame by lazy { line("flame", "M8.5,14.5A2.5,2.5 0 0 0 11,12c0,-1.38 -0.5,-2 -1,-3 -1.07,-2.14 -0.22,-4.05 2,-6 0.5,2.5 2,4.9 4,6.5 2,1.6 3,3.5 3,5.5a7,7 0 1 1 -14,0c0,-1.15 0.43,-2.29 1,-3a2.5,2.5 0 0 0 2.5,2.5z") }
    val Sync by lazy { line("sync", "M3,12a9,9 0 0 1 9,-9 9.75,9.75 0 0 1 6.74,2.74L21,8M21,3v5h-5M21,12a9,9 0 0 1 -9,9 9.75,9.75 0 0 1 -6.74,-2.74L3,16M8,16H3v5") }
    val VolLow by lazy { line("vol_low", "M11,5L6,9H2.5v6H6l5,4zM15.5,8.5a5,5 0 0 1 0,7") }
    val VolHigh by lazy { line("vol_high", "M11,5L6,9H2.5v6H6l5,4zM15.5,8.5a5,5 0 0 1 0,7M19,5a10,10 0 0 1 0,14") }
    val Bluetooth by lazy { line("bluetooth", "M6.5,6.5l11,11L12,23V1l5.5,5.5 -11,11") }
    val Expand by lazy { line("expand", "M15,3h6v6M9,21H3v-6M21,3l-7,7M3,21l7,-7") }
    val Mic by lazy { line("mic", "M12,2a3,3 0 0 0 -3,3v7a3,3 0 0 0 6,0V5a3,3 0 0 0 -3,-3zM19,10v2a7,7 0 0 1 -14,0v-2M12,19v3") }
    val Bubble by lazy { line("bubble", "M21,15a2,2 0 0 1 -2,2H7l-4,4V5a2,2 0 0 1 2,-2h14a2,2 0 0 1 2,2z") }
    val Speed by lazy { line("speed", "M12,14l4,-4M3.34,19a10,10 0 1 1 17.32,0") }
}

/** Ikon suasana hati (kunci dari MOODS), semuanya ikon garis vektor, tanpa emoji. */
fun moodIcon(key: String): ImageVector = when (key) {
    "bolt" -> Ic.Bolt
    "smile" -> Ic.Smile
    "dumbbell" -> Ic.Dumbbell
    "drop" -> Ic.Drop
    "moon" -> Ic.Moon
    "target" -> Ic.Target
    "star" -> Ic.Star
    else -> Ic.Heart
}
