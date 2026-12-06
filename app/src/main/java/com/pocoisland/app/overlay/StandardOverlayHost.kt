package com.pocoisland.app.overlay

import android.content.Context
import android.annotation.SuppressLint
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.Display
import android.view.WindowInsets
import android.view.WindowManager
import com.pocoisland.app.core.model.Calibration

interface OverlayHost {
    fun show(calibration: Calibration)
    fun hide()
}

class StandardOverlayHost(
    context: Context,
    private val onStop: () -> Unit,
    private val onFailure: (RuntimeException) -> Unit,
) : OverlayHost {
    private val windowContext = if (Build.VERSION.SDK_INT >= 30) {
        val display = checkNotNull(context.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)) {
            "Primary display is unavailable"
        }
        // A Service has no associated display; attach one before creating a window context.
        context.createDisplayContext(display)
            .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
    } else context
    private val manager = windowContext.getSystemService(WindowManager::class.java)
    private var view: IslandView? = null
    private var calibration = Calibration()

    @SuppressLint("RtlHardcoded") // Geometry uses absolute display coordinates, including in RTL locales.
    override fun show(calibration: Calibration) {
        this.calibration = calibration
        val current = view
        if (current != null) {
            update(current)
            return
        }
        val island = IslandView(windowContext).apply { setOnClickListener { onStop() } }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            // Stay below Android's default obscuring-opacity threshold (0.8).
            alpha = 0.79f
            if (Build.VERSION.SDK_INT >= 30) setFitInsetsTypes(0)
            if (Build.VERSION.SDK_INT >= 28) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            applyBounds(this, island)
        }
        island.setOnApplyWindowInsetsListener { _, insets ->
            island.post {
                if (view === island && island.isAttachedToWindow) {
                    try { update(island) } catch (error: RuntimeException) { onFailure(error) }
                }
            }
            insets
        }
        view = island
        try {
            manager.addView(island, params)
        } catch (error: RuntimeException) {
            hide()
            throw error
        }
    }

    private fun applyBounds(params: WindowManager.LayoutParams, island: IslandView) {
        val bounds = overlayBounds(calibration, displayArea())
        params.x = bounds.x
        params.y = bounds.y
        params.width = bounds.width
        params.height = bounds.height
        island.contentRotation = bounds.contentRotation
    }

    private fun update(island: IslandView) {
        val params = island.layoutParams as WindowManager.LayoutParams
        val previous = listOf(params.x, params.y, params.width, params.height)
        applyBounds(params, island)
        if (previous != listOf(params.x, params.y, params.width, params.height)) {
            manager.updateViewLayout(island, params)
        }
    }

    @Suppress("DEPRECATION")
    private fun displayArea(): DisplayArea {
        val density = windowContext.resources.displayMetrics.density
        if (Build.VERSION.SDK_INT >= 30) {
            val metrics = manager.maximumWindowMetrics
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
            )
            val cutout = metrics.windowInsets.displayCutout?.boundingRects?.firstOrNull { !it.isEmpty }
            return DisplayArea(metrics.bounds.width(), metrics.bounds.height(), density,
                insets.left, insets.top, insets.right, insets.bottom,
                rotationDegrees = windowContext.display.rotation * 90,
                cutoutCenter = cutout?.let { CutoutCenter(it.centerX(), it.centerY()) })
        }
        val metrics = DisplayMetrics()
        manager.defaultDisplay.getRealMetrics(metrics)
        val insets = view?.rootWindowInsets
        // shortcut: API 26–29 estimate the first frame; replace with actual WindowInsets on attachment.
        val fallbackTop = (24 * density).toInt()
        return DisplayArea(metrics.widthPixels, metrics.heightPixels, density,
            insets?.stableInsetLeft ?: 0, insets?.stableInsetTop ?: fallbackTop,
            insets?.stableInsetRight ?: 0, insets?.stableInsetBottom ?: 0,
            rotationDegrees = manager.defaultDisplay.rotation * 90)
    }

    override fun hide() {
        val island = view ?: return
        view = null
        island.setOnApplyWindowInsetsListener(null)
        if (island.isAttachedToWindow) {
            try {
                manager.removeViewImmediate(island)
            } catch (_: IllegalArgumentException) {
                // Android may already have removed the window after permission revocation.
            }
        }
    }
}
