package app.rostro.core.ml.pipeline

import android.content.Context
import app.rostro.core.ml.store.ModelStore

/**
 * Mantém UM pipeline carregado para o app inteiro (a rede ocupa centenas de MB).
 * Reconhecer e Cadastrar usam a mesma instância; só uma tela usa a câmera por vez.
 */
class PipelineFactory(private val context: Context, private val models: ModelStore) {
    private var cached: FacePipeline? = null
    private var cachedRevision = -1

    /** null quando nenhum modelo de embedding foi instalado ainda. */
    @Synchronized
    fun obtain(): FacePipeline? {
        val revision = models.revision.value
        cached?.let { if (cachedRevision == revision) return it }
        val model = models.active() ?: models.ensureBundled() ?: return null
        cached?.close()
        return FacePipeline(context, model).also {
            cached = it
            cachedRevision = models.revision.value
        }
    }
}
