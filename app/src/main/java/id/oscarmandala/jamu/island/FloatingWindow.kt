package id.oscarmandala.jamu.island

import android.app.Application
import android.content.ComponentCallbacks
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import id.oscarmandala.jamu.MainActivity
import id.oscarmandala.jamu.JamuApp
import id.oscarmandala.jamu.ui.Cover
import id.oscarmandala.jamu.ui.Ic
import id.oscarmandala.jamu.ui.IconBtn
import id.oscarmandala.jamu.ui.Emerald
import id.oscarmandala.jamu.ui.EmeraldMid
import id.oscarmandala.jamu.ui.JamuRoot
import id.oscarmandala.jamu.ui.JamuTheme
import id.oscarmandala.jamu.ui.Txt
import id.oscarmandala.jamu.ui.Amber
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max

/** Konteks untuk UI di jendela mengambang: startActivity dari luar Activity wajib memakai FLAG_ACTIVITY_NEW_TASK. */
private class FloatContext(base: Context) : ContextWrapper(base) {
    override fun startActivity(intent: Intent) { super.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    override fun startActivity(intent: Intent, options: Bundle?) { super.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), options) }
}

/**
 * Pemilik lifecycle + saved-state + tombol Kembali + pemilih file untuk ComposeView yang hidup di jendela mengambang
 * (bukan di Activity). Compose butuh semuanya itu untuk BackHandler dan rememberLauncherForActivityResult.
 */
private class FloatOwner(private val app: Application) :
    LifecycleOwner, SavedStateRegistryOwner, OnBackPressedDispatcherOwner, ActivityResultRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val ssc = SavedStateRegistryController.create(this)
    private val dispatcher = OnBackPressedDispatcher()

    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = ssc.savedStateRegistry
    override val onBackPressedDispatcher: OnBackPressedDispatcher get() = dispatcher

    override val activityResultRegistry: ActivityResultRegistry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
            FloatPickerActivity.start(app, contract.createIntent(app, input), requestCode, this)
        }
    }

    fun create() { ssc.performRestore(null); registry.currentState = Lifecycle.State.CREATED }
    fun resume() { registry.currentState = Lifecycle.State.RESUMED }
    fun destroy() { registry.currentState = Lifecycle.State.DESTROYED }
}

/** Area (koordinat jendela, px) yang dilaporkan UI: bilah judul = geser, sudut kanan-bawah = ubah ukuran. */
private class Zones {
    @Volatile var drag: Rect? = null
    @Volatile var resize: Rect? = null
}

private const val MODE_NONE = 0
private const val MODE_MOVE = 1
private const val MODE_RESIZE = 2

private interface FloatCallbacks {
    fun begin()
    fun drag(mode: Int, dx: Float, dy: Float)
    fun end(mode: Int, tap: Boolean)
    fun inside()
    fun outside()
    fun back(): Boolean
}

/**
 * Pembungkus ComposeView. Geser/ubah ukuran ditangani DI SINI memakai koordinat layar (rawX/rawY): kalau dihitung di
 * Compose, jendela yang ikut bergerak membuat koordinat sentuhan ikut bergeser dan geserannya patah-patah.
 */
private class FloatHost(ctx: Context, private val zones: Zones, private val cb: FloatCallbacks) : FrameLayout(ctx) {
    val compose = ComposeView(ctx).also {
        addView(it, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }
    var bubbleMode = true
    private val slop = ViewConfiguration.get(ctx).scaledTouchSlop
    private var mode = MODE_NONE
    private var downX = 0f
    private var downY = 0f
    private var moved = false

    init {
        // Jendela ini mengambang, bukan di tepi layar: jangan teruskan inset status/navigasi ke UI
        ViewCompat.setOnApplyWindowInsetsListener(this) { _, _ -> WindowInsetsCompat.CONSUMED }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_OUTSIDE -> { cb.outside(); return true }
            MotionEvent.ACTION_DOWN -> {
                val x = ev.x.toInt()
                val y = ev.y.toInt()
                mode = when {
                    bubbleMode -> MODE_MOVE
                    zones.resize?.contains(x, y) == true -> MODE_RESIZE
                    zones.drag?.contains(x, y) == true -> MODE_MOVE
                    else -> MODE_NONE
                }
                if (!bubbleMode) cb.inside()
                if (mode != MODE_NONE) {
                    downX = ev.rawX; downY = ev.rawY; moved = false
                    cb.begin()
                    return true
                }
            }
            MotionEvent.ACTION_MOVE -> if (mode != MODE_NONE) {
                val dx = ev.rawX - downX
                val dy = ev.rawY - downY
                if (!moved && hypot(dx, dy) > slop) moved = true
                if (moved) cb.drag(mode, dx, dy)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (mode != MODE_NONE) {
                val m = mode
                mode = MODE_NONE
                cb.end(m, tap = !moved && bubbleMode && ev.actionMasked == MotionEvent.ACTION_UP)
                return true
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_UP) cb.back()
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}

/**
 * Jendela Mengambang: SELURUH aplikasi Jamu tampil di jendela kecil di atas aplikasi lain, jadi kamu bisa memakainya
 * tanpa meninggalkan aplikasi yang sedang dibuka. Digambar lewat layanan Aksesibilitas (TYPE_ACCESSIBILITY_OVERLAY),
 * sehingga TIDAK butuh izin "Tampil di atas aplikasi lain" dan jalan di semua HP, termasuk Go Edition.
 *
 * Dua bentuk: gelembung kecil (hemat RAM, UI tidak dikomposisi) dan jendela penuh yang bisa digeser + diubah ukurannya.
 * Muncul hanya saat Jamu berada di latar belakang.
 */
class FloatingWindow(private val app: Application) {
    private val store get() = JamuApp.store
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** false = gelembung kecil, true = jendela penuh. */
    val expanded = MutableStateFlow(false)

    private val zones = Zones()
    private var host: FloatHost? = null
    private var owner: FloatOwner? = null
    private var manager: WindowManager? = null
    private var lp: WindowManager.LayoutParams? = null

    private var bx = 0; private var by = 0        // posisi gelembung (px)
    private var wx = -1; private var wy = -1      // posisi jendela penuh (px); -1 = turunkan dari gelembung
    private var gx = 0; private var gy = 0; private var gw = 0; private var gh = 0   // keadaan awal gestur

    private val metrics get() = app.resources.displayMetrics
    private val sw get() = metrics.widthPixels
    private val sh get() = metrics.heightPixels
    private fun dp(v: Int) = (v * metrics.density).toInt()
    private val bubbleSize get() = dp(56)
    private val minW get() = dp(260)
    private val minH get() = dp(340)

    /** Layanan Aksesibilitas Jamu sudah aktif (satu-satunya syarat). */
    fun ready(): Boolean = IslandAccessibilityService.instance != null

    /** Nyalakan fitur dan langsung buka jendela penuh (tampil begitu Jamu ke latar belakang). */
    fun open() {
        store.setFloatOn(true)
        expanded.value = true
    }

    /** Matikan fitur sepenuhnya. */
    fun close() {
        store.setFloatOn(false)
        Toast.makeText(app, "Jendela mengambang dimatikan. Nyalakan lagi di Kamu atau lewat ubin Pengaturan Cepat.", Toast.LENGTH_LONG).show()
    }

    /** Kecilkan jadi gelembung di tepi layar terdekat. */
    fun minimize() {
        val p = lp
        if (p != null && expanded.value) {
            bx = if (p.x + p.width / 2 > sw / 2) sw - bubbleSize - dp(4) else dp(4)
            by = p.y
            wx = -1
            persistBubble()
        }
        expanded.value = false
    }

    fun openFullApp() {
        runCatching {
            app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        }
    }

    fun start() {
        // butuh pemutar tersambung walau aplikasi tidak dibuka
        scope.launch { store.floatOn.collect { if (it) JamuApp.player.connect() } }

        // tampil: fitur nyala + Jamu di latar belakang + layanan Aksesibilitas aktif
        scope.launch {
            combine(store.floatOn, JamuApp.foreground, IslandAccessibilityService.active) { on, fg, svc -> on && !fg && svc }
                .distinctUntilChanged()
                .collect { if (it) attach() else detach() }
        }
        scope.launch { expanded.collect { if (host != null) applyMode() } }

        // layar diputar: pastikan jendela tetap di dalam layar
        app.registerComponentCallbacks(object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) { if (host != null) applyMode() }
            override fun onLowMemory() {}
        })
    }

    private val callbacks = object : FloatCallbacks {
        override fun begin() {
            val p = lp ?: return
            gx = p.x; gy = p.y; gw = p.width; gh = p.height
        }

        override fun drag(mode: Int, dx: Float, dy: Float) {
            val p = lp ?: return
            if (mode == MODE_MOVE) {
                p.x = gx + dx.toInt(); p.y = gy + dy.toInt()
            } else {
                p.width = (gw + dx.toInt()).coerceIn(minW, max(minW, sw - p.x))
                p.height = (gh + dy.toInt()).coerceIn(minH, max(minH, sh - p.y))
            }
            clamp(p)
            push()
        }

        override fun end(mode: Int, tap: Boolean) {
            val p = lp ?: return
            if (tap) { expanded.value = true; return }
            if (expanded.value) {
                if (mode == MODE_MOVE) { wx = p.x; wy = p.y }
                else {
                    store.floatPut("float_w", (p.width / metrics.density).toInt())
                    store.floatPut("float_h", (p.height / metrics.density).toInt())
                }
            } else {
                // gelembung menempel ke tepi kiri/kanan terdekat
                p.x = if (p.x + p.width / 2 > sw / 2) sw - p.width - dp(4) else dp(4)
                bx = p.x; by = p.y
                persistBubble()
                push()
            }
        }

        // jendela baru boleh menerima keyboard saat disentuh; saat menyentuh aplikasi di belakangnya, fokus dilepas lagi
        override fun inside() { if (expanded.value) setFocusable(true) }
        override fun outside() { setFocusable(false) }

        override fun back(): Boolean {
            val d = owner?.onBackPressedDispatcher
            if (d != null && d.hasEnabledCallbacks()) d.onBackPressed() else minimize()
            return true
        }
    }

    private fun persistBubble() { store.floatPut("float_bx", bx); store.floatPut("float_by", by) }

    private fun winW(): Int {
        val saved = store.floatGet("float_w", 0)
        return (if (saved > 0) dp(saved) else dp(330)).coerceIn(minW, max(minW, sw - dp(8)))
    }

    private fun winH(): Int {
        val saved = store.floatGet("float_h", 0)
        return (if (saved > 0) dp(saved) else dp(500)).coerceIn(minH, max(minH, sh - dp(48)))
    }

    private fun clamp(p: WindowManager.LayoutParams) {
        val top = dp(24)
        p.x = p.x.coerceIn(0, max(0, sw - p.width))
        p.y = p.y.coerceIn(top, max(top, sh - p.height))
    }

    private fun push() {
        val h = host ?: return
        val p = lp ?: return
        runCatching { manager?.updateViewLayout(h, p) }
    }

    private fun setFocusable(f: Boolean) {
        val p = lp ?: return
        val has = (p.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) == 0
        if (has == f) return
        p.flags = if (f) p.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
        else p.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        push()
    }

    private fun applyMode() {
        val p = lp ?: return
        val h = host ?: return
        val exp = expanded.value
        h.bubbleMode = !exp
        if (exp) {
            p.width = winW(); p.height = winH()
            if (wx < 0) {
                wx = if (bx + bubbleSize / 2 > sw / 2) bx + bubbleSize - p.width else bx
                wy = by
            }
            p.x = wx; p.y = wy
        } else {
            p.width = bubbleSize; p.height = bubbleSize
            p.x = bx; p.y = by
            p.flags = p.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE   // gelembung tidak pernah meminta fokus
        }
        clamp(p)
        if (exp) { wx = p.x; wy = p.y } else { bx = p.x; by = p.y }
        push()
    }

    private fun attach() {
        if (host != null) return
        val svc = IslandAccessibilityService.instance ?: return
        val o = FloatOwner(app).also { it.create(); it.resume() }
        val h = FloatHost(FloatContext(app), zones, callbacks)
        h.setViewTreeLifecycleOwner(o)
        h.setViewTreeSavedStateRegistryOwner(o)
        h.compose.setContent { FloatContent(this, zones, o) }

        val m = svc.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val p = WindowManager.LayoutParams(
            bubbleSize, bubbleSize, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN or WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED
        }

        val savedX = store.floatGet("float_bx", -1)
        val savedY = store.floatGet("float_by", -1)
        bx = if (savedX >= 0) savedX else sw - bubbleSize - dp(4)
        by = if (savedY >= 0) savedY else sh / 3
        wx = -1

        host = h; owner = o; manager = m; lp = p
        applyMode()
        try {
            m.addView(h, p)
        } catch (e: Exception) {
            host = null; owner = null; manager = null; lp = null
            o.destroy()
        }
    }

    private fun detach() {
        val h = host ?: return
        host = null
        runCatching { manager?.removeView(h) }
        manager = null
        owner?.destroy()
        owner = null
        lp = null
        zones.drag = null
        zones.resize = null
        expanded.value = false
    }
}

private fun androidx.compose.ui.geometry.Rect.toAndroid() = Rect(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())

@Composable
private fun FloatContent(win: FloatingWindow, zones: Zones, owner: FloatOwner) {
    val expanded by win.expanded.collectAsState()
    CompositionLocalProvider(
        LocalOnBackPressedDispatcherOwner provides owner,
        LocalActivityResultRegistryOwner provides owner,
    ) {
        JamuTheme {
            if (expanded) WindowFrame(win, zones) else BubbleFace(zones)
        }
    }
}

@Composable
private fun WindowFrame(win: FloatingWindow, zones: Zones) {
    val shape = RoundedCornerShape(22.dp)
    DisposableEffect(Unit) { onDispose { zones.drag = null; zones.resize = null } }

    Column(Modifier.fillMaxSize().clip(shape).background(Emerald).border(1.dp, Color.White.copy(alpha = 0.16f), shape)) {
        // bilah judul: area kiri = tempat menyeret; tombol di kanan
        Row(Modifier.fillMaxWidth().height(40.dp).background(EmeraldMid), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).fillMaxHeight().padding(start = 14.dp)
                    .onGloballyPositioned { zones.drag = it.boundsInWindow().toAndroid() },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.width(26.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
                Txt("Jamu", 13.sp, FontWeight.Bold, maxLines = 1)
            }
            IconBtn(Ic.Down, 38.dp, 20.dp) { win.minimize() }
            IconBtn(Ic.Expand, 38.dp, 18.dp) { win.openFullApp() }
            IconBtn(Ic.Close, 38.dp, 18.dp) { win.close() }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            JamuRoot(floating = true)

            // pegangan ubah ukuran (sudut kanan-bawah)
            Box(
                Modifier.align(Alignment.BottomEnd).size(28.dp)
                    .onGloballyPositioned { zones.resize = it.boundsInWindow().toAndroid() },
            ) {
                Canvas(Modifier.fillMaxSize().padding(7.dp)) {
                    val c = Color.White.copy(alpha = 0.55f)
                    val w = 2.dp.toPx()
                    drawLine(c, Offset(size.width, size.height * 0.35f), Offset(size.width * 0.35f, size.height), w, StrokeCap.Round)
                    drawLine(c, Offset(size.width, size.height * 0.75f), Offset(size.width * 0.75f, size.height), w, StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun BubbleFace(zones: Zones) {
    DisposableEffect(Unit) { zones.drag = null; zones.resize = null; onDispose { } }
    val p by JamuApp.player.ui.collectAsState()
    val t = p.track
    Box(
        Modifier.fillMaxSize().padding(3.dp).clip(CircleShape).background(Emerald).border(2.dp, Amber, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (t != null) Cover(t.cover, Modifier.fillMaxSize(), 28.dp)
        else Icon(Ic.Play, null, Modifier.size(26.dp), tint = Amber)
    }
}
