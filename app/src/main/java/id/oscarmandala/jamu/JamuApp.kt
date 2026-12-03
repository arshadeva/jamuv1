package id.oscarmandala.jamu

import android.app.Activity
import android.app.Application
import android.os.Bundle
import id.oscarmandala.jamu.island.FloatPickerActivity
import id.oscarmandala.jamu.island.FloatingWindow
import id.oscarmandala.jamu.island.IslandOverlay
import kotlinx.coroutines.flow.MutableStateFlow
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import id.oscarmandala.jamu.data.JamManager
import id.oscarmandala.jamu.data.Repo
import id.oscarmandala.jamu.data.Store
import id.oscarmandala.jamu.player.PlayerController
import id.oscarmandala.jamu.ui.ThemeState
import id.oscarmandala.jamu.util.Device
import id.oscarmandala.jamu.util.Tier

class JamuApp : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        instance = this
        store = Store(this)
        ThemeState.set(store.theme.value)
        tier = Device.resolve(this, store.db.value.perf)
        repo = Repo()
        player = PlayerController(this, store)
        jam = JamManager(this, store, player)
        jam.restore()

        // lacak apakah salah satu layar Jamu sedang terlihat (Dynamic Island hanya muncul saat aplikasi di latar)
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            private var started = 0
            override fun onActivityStarted(activity: Activity) { if (activity is FloatPickerActivity) return; started++; foreground.value = true }
            override fun onActivityStopped(activity: Activity) { if (activity is FloatPickerActivity) return; started--; if (started <= 0) { started = 0; foreground.value = false } }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
        island = IslandOverlay(this).also { it.start() }
        floating = FloatingWindow(this).also { it.start() }
    }

    override fun newImageLoader(): ImageLoader {
        val full = tier == Tier.FULL
        return ImageLoader.Builder(this)
            .crossfade(full)
            .allowRgb565(!full) // hemat RAM di HP spek rendah
            .memoryCache { MemoryCache.Builder(this).maxSizePercent(if (full) 0.20 else 0.10).build() }
            .diskCache {
                DiskCache.Builder().directory(cacheDir.resolve("img"))
                    .maxSizeBytes(if (full) 150L * 1024 * 1024 else 60L * 1024 * 1024).build()
            }
            .respectCacheHeaders(false)
            .build()
    }

    companion object {
        lateinit var instance: JamuApp
        lateinit var store: Store
        lateinit var repo: Repo
        lateinit var player: PlayerController
        lateinit var island: IslandOverlay
        lateinit var floating: FloatingWindow
        lateinit var jam: JamManager
        /** Kode/tautan Jam yang baru dibuka dari luar aplikasi (menunggu dikonfirmasi pengguna). */
        val pendingJoin = MutableStateFlow<String?>(null)
        val foreground = MutableStateFlow(false)
        @Volatile var tier: Tier = Tier.FULL
    }
}
