package app.rostro.core.designsystem.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Papel quente, tinta quase preta e um vermelhão como única cor de destaque. */
object RostroColors {
    val Paper = Color(0xFFF3EFE7)
    val PaperDeep = Color(0xFFE8E2D6)
    val Card = Color(0xFFFBF9F4)
    val Line = Color(0xFFDCD4C5)
    val Ink = Color(0xFF16141A)
    val InkSoft = Color(0xFF5E5965)
    val InkFaint = Color(0xFF9A93A0)
    val Vermilion = Color(0xFFFF4B2B)
    val VermilionSoft = Color(0xFFFFE1D9)
    val OnVermilion = Color(0xFFFFFFFF)
    val Moss = Color(0xFF1E8A5A)
    val MossSoft = Color(0xFFD8EEDF)
    val Amber = Color(0xFFC7880E)
    val AmberSoft = Color(0xFFF7E8C6)

    /** Palco escuro das telas de câmera. */
    val Stage = Color(0xFF0F0E12)
    val StageRaised = Color(0xFF1C1A21)
    val StageLine = Color(0xFF34313B)
    val OnStage = Color(0xFFF3EFE7)
    val OnStageSoft = Color(0xFFA9A3AF)

    val avatarTints = listOf(
        Color(0xFFFFD3C7),
        Color(0xFFD9E4FF),
        Color(0xFFD8EEDF),
        Color(0xFFF7E8C6),
        Color(0xFFEADCF5),
        Color(0xFFCFEFF0),
    )

    internal val Scheme = lightColorScheme(
        primary = Vermilion,
        onPrimary = OnVermilion,
        secondary = Ink,
        onSecondary = Paper,
        background = Paper,
        onBackground = Ink,
        surface = Card,
        onSurface = Ink,
        surfaceVariant = PaperDeep,
        onSurfaceVariant = InkSoft,
        outline = Line,
        error = Vermilion,
    )
}
