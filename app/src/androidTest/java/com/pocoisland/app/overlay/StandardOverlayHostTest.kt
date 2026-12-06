package com.pocoisland.app.overlay

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.Assert.assertThrows
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 30)
class StandardOverlayHostTest {
    @Test fun screenBroadcastsCannotBeSpoofedByAnApp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        for (action in listOf(Intent.ACTION_SCREEN_OFF, Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT)) {
            assertThrows(SecurityException::class.java) {
                context.sendBroadcast(Intent(action).setPackage(context.packageName))
            }
        }
    }

    @Test fun canCreateHostFromContextWithoutDisplay() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            val host = StandardOverlayHost(
                instrumentation.targetContext.applicationContext,
                onStop = {},
                onFailure = { throw it },
            )
            host.hide()
        }
    }
}
