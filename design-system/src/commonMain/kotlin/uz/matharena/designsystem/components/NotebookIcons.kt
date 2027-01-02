package uz.matharena.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Emojisiz, yagona 2 dp qalinlikdagi siyoh uslubida vektor belgilar to'plami.
 */
object NotebookIcons {
    private val ink = SolidColor(Color.Black)

    val Lock: ImageVector by lazy {
        icon("Lock") {
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7f, 11f)
                verticalLineTo(8f)
                arcToRelative(5f, 5f, 0f, false, true, 10f, 0f)
                verticalLineTo(11f)
            }
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 11f)
                horizontalLineTo(18.5f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, 1.5f, 1.5f)
                verticalLineTo(19f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(6f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(12.5f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, 1.5f, -1.5f)
                close()
            }
            path(fill = ink) {
                moveTo(12f, 14.5f)
                arcToRelative(1.3f, 1.3f, 0f, true, true, -0.01f, 0f)
                close()
            }
        }
    }

    val Book: ImageVector by lazy {
        icon("Book") {
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 6f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                horizontalLineTo(11f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                verticalLineTo(19f)
                curveTo(10.5f, 18f, 7f, 18f, 4f, 19f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20f, 6f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                horizontalLineTo(13f)
                arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                verticalLineTo(19f)
                curveTo(13.5f, 18f, 17f, 18f, 20f, 19f)
                close()
            }
        }
    }

    val Timer: ImageVector by lazy {
        icon("Timer") {
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(9f, 3f)
                horizontalLineTo(15f)
                moveTo(12f, 3f)
                verticalLineTo(6f)
                moveTo(18f, 7f)
                lineTo(19.5f, 5.5f)
            }
            path(stroke = ink, strokeLineWidth = 2.2f) {
                moveTo(12f, 6.5f)
                arcToRelative(7.25f, 7.25f, 0f, true, true, -0.01f, 0f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 10f)
                verticalLineTo(13.8f)
                lineTo(14.8f, 15.2f)
            }
        }
    }

    val Rotate: ImageVector by lazy {
        icon("Rotate") {
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 8f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, 1f, 6f)
                moveTo(19f, 3.5f)
                verticalLineTo(8f)
                horizontalLineTo(14.5f)
            }
        }
    }

    val Backspace: ImageVector by lazy {
        icon("Backspace") {
            path(stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 6f)
                horizontalLineTo(19.5f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, 1.5f, 1.5f)
                verticalLineTo(16.5f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, -1.5f, 1.5f)
                horizontalLineTo(9f)
                lineTo(3.5f, 12f)
                close()
                moveTo(12.2f, 9.5f)
                lineTo(17.2f, 14.5f)
                moveTo(17.2f, 9.5f)
                lineTo(12.2f, 14.5f)
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            path(stroke = ink, strokeLineWidth = 2.6f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12.5f)
                lineTo(9.8f, 17.3f)
                lineTo(19.5f, 7f)
            }
        }
    }

    val Cross: ImageVector by lazy {
        icon("Cross") {
            path(stroke = ink, strokeLineWidth = 2.5f, strokeLineCap = StrokeCap.Round) {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }
        }
    }

    val ArrowRight: ImageVector by lazy {
        icon("ArrowRight") {
            path(stroke = ink, strokeLineWidth = 2.4f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12f)
                horizontalLineTo(18.5f)
                moveTo(13.5f, 7f)
                lineTo(19f, 12f)
                lineTo(13.5f, 17f)
            }
        }
    }

    val Play: ImageVector by lazy {
        icon("Play") {
            path(fill = ink, stroke = ink, strokeLineWidth = 1.5f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7f, 5.5f)
                lineTo(18.5f, 12f)
                lineTo(7f, 18.5f)
                close()
            }
        }
    }

    val Lightbulb: ImageVector by lazy {
        icon("Lightbulb") {
            path(stroke = ink, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 18f)
                horizontalLineTo(15f)
                moveTo(10f, 21f)
                horizontalLineTo(14f)
                moveTo(12f, 3f)
                arcToRelative(6f, 6f, 0f, false, false, -3.5f, 10.9f)
                curveTo(9.2f, 14.5f, 9.5f, 15.2f, 9.5f, 16f)
                horizontalLineTo(14.5f)
                curveTo(14.5f, 15.2f, 14.8f, 14.5f, 15.5f, 13.9f)
                arcTo(6f, 6f, 0f, false, false, 12f, 3f)
                close()
            }
        }
    }

    val Vibration: ImageVector by lazy {
        icon("Vibration") {
            path(stroke = ink, strokeLineWidth = 2.1f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 5f)
                horizontalLineTo(16f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, 1.5f, 1.5f)
                verticalLineTo(17.5f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, -1.5f, 1.5f)
                horizontalLineTo(8f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, -1.5f, -1.5f)
                verticalLineTo(6.5f)
                arcToRelative(1.5f, 1.5f, 0f, false, true, 1.5f, -1.5f)
                close()
            }
            path(stroke = ink, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round) {
                moveTo(3.5f, 9f)
                verticalLineTo(15f)
                moveTo(20.5f, 9f)
                verticalLineTo(15f)
            }
        }
    }

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()
}
