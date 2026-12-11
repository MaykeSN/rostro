package app.rostro.navigation

import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.rostro.feature.enroll.view.EnrollActions
import app.rostro.feature.enroll.view.EnrollScreen
import app.rostro.feature.enroll.viewmodel.EnrollViewModel
import app.rostro.feature.history.view.HistoryActions
import app.rostro.feature.history.view.HistoryScreen
import app.rostro.feature.history.viewmodel.HistoryViewModel
import app.rostro.feature.hub.view.HubActions
import app.rostro.feature.hub.view.HubScreen
import app.rostro.feature.hub.viewmodel.HubViewModel
import app.rostro.feature.people.view.PeopleActions
import app.rostro.feature.people.view.PeopleScreen
import app.rostro.feature.people.viewmodel.PeopleViewModel
import app.rostro.feature.recognize.view.RecognizeActions
import app.rostro.feature.recognize.view.RecognizeScreen
import app.rostro.feature.recognize.viewmodel.RecognizeViewModel

object Routes {
    const val HUB = "hub"
    const val RECOGNIZE = "recognize"
    const val ENROLL = "enroll"
    const val PEOPLE = "people"
    const val HISTORY = "history"
}

data class ScreenModels(
    val hub: HubViewModel,
    val recognize: RecognizeViewModel,
    val enroll: EnrollViewModel,
    val people: PeopleViewModel,
    val history: HistoryViewModel,
)

@Composable
fun RostroNavHost(models: ScreenModels, mirrored: () -> Boolean, bindPreview: (PreviewView) -> Unit) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    Box(Modifier.fillMaxSize()) {
        NavHost(navController = nav, startDestination = Routes.HUB) {
            composable(Routes.HUB) {
                val state by models.hub.state.collectAsState()
                HubScreen(
                    state = state,
                    actions = HubActions(
                        onRecognize = { nav.navigate(Routes.RECOGNIZE) },
                        onEnroll = { nav.navigate(Routes.ENROLL) },
                        onPeople = { nav.navigate(Routes.PEOPLE) },
                        onHistory = { nav.navigate(Routes.HISTORY) },
                        onImportModel = models.hub::importModel,
                        onDismissNotice = models.hub::dismissNotice,
                    ),
                )
            }
            composable(Routes.RECOGNIZE) {
                val state by models.recognize.state.collectAsState()
                val vm = models.recognize
                RecognizeScreen(
                    state = state,
                    mirrored = mirrored(),
                    bindPreview = bindPreview,
                    actions = RecognizeActions(
                        onEnter = vm::onEnter,
                        onLeave = vm::onLeave,
                        onBack = back,
                        onEnroll = { nav.replace(Routes.ENROLL) },
                        onOpenHub = { nav.home() },
                    ),
                )
            }
            composable(Routes.ENROLL) {
                val state by models.enroll.state.collectAsState()
                val vm = models.enroll
                EnrollScreen(
                    state = state,
                    poses = vm.poses,
                    bindPreview = bindPreview,
                    actions = EnrollActions(
                        onEnter = vm::onEnter,
                        onLeave = vm::onLeave,
                        onBack = back,
                        onEdit = vm::editDetails,
                        onBegin = vm::begin,
                        onCapture = vm::capture,
                        onFinishEarly = vm::finishEarly,
                        onRetake = vm::retake,
                        onBackToDetails = vm::backToDetails,
                        onSaveAnyway = vm::saveAnyway,
                        onStartOver = vm::startOver,
                        onRecognize = { nav.replace(Routes.RECOGNIZE) },
                        onOpenHub = { nav.home() },
                    ),
                )
            }
            composable(Routes.PEOPLE) {
                val state by models.people.state.collectAsState()
                val vm = models.people
                PeopleScreen(
                    state = state,
                    actions = PeopleActions(
                        onBack = back,
                        onEnroll = { nav.navigate(Routes.ENROLL) },
                        onSearch = vm::search,
                        onOpen = vm::open,
                        onClose = vm::close,
                        onEdit = vm::edit,
                        onSave = vm::save,
                        onAskDelete = vm::askDelete,
                        onCancelDelete = vm::cancelDelete,
                        onDelete = vm::delete,
                    ),
                )
            }
            composable(Routes.HISTORY) {
                val state by models.history.state.collectAsState()
                val vm = models.history
                HistoryScreen(
                    state = state,
                    actions = HistoryActions(
                        onBack = back,
                        onToggleUnknown = vm::toggleUnknown,
                        onAskClear = vm::askClear,
                        onCancelClear = vm::cancelClear,
                        onClear = vm::clear,
                    ),
                )
            }
        }
    }
}

/** Troca a tela atual por [route] (Reconhecer ↔ Cadastrar sem empilhar). */
private fun NavHostController.replace(route: String) {
    val current = currentDestination?.route
    navigate(route) {
        if (current != null) popUpTo(current) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavHostController.home() {
    popBackStack(Routes.HUB, inclusive = false)
}
