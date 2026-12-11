package app.rostro.core.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Dona da câmera frontal, com ciclo de vida próprio: telas só emprestam a prévia. */
class CameraController(private val context: Context, private val hub: CameraHub, frameIntervalMs: Long) : LifecycleOwner {
    private val registry = LifecycleRegistry(this).apply { currentState = Lifecycle.State.CREATED }
    override val lifecycle: Lifecycle get() = registry

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val preview = Preview.Builder().build()

    private val analysis = ImageAnalysis.Builder()
        .setResolutionSelector(
            ResolutionSelector.Builder()
                .setResolutionStrategy(ResolutionStrategy(Size(640, 480), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                .build(),
        )
        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()
        .also { it.setAnalyzer(hub.analysisExecutor, FrameAnalyzer(frameIntervalMs, hub::deliverFrame)) }

    private var bound = false

    private val _permissionNeeded = MutableStateFlow(false)
    val permissionNeeded: StateFlow<Boolean> = _permissionNeeded.asStateFlow()

    private val _permissionDenied = MutableStateFlow(false)
    val permissionDenied: StateFlow<Boolean> = _permissionDenied.asStateFlow()

    init {
        scope.launch {
            hub.commands.collect { command ->
                when (command) {
                    CameraCommand.START -> requestStart()
                    CameraCommand.STOP -> registry.currentState = Lifecycle.State.CREATED
                }
            }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _permissionNeeded.value = false
        _permissionDenied.value = !granted
        if (granted) start()
    }

    fun attachPreview(provider: Preview.SurfaceProvider) {
        preview.surfaceProvider = provider
    }

    fun detachPreview() {
        preview.surfaceProvider = null
    }

    private fun requestStart() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) start() else _permissionNeeded.value = true
    }

    private fun start() {
        _permissionDenied.value = false
        bindIfNeeded()
        registry.currentState = Lifecycle.State.RESUMED
    }

    private fun bindIfNeeded() {
        if (bound) return
        bound = true
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                provider.unbindAll()
                val selector = if (provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                hub.previewMirrored = selector == CameraSelector.DEFAULT_FRONT_CAMERA
                provider.bindToLifecycle(this, selector, preview, analysis)
            } catch (error: Exception) {
                Log.e(TAG, "falha ao ligar a camera", error)
                bound = false
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private companion object {
        const val TAG = "RostroCamera"
    }
}
