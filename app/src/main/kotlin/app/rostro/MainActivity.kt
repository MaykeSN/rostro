package app.rostro

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.camera.view.PreviewView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.rostro.core.designsystem.theme.RostroTheme
import app.rostro.feature.enroll.viewmodel.EnrollViewModel
import app.rostro.feature.history.viewmodel.HistoryViewModel
import app.rostro.feature.hub.viewmodel.HubViewModel
import app.rostro.feature.people.viewmodel.PeopleViewModel
import app.rostro.feature.recognize.viewmodel.RecognizeViewModel
import app.rostro.navigation.RostroNavHost
import app.rostro.navigation.ScreenModels
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val container get() = (application as RostroApplication).container

    private val hub: HubViewModel by viewModels {
        viewModelFactory { initializer { HubViewModel(container.people, container.recognitionLog, container.models) } }
    }
    private val recognize: RecognizeViewModel by viewModels {
        viewModelFactory {
            initializer { with(container) { RecognizeViewModel(camera, pipelines, models, people, recognitionLog) } }
        }
    }
    private val enroll: EnrollViewModel by viewModels {
        viewModelFactory { initializer { with(container) { EnrollViewModel(camera, pipelines, models, people) } } }
    }
    private val peopleList: PeopleViewModel by viewModels {
        viewModelFactory { initializer { PeopleViewModel(container.people) } }
    }
    private val history: HistoryViewModel by viewModels {
        viewModelFactory { initializer { HistoryViewModel(container.recognitionLog) } }
    }

    private var previewView: PreviewView? = null

    private val requestCamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        container.cameraController.onPermissionResult(granted)
        if (!granted) {
            recognize.onPermissionDenied()
            enroll.onPermissionDenied()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            RostroTheme {
                RostroNavHost(
                    models = ScreenModels(hub, recognize, enroll, peopleList, history),
                    mirrored = { container.camera.previewMirrored },
                    bindPreview = ::bindPreview,
                )
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                container.cameraController.permissionNeeded.collect { needed ->
                    if (needed) requestCamera.launch(Manifest.permission.CAMERA)
                }
            }
        }
    }

    private fun bindPreview(view: PreviewView) {
        previewView = view
        container.cameraController.attachPreview(view.surfaceProvider)
    }

    override fun onStart() {
        super.onStart()
        previewView?.let { container.cameraController.attachPreview(it.surfaceProvider) }
    }

    override fun onStop() {
        super.onStop()
        container.cameraController.detachPreview()
    }
}
