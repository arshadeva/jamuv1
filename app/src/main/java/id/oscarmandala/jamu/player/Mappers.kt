package id.oscarmandala.jamu.player

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import id.oscarmandala.jamu.JamuApp
import id.oscarmandala.jamu.data.Track
import id.oscarmandala.jamu.data.isItunesId

fun Track.toMediaItem(): MediaItem {
    val extras = Bundle().apply {
        putInt("dur", dur)
        putString("cover", cover)
        putString("src", src)
    }
    return MediaItem.Builder()
        .setMediaId(id)
        // kunci cache memuat kualitas: ganti kualitas = audio diambil ulang (lagu lokal tidak di-cache sama sekali)
        .setCustomCacheKey(if (src != null) null else id + "|q" + JamuApp.store.quality.value)
        .setUri(src ?: if (isItunesId(id)) "jamu://yt/$id?q=" + Uri.encode("$artist $title") else "jamu://yt/$id") // jamu:// diterjemahkan ke URL audio asli oleh PlaybackService
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title).setArtist(artist)
                .setArtworkUri(Uri.parse(cover))
                .setExtras(extras)
                .build()
        ).build()
}

fun MediaItem.toTrack(): Track {
    val m = mediaMetadata
    val e = m.extras
    return Track(
        id = mediaId,
        title = m.title?.toString().orEmpty(),
        artist = m.artist?.toString().orEmpty(),
        dur = e?.getInt("dur") ?: 0,
        cover = e?.getString("cover") ?: m.artworkUri?.toString().orEmpty(),
        src = e?.getString("src"),
    )
}
