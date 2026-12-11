package app.rostro.core.camera

import android.graphics.Bitmap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableSharedFlow

enum class CameraCommand { START, STOP }

/**
 * Ponto de encontro entre a câmera e quem consome quadros. Uma tela por vez instala o seu
 * [frameSink]; os quadros chegam já em pé numa thread de análise.
 */
class CameraHub {
    val commands = MutableSharedFlow<CameraCommand>(extraBufferCapacity = 4)

    val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    @Volatile var frameSink: ((Bitmap) -> Unit)? = null

    /** A prévia da câmera frontal sai espelhada; o quadro de análise, não. */
    @Volatile var previewMirrored: Boolean = true

    fun deliverFrame(frame: Bitmap) {
        val sink = frameSink
        if (sink == null) frame.recycle() else sink(frame)
    }

    /** Instala o consumidor e liga a câmera. */
    fun acquire(sink: (Bitmap) -> Unit) {
        frameSink = sink
        commands.tryEmit(CameraCommand.START)
    }

    /** Desliga a câmera só se o consumidor ainda for o mesmo. */
    fun release(sink: (Bitmap) -> Unit) {
        if (frameSink === sink) {
            frameSink = null
            commands.tryEmit(CameraCommand.STOP)
        }
    }
}
