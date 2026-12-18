package com.aetherai.app.agent

import com.aetherai.app.data.PhoneActionCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AndroidPhoneCommandCapabilityRouterTest {
    @Test fun mapsSearchRoutesToLocalMapsCapability() {
        assertEquals(
            AndroidPhoneIntentTask.MapsSearch("Melrose Florida"),
            AndroidPhoneCommandCapabilityRouter.resolve(PhoneActionCommand.OpenMaps("Melrose Florida"))
        )
    }

    @Test fun clockRoutesToReadOnlyAlarmListCapability() {
        assertEquals(
            AndroidPhoneIntentTask.ClockAlarms,
            AndroidPhoneCommandCapabilityRouter.resolve(PhoneActionCommand.OpenClock)
        )
    }

    @Test fun callsMessagesAndDeviceMutationsStayOnExistingGuardedPaths() {
        assertNull(AndroidPhoneCommandCapabilityRouter.resolve(PhoneActionCommand.DialNumber("3525550100")))
        assertNull(AndroidPhoneCommandCapabilityRouter.resolve(PhoneActionCommand.SendSms("3525550100", "hello")))
        assertNull(AndroidPhoneCommandCapabilityRouter.resolve(PhoneActionCommand.SetFlashlight(true)))
        assertNull(AndroidPhoneCommandCapabilityRouter.resolve(PhoneActionCommand.RunUiSequence(listOf("tap"))))
    }
}
