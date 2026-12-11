package app.rostro.core.camera

import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/** Prévia da câmera. [bind] liga a superfície ao CameraController. */
@Composable
fun CameraViewport(bind: (PreviewView) -> Unit, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            PreviewView(context).also {
                it.scaleType = PreviewView.ScaleType.FILL_CENTER
                it.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                bind(it)
            }
        },
    )
}
