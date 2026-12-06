package com.pocoisland.app.core.controller

import org.junit.Assert.*
import org.junit.Test

class OverlayStateTest {
    @Test fun deniedPermissionNeverStarts() {
        val state = reduce(OverlayState(), OverlayEvent.Start(false))
        assertEquals(Phase.STOPPED, state.phase)
        assertNotNull(state.error)
        assertEquals(state, reduce(state, OverlayEvent.Shown))
    }

    @Test fun startsOnlyAfterHostConfirmsAndStopsCleanly() {
        val starting = reduce(OverlayState(), OverlayEvent.Start(true))
        assertEquals(Phase.STARTING, starting.phase)
        val running = reduce(starting, OverlayEvent.Shown)
        assertEquals(Phase.RUNNING, running.phase)
        assertEquals(OverlayState(), reduce(running, OverlayEvent.Stop))
    }

    @Test fun cleanupPreservesFailureUntilUserRetries() {
        val failed = reduce(OverlayState(Phase.RUNNING), OverlayEvent.Failed("Izin dicabut"))
        assertEquals(failed, reduce(failed, OverlayEvent.Destroyed))
        assertNull(reduce(failed, OverlayEvent.Start(true)).error)
    }

    @Test fun delayedShownCannotUndoStop() {
        assertEquals(Phase.STOPPED, reduce(OverlayState(), OverlayEvent.Shown).phase)
    }
}
