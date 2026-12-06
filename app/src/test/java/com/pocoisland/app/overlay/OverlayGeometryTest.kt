package com.pocoisland.app.overlay

import com.pocoisland.app.core.model.Calibration
import org.junit.Assert.*
import org.junit.Test

class OverlayGeometryTest {
    @Test fun portraitCameraKeepsSixDpCalibration() {
        assertEquals(
            OverlayBounds(330, 18, 420, 120),
            overlayBounds(Calibration(offsetY = 6, belowStatusBar = false),
                DisplayArea(1080, 2400, 3f, topInset = 100, cutoutCenter = CutoutCenter(540, 50))),
        )
    }

    @Test fun landscapeLeftFollowsCutoutAndRotatesTouchBounds() {
        assertEquals(
            OverlayBounds(12, 440, 80, 280, contentRotation = 270),
            overlayBounds(Calibration(offsetX = 10, offsetY = 6, belowStatusBar = false),
                DisplayArea(2400, 1080, 2f, leftInset = 80, topInset = 48, rightInset = 60,
                    rotationDegrees = 90, cutoutCenter = CutoutCenter(50, 600))),
        )
    }

    @Test fun landscapeRightFollowsCutoutAndRotatesManualOffset() {
        assertEquals(
            OverlayBounds(2308, 360, 80, 280, contentRotation = 90),
            overlayBounds(Calibration(offsetX = 10, offsetY = 6, belowStatusBar = false),
                DisplayArea(2400, 1080, 2f, leftInset = 60, topInset = 48, rightInset = 80,
                    rotationDegrees = 270, cutoutCenter = CutoutCenter(2350, 480))),
        )
    }

    @Test fun reversePortraitFollowsBottomCameraEdge() {
        assertEquals(
            OverlayBounds(420, 2308, 280, 80, contentRotation = 180),
            overlayBounds(Calibration(offsetX = 10, offsetY = 6, belowStatusBar = false),
                DisplayArea(1080, 2400, 2f, topInset = 80, bottomInset = 120,
                    rotationDegrees = 180, cutoutCenter = CutoutCenter(580, 2350))),
        )
    }

    @Test fun belowStatusBarFallbackStaysHorizontalInsideSafeArea() {
        assertEquals(
            OverlayBounds(1070, 60, 280, 80),
            overlayBounds(Calibration(offsetY = 6),
                DisplayArea(2400, 1080, 2f, leftInset = 80, topInset = 48, rightInset = 60,
                    rotationDegrees = 90, cutoutCenter = CutoutCenter(50, 600))),
        )
    }

    @Test fun missingCutoutUsesCenterOfRotatedCameraEdge() {
        assertEquals(
            OverlayBounds(12, 400, 80, 280, contentRotation = 270),
            overlayBounds(Calibration(offsetY = 6, belowStatusBar = false),
                DisplayArea(2400, 1080, 2f, rotationDegrees = 90)),
        )
    }

    @Test fun invalidCutoutCenterFallsBackWithoutLeavingScreen() {
        assertEquals(
            overlayBounds(Calibration(belowStatusBar = false), DisplayArea(1080, 2400, 2f)),
            overlayBounds(Calibration(belowStatusBar = false),
                DisplayArea(1080, 2400, 2f, cutoutCenter = CutoutCenter(-10, 5000))),
        )
    }

    @Test fun rotatedWindowsStayBoundedOnTinyScreensAndExtremeOffsets() {
        for (rotation in listOf(0, 90, 180, 270)) {
            for ((screenWidth, screenHeight) in listOf(100 to 40, 1080 to 2400, 2400 to 1080)) {
                for (offset in listOf(-1000, 1000)) {
                    val bounds = overlayBounds(Calibration(offset, 1000, 1000, 1000, false),
                        DisplayArea(screenWidth, screenHeight, 4f,
                            leftInset = 500, topInset = 500, rightInset = 500, bottomInset = 500,
                            rotationDegrees = rotation))
                    assertTrue(bounds.x >= 0 && bounds.y >= 0)
                    assertTrue(bounds.width > 0 && bounds.height > 0)
                    assertTrue(bounds.x + bounds.width <= screenWidth)
                    assertTrue(bounds.y + bounds.height <= screenHeight)
                }
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidRotationIsRejected() {
        overlayBounds(Calibration(), DisplayArea(100, 100, 1f, rotationDegrees = 45))
    }

    @Test fun centersUsingDensityAndSafeInsets() {
        assertEquals(
            OverlayBounds(400, 104, 280, 80),
            overlayBounds(Calibration(), DisplayArea(1080, 2400, 2f, topInset = 80)),
        )
    }

    @Test fun manualCameraModeCanRequestTopEdge() {
        val bounds = overlayBounds(
            Calibration(offsetY = 0, belowStatusBar = false),
            DisplayArea(1080, 2400, 3f, topInset = 120),
        )
        assertEquals(0, bounds.y)
    }

    @Test fun boundsStayInsidePortraitLandscapeAndTinyDisplays() {
        for (display in listOf(
            DisplayArea(1080, 2400, 3f, topInset = 100, bottomInset = 80),
            DisplayArea(2400, 1080, 3f, leftInset = 100, rightInset = 80),
            DisplayArea(100, 40, 4f, topInset = 30),
        )) {
            for (x in listOf(-1000, 0, 1000)) {
                val bounds = overlayBounds(Calibration(x, 1000, 1000, 1000), display)
                assertTrue(bounds.x >= display.leftInset)
                assertTrue(bounds.y >= display.topInset)
                assertTrue(bounds.width > 0 && bounds.height > 0)
                assertTrue(bounds.x + bounds.width <= display.width - display.rightInset)
                assertTrue(bounds.y + bounds.height <= display.height - display.bottomInset)
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidDensityIsRejected() {
        overlayBounds(Calibration(), DisplayArea(100, 100, Float.NaN))
    }

    @Test fun corruptInsetsCannotCreateAnInvalidWindow() {
        val bounds = overlayBounds(Calibration(), DisplayArea(100, 100, 1f, 500, 500, 500, 500))
        assertEquals(OverlayBounds(99, 99, 1, 1), bounds)
    }
}
