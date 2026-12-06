package com.pocoisland.app.core.controller

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object OverlayRuntime {
    private val mutableState = MutableStateFlow(OverlayState())
    val state = mutableState.asStateFlow()

    fun dispatch(event: OverlayEvent) {
        mutableState.update { reduce(it, event) }
    }
}
