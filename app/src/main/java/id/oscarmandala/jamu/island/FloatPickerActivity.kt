package id.oscarmandala.jamu.island

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat

/**
 * Perantara transparan untuk Jendela Mengambang: pemilih file/foto/lokasi simpan sistem harus dibuka dari sebuah Activity,
 * sedangkan jendela mengambang bukan Activity. Activity ini membuka pemilihnya, lalu meneruskan hasilnya ke jendela.
 */
class FloatPickerActivity : ComponentActivity() {
    private val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        registry?.dispatchResult(code, r.resultCode, r.data)
        registry = null
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = IntentCompat.getParcelableExtra(intent, KEY, Intent::class.java)
        // Proses sempat dimatikan sistem dan Activity dibuat ulang: tidak ada lagi yang menunggu hasilnya
        if (savedInstanceState != null || target == null || registry == null) { finish(); return }
        try {
            launcher.launch(target)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Tidak ada aplikasi untuk memilih file", Toast.LENGTH_SHORT).show()
            registry?.dispatchResult(code, RESULT_CANCELED, null)
            registry = null
            finish()
        }
    }

    companion object {
        private const val KEY = "target"
        @Volatile private var registry: ActivityResultRegistry? = null
        @Volatile private var code = 0

        fun start(ctx: Context, target: Intent, requestCode: Int, reg: ActivityResultRegistry) {
            registry = reg
            code = requestCode
            ctx.startActivity(
                Intent(ctx, FloatPickerActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(KEY, target)
            )
        }
    }
}
