package id.oscarmandala.jamu.island

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import id.oscarmandala.jamu.JamuApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Ubin Pengaturan Cepat "Jamu mengambang": nyalakan/matikan jendela mengambang dari aplikasi mana pun, tanpa keluar dari aplikasi itu. */
class FloatTileService : TileService() {
    private var scope: CoroutineScope? = null

    override fun onStartListening() {
        super.onStartListening()
        val s = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        scope = s
        s.launch {
            combine(JamuApp.store.floatOn, IslandAccessibilityService.active) { on, svc -> on && svc }
                .collect { render(it) }
        }
    }

    override fun onStopListening() {
        scope?.cancel()
        scope = null
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        if (!IslandAccessibilityService.active.value) {
            Toast.makeText(this, "Aktifkan Jamu di Aksesibilitas dulu", Toast.LENGTH_LONG).show()
            openAccessibilitySettings()
            return
        }
        val store = JamuApp.store
        if (store.floatOn.value) store.setFloatOn(false) else JamuApp.floating.open()
    }

    private fun render(active: Boolean) {
        val t = qsTile ?: return
        t.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        t.updateTile()
    }

    @Suppress("DEPRECATION")
    private fun openAccessibilitySettings() {
        val i = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE))
        } else {
            startActivityAndCollapse(i)
        }
    }
}
