package com.pocoisland.app.overlay

import com.pocoisland.app.core.model.Calibration
import kotlin.math.roundToInt

data class DisplayArea(
    val width: Int,
    val height: Int,
    val density: Float,
    val leftInset: Int = 0,
    val topInset: Int = 0,
    val rightInset: Int = 0,
    val bottomInset: Int = 0,
    val rotationDegrees: Int = 0,
    val cutoutCenter: CutoutCenter? = null,
)

data class CutoutCenter(val x: Int, val y: Int)

data class OverlayBounds(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val contentRotation: Int = 0,
)

fun overlayBounds(calibration: Calibration, display: DisplayArea): OverlayBounds {
    require(display.width > 0 && display.height > 0)
    require(display.density.isFinite() && display.density > 0)
    require(display.rotationDegrees in 0..270 && display.rotationDegrees % 90 == 0)
    val config = calibration.bounded()
    fun pixels(dp: Int) = (dp * display.density).roundToInt()
    val cameraMode = !config.belowStatusBar
    val rotation = if (cameraMode) display.rotationDegrees else 0
    // Only camera mode requests the cutout edge; the fallback keeps all safe insets.
    val left = (if (cameraMode && rotation == 90) 0 else display.leftInset).coerceIn(0, display.width - 1)
    val right = (display.width - if (cameraMode && rotation == 270) 0 else display.rightInset)
        .coerceIn(left + 1, display.width)
    val top = (if (cameraMode && rotation == 0) 0 else display.topInset).coerceIn(0, display.height - 1)
    val bottom = (display.height - if (cameraMode && rotation == 180) 0 else display.bottomInset)
        .coerceIn(top + 1, display.height)
    val vertical = rotation == 90 || rotation == 270
    val width = pixels(if (vertical) config.height else config.width).coerceIn(1, right - left)
    val height = pixels(if (vertical) config.width else config.height).coerceIn(1, bottom - top)
    val camera = display.cutoutCenter?.takeIf {
        cameraMode && it.x in 0 until display.width && it.y in 0 until display.height
    }
    val centerX = camera?.x ?: (left + (right - left) / 2)
    val centerY = camera?.y ?: (top + (bottom - top) / 2)
    val alongEdge = pixels(config.offsetX)
    val fromEdge = pixels(config.offsetY)
    val x = when (rotation) {
        90 -> left + fromEdge
        180 -> centerX - width / 2 - alongEdge
        270 -> right - width - fromEdge
        else -> centerX - width / 2 + alongEdge
    }
    val y = when (rotation) {
        90 -> centerY - height / 2 - alongEdge
        180 -> bottom - height - fromEdge
        270 -> centerY - height / 2 + alongEdge
        else -> top + fromEdge
    }
    return OverlayBounds(
        x = x.coerceIn(left, right - width),
        y = y.coerceIn(top, bottom - height),
        width = width,
        height = height,
        contentRotation = (360 - rotation) % 360,
    )
}
