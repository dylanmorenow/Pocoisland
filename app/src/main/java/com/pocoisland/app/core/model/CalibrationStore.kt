package com.pocoisland.app.core.model

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.calibrationDataStore by preferencesDataStore("calibration")

class CalibrationStore(context: Context) {
    private val store = context.applicationContext.calibrationDataStore
    private val x = intPreferencesKey("x_dp")
    private val y = intPreferencesKey("y_dp")
    private val width = intPreferencesKey("width_dp")
    private val height = intPreferencesKey("height_dp")
    private val below = booleanPreferencesKey("below_status_bar")

    val calibration = store.data.map { values ->
        val defaults = Calibration()
        Calibration(
            values[x] ?: defaults.offsetX,
            values[y] ?: defaults.offsetY,
            values[width] ?: defaults.width,
            values[height] ?: defaults.height,
            values[below] ?: defaults.belowStatusBar,
        ).bounded()
    }

    suspend fun save(calibration: Calibration) {
        val bounded = calibration.bounded()
        store.edit {
            it[x] = bounded.offsetX
            it[y] = bounded.offsetY
            it[width] = bounded.width
            it[height] = bounded.height
            it[below] = bounded.belowStatusBar
        }
    }
}
