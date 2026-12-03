package id.oscarmandala.jamu.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import id.oscarmandala.jamu.JamuApp
import id.oscarmandala.jamu.data.LocalAudio
import kotlinx.coroutines.launch

/** Mengembalikan fungsi yang membuka pemilih file musik lokal (FLAC, WAV, dst.) lalu memasukkannya ke playlist "Lokal & Lossless". */
@Composable
fun rememberLocalImporter(): () -> Unit {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) scope.launch {
            val tracks = LocalAudio.import(ctx, uris)
            if (tracks.isEmpty()) toast(ctx, "Tidak ada file audio yang bisa dibaca") else {
                JamuApp.store.addLocalTracks(tracks)
                val n = tracks.count { LocalAudio.info(it.id)?.first == true }
                toast(ctx, "${tracks.size} lagu masuk playlist Lokal & Lossless" + if (n > 0) " ($n lossless)" else "")
            }
        }
    }
    return { launcher.launch(arrayOf("audio/*")) }
}
