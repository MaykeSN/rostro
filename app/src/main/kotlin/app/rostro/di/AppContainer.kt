package app.rostro.di

import android.content.Context
import app.rostro.BuildConfig
import app.rostro.core.camera.CameraController
import app.rostro.core.camera.CameraHub
import app.rostro.core.data.contract.IPersonStore
import app.rostro.core.data.contract.IRecognitionLog
import app.rostro.core.data.contract.ISettingsStore
import app.rostro.core.data.db.RostroDatabase
import app.rostro.core.data.store.SqlitePersonStore
import app.rostro.core.data.store.SqliteRecognitionLog
import app.rostro.core.data.store.SqliteSettingsStore
import app.rostro.core.ml.pipeline.PipelineFactory
import app.rostro.core.ml.store.ModelStore

/** Raiz de composição: único lugar que instancia implementações. Tudo local. */
class AppContainer(context: Context) {
    private val database = RostroDatabase(context)

    val people: IPersonStore = SqlitePersonStore(database)

    val recognitionLog: IRecognitionLog = SqliteRecognitionLog(database)

    val settings: ISettingsStore = SqliteSettingsStore(database)

    val models = ModelStore(context, settings)

    val pipelines = PipelineFactory(context, models)

    val camera = CameraHub()

    val cameraController = CameraController(context, camera, BuildConfig.FRAME_INTERVAL_MS)
}
