package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Tiny bespoke vector icon pack (replaces multi-MB material-icons-extended library)
 * to keep APK size minimal while keeping Samsung One UI crispness.
 */
object AdaIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()

    val Music: ImageVector by lazy {
        icon("Music") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 18f)
                lineTo(9f, 6f)
                lineTo(20f, 4f)
                lineTo(20f, 16f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.5f, 18f)
                arcTo(2.5f, 2.5f, 0f, true, true, 6.49f, 18f)
                moveTo(17.5f, 16f)
                arcTo(2.5f, 2.5f, 0f, true, true, 17.49f, 16f)
            }
        }
    }

    val Bolt: ImageVector by lazy {
        icon("Bolt") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(13f, 2f)
                lineTo(4.5f, 13f)
                horizontalLineTo(11f)
                lineTo(10f, 22f)
                lineTo(19.5f, 10.5f)
                horizontalLineTo(13f)
                close()
            }
        }
    }

    val Bell: ImageVector by lazy {
        icon("Bell") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 8f)
                arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                curveTo(6f, 15f, 3f, 17f, 3f, 17f)
                horizontalLineTo(21f)
                curveTo(21f, 17f, 18f, 15f, 18f, 8f)
                moveTo(13.73f, 21f)
                arcTo(2f, 2f, 0f, false, true, 10.27f, 21f)
            }
        }
    }

    val Timer: ImageVector by lazy {
        icon("Timer") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(9f, 2f)
                horizontalLineTo(15f)
                moveTo(12f, 14f)
                lineTo(15f, 11f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
            ) {
                moveTo(12f, 5.5f)
                arcTo(7.5f, 7.5f, 0f, true, true, 11.99f, 5.5f)
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 5f)
                horizontalLineTo(10f)
                verticalLineTo(19f)
                horizontalLineTo(6f)
                close()
                moveTo(14f, 5f)
                horizontalLineTo(18f)
                verticalLineTo(19f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        icon("SkipNext") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 5.5f)
                lineTo(14.5f, 12f)
                lineTo(5f, 18.5f)
                close()
                moveTo(16.5f, 5.5f)
                horizontalLineTo(19f)
                verticalLineTo(18.5f)
                horizontalLineTo(16.5f)
                close()
            }
        }
    }

    val SkipPrev: ImageVector by lazy {
        icon("SkipPrev") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 5.5f)
                lineTo(9.5f, 12f)
                lineTo(19f, 18.5f)
                close()
                moveTo(5f, 5.5f)
                horizontalLineTo(7.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(5f)
                close()
            }
        }
    }

    val Palette: ImageVector by lazy {
        icon("Palette") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, false, 21f, 12f)
                curveTo(21f, 10.2f, 19.5f, 9.5f, 18f, 9.5f)
                horizontalLineTo(16.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 15f, 8f)
                verticalLineTo(7f)
                curveTo(15f, 4.8f, 13.7f, 3f, 12f, 3f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(8.5f, 10f)
                arcTo(1.2f, 1.2f, 0f, true, true, 8.49f, 10f)
                moveTo(11f, 7.2f)
                arcTo(1.2f, 1.2f, 0f, true, true, 10.99f, 7.2f)
                moveTo(7.8f, 14f)
                arcTo(1.2f, 1.2f, 0f, true, true, 7.79f, 14f)
            }
        }
    }

    val Sliders: ImageVector by lazy {
        icon("Sliders") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(4f, 7f); horizontalLineTo(20f)
                moveTo(4f, 12f); horizontalLineTo(20f)
                moveTo(4f, 17f); horizontalLineTo(20f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(9f, 7f); arcTo(2.2f, 2.2f, 0f, true, true, 8.99f, 7f)
                moveTo(15.5f, 12f); arcTo(2.2f, 2.2f, 0f, true, true, 15.49f, 12f)
                moveTo(11f, 17f); arcTo(2.2f, 2.2f, 0f, true, true, 10.99f, 17f)
            }
        }
    }

    val CameraHole: ImageVector by lazy {
        icon("CameraHole") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
            ) {
                moveTo(5f, 6f)
                horizontalLineTo(19f)
                arcTo(4f, 4f, 0f, false, true, 23f, 10f)
                verticalLineTo(14f)
                arcTo(4f, 4f, 0f, false, true, 19f, 18f)
                horizontalLineTo(5f)
                arcTo(4f, 4f, 0f, false, true, 1f, 14f)
                verticalLineTo(10f)
                arcTo(4f, 4f, 0f, false, true, 5f, 6f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, true, true, 11.99f, 9.5f)
            }
        }
    }

    val Split: ImageVector by lazy {
        icon("Split") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
            ) {
                moveTo(3f, 9f)
                horizontalLineTo(13f)
                arcTo(3f, 3f, 0f, false, true, 16f, 12f)
                arcTo(3f, 3f, 0f, false, true, 13f, 15f)
                horizontalLineTo(3f)
                arcTo(3f, 3f, 0f, false, true, 0f, 12f)
                arcTo(3f, 3f, 0f, false, true, 3f, 9f)
                close()
                moveTo(21f, 9f)
                arcTo(3f, 3f, 0f, true, true, 20.99f, 9f)
            }
        }
    }

    val FolderAudio: ImageVector by lazy {
        icon("FolderAudio") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7f)
                arcTo(2f, 2f, 0f, false, true, 5f, 5f)
                horizontalLineTo(9.5f)
                lineTo(11.5f, 7.5f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 9.5f)
                verticalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 19f, 19f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 17f)
                close()
            }
        }
    }

    val Volume: ImageVector by lazy {
        icon("Volume") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 9.5f)
                horizontalLineTo(8f)
                lineTo(12.5f, 5.5f)
                verticalLineTo(18.5f)
                lineTo(8f, 14.5f)
                horizontalLineTo(4f)
                close()
                moveTo(16f, 9f)
                curveTo(17.5f, 10.5f, 17.5f, 13.5f, 16f, 15f)
                moveTo(18.8f, 6.5f)
                curveTo(21.7f, 9.4f, 21.7f, 14.6f, 18.8f, 17.5f)
            }
        }
    }

    val BatteryFull: ImageVector by lazy {
        icon("BatteryFull") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7.5f)
                horizontalLineTo(18f)
                arcTo(1.5f, 1.5f, 0f, false, true, 19.5f, 9f)
                verticalLineTo(15f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18f, 16.5f)
                horizontalLineTo(3f)
                arcTo(1.5f, 1.5f, 0f, false, true, 1.5f, 15f)
                verticalLineTo(9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 3f, 7.5f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 10f)
                horizontalLineTo(22.5f)
                verticalLineTo(14f)
                horizontalLineTo(21f)
                close()
                moveTo(4f, 9.8f)
                horizontalLineTo(14f)
                verticalLineTo(14.2f)
                horizontalLineTo(4f)
                close()
            }
        }
    }

    val TurnLeft: ImageVector by lazy {
        icon("TurnLeft") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(17f, 20f)
                verticalLineTo(11f)
                curveTo(17f, 8.8f, 15.2f, 7f, 13f, 7f)
                horizontalLineTo(6f)
                moveTo(10f, 3f)
                lineTo(5.5f, 7f)
                lineTo(10f, 11f)
            }
        }
    }

    val TurnRight: ImageVector by lazy {
        icon("TurnRight") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(7f, 20f)
                verticalLineTo(11f)
                curveTo(7f, 8.8f, 8.8f, 7f, 11f, 7f)
                horizontalLineTo(18f)
                moveTo(14f, 3f)
                lineTo(18.5f, 7f)
                lineTo(14f, 11f)
            }
        }
    }

    val TurnStraight: ImageVector by lazy {
        icon("TurnStraight") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 20f)
                verticalLineTo(4.5f)
                moveTo(7.5f, 9f)
                lineTo(12f, 4.5f)
                lineTo(16.5f, 9f)
            }
        }
    }

    val NavigationPin: ImageVector by lazy {
        icon("NavigationPin") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2.5f)
                lineTo(20.5f, 20f)
                lineTo(12f, 16f)
                lineTo(3.5f, 20f)
                close()
            }
        }
    }
}
