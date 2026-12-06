package com.pocoisland.app.core.controller

enum class Phase { STOPPED, STARTING, RUNNING }

data class OverlayState(val phase: Phase = Phase.STOPPED, val error: String? = null)

sealed interface OverlayEvent {
    data class Start(val hasPermission: Boolean) : OverlayEvent
    data object Shown : OverlayEvent
    data object Stop : OverlayEvent
    data object Destroyed : OverlayEvent
    data class Failed(val message: String) : OverlayEvent
}

fun reduce(state: OverlayState, event: OverlayEvent): OverlayState = when (event) {
    is OverlayEvent.Start -> if (event.hasPermission) {
        OverlayState(Phase.STARTING)
    } else {
        OverlayState(error = "Izin tampil di atas aplikasi lain belum diberikan.")
    }
    OverlayEvent.Shown -> if (state.phase == Phase.STARTING) OverlayState(Phase.RUNNING) else state
    OverlayEvent.Stop -> OverlayState()
    OverlayEvent.Destroyed -> state.copy(phase = Phase.STOPPED)
    is OverlayEvent.Failed -> OverlayState(error = event.message)
}
