package ai.antigem.ui.jarvis

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import ai.antigem.R
import java.io.File

enum class HakimiMood(val fileName: String, val fallbackRes: Int) {
    IDLE("idle.png", R.drawable.jarvis_hakimi_idle),
    THINKING("thinking.png", R.drawable.jarvis_hakimi_thinking),
    SPEAKING("speaking.png", R.drawable.jarvis_hakimi_speaking),
    ATTENTION("attention.png", R.drawable.jarvis_hakimi_attention),
    BANNER("banner.png", R.drawable.jarvis_hakimi_banner)
}

object HakimiAvatarStore {
    private val dir = File("/storage/emulated/0/HakimiAvatar")

    fun resolveExternalFile(mood: HakimiMood): File? {
        val exact = File(dir, mood.fileName)
        if (exact.isFile && exact.canRead()) return exact
        val fallback = File(dir, "idle.png")
        if (fallback.isFile && fallback.canRead()) return fallback
        return null
    }
}

@Composable
fun rememberHakimiPainter(mood: HakimiMood): Painter {
    val file = HakimiAvatarStore.resolveExternalFile(mood)
    val mtime = file?.lastModified() ?: -1L
    val externalPainter = remember(file?.absolutePath, mtime) {
        if (file == null) null
        else runCatching {
            val bmp = BitmapFactory.decodeFile(file.absolutePath)
            bmp?.let { BitmapPainter(it.asImageBitmap()) }
        }.getOrNull()
    }
    return externalPainter ?: painterResource(mood.fallbackRes)
}
