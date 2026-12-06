package com.pocoisland.app.core.model

data class Calibration(
    val offsetX: Int = 0,
    val offsetY: Int = 12,
    val width: Int = 140,
    val height: Int = 40,
    val belowStatusBar: Boolean = true,
) {
    fun bounded() = copy(
        offsetX = offsetX.coerceIn(-160, 160),
        offsetY = offsetY.coerceIn(0, 240),
        width = width.coerceIn(80, 240),
        height = height.coerceIn(24, 72),
    )
}
