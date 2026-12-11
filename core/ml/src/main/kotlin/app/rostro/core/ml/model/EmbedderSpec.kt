package app.rostro.core.ml.model

/** Como o rosto é recortado antes de entrar na rede. */
enum class FaceCrop {
    /** Quadrado em volta da caixa do detector, girado pelo ângulo dos olhos (FaceNet). */
    BOX,

    /** Transformação de similaridade para o gabarito ArcFace 112x112 (AdaFace/ArcFace). */
    ARCFACE,
}

enum class ChannelOrder { RGB, BGR }

/**
 * Tudo que o app precisa saber sobre uma rede de embedding: pré-processamento e limiares de
 * comparação. O preset é escolhido pelo tamanho de entrada do .onnx.
 */
data class EmbedderSpec(
    val key: String,
    val name: String,
    val space: String,
    val inputSize: Int,
    val mean: Float,
    val std: Float,
    val channelOrder: ChannelOrder,
    val crop: FaceCrop,
    val boxScale: Float,
    /** Distância L2 máxima para aceitar um rosto como alguém cadastrado. */
    val matchThreshold: Float,
    /** Folga mínima entre a 1ª e a 2ª pessoa mais próximas. */
    val matchMargin: Float,
    /** Abaixo disso, um cadastro novo é parecido demais com alguém que já existe. */
    val similarThreshold: Float,
    /** Distância máxima entre as fotos de um mesmo cadastro. */
    val maxSpread: Float,
) {
    companion object {
        val FaceNet = EmbedderSpec(
            key = "facenet",
            name = "FaceNet Inception-ResNet-v1",
            space = "inception_resnet_v1_aligned",
            inputSize = 160,
            mean = 127.5f,
            std = 128f,
            channelOrder = ChannelOrder.RGB,
            crop = FaceCrop.BOX,
            boxScale = 1.4f,
            matchThreshold = 0.85f,
            matchMargin = 0.05f,
            similarThreshold = 0.9f,
            maxSpread = 1.0f,
        )

        val AdaFace = EmbedderSpec(
            key = "adaface",
            name = "AdaFace IR-50",
            space = "adaface_ir50_webface4m",
            inputSize = 112,
            mean = 127.5f,
            std = 127.5f,
            channelOrder = ChannelOrder.BGR,
            crop = FaceCrop.ARCFACE,
            boxScale = 1.0f,
            matchThreshold = 1.05f,
            matchMargin = 0.1f,
            similarThreshold = 1.1f,
            maxSpread = 1.0f,
        )

        val presets: List<EmbedderSpec> = listOf(FaceNet, AdaFace)

        fun forInputSize(size: Int): EmbedderSpec? = presets.firstOrNull { it.inputSize == size }

        fun byKey(key: String?): EmbedderSpec? = presets.firstOrNull { it.key == key }
    }
}
