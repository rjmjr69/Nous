package com.aetherai.app

import com.aetherai.app.data.DeviceCapabilities
import com.aetherai.app.data.PhoneActionCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class DeviceCapabilitiesTest {
    @Test
    fun detectsClockAndLocationPrompts() {
        assertTrue(DeviceCapabilities.needsClockContext("What time is it right now?"))
        assertTrue(DeviceCapabilities.needsLocationContext("Where am I and what is nearby?"))
        assertFalse(DeviceCapabilities.needsClockContext("Explain quantum entanglement"))
        assertFalse(DeviceCapabilities.needsLocationContext("Write a Kotlin function"))
    }

    @Test
    fun extractsDialNumberFromCallPrompt() {
        val cmd = DeviceCapabilities.extractDialCommand("call 352-555-0199")
        assertNotNull(cmd)
        assertEquals(PhoneActionCommand.DialNumber("3525550199"), cmd)
        assertNull(DeviceCapabilities.extractDialCommand("tell me about phone batteries"))
    }

    @Test
    fun formatsDeviceClock() {
        val dt = ZonedDateTime.of(2026, 11, 26, 12, 17, 0, 0, ZoneId.of("America/New_York"))
        val formatted = DeviceCapabilities.formatCurrentClock(dt)
        assertTrue(formatted.contains("November 26, 2026"))
    }

    @Test
    fun extractsFlashlightCommands() {
        assertEquals(PhoneActionCommand.SetFlashlight(true), DeviceCapabilities.extractFlashlightCommand("turn on the flashlight please"))
        assertEquals(PhoneActionCommand.SetFlashlight(true), DeviceCapabilities.extractFlashlightCommand("flashlight on"))
        assertEquals(PhoneActionCommand.SetFlashlight(false), DeviceCapabilities.extractFlashlightCommand("turn off torch"))
        assertEquals(PhoneActionCommand.SetFlashlight(false), DeviceCapabilities.extractFlashlightCommand("flashlight off"))
        assertEquals(PhoneActionCommand.ToggleFlashlight, DeviceCapabilities.extractFlashlightCommand("flashlight"))
        assertNull(DeviceCapabilities.extractFlashlightCommand("what is the weather today"))
    }

    @Test
    fun detectsSystemStatusPrompts() {
        assertTrue(DeviceCapabilities.needsSystemStatusContext("what is my battery level and wifi status?"))
        assertFalse(DeviceCapabilities.needsSystemStatusContext("write a poem about rain"))
    }

    @Test
    fun parsesVoiceCommandsAcrossPhoneFeatures() {
        assertEquals(PhoneActionCommand.SetFlashlight(true), DeviceCapabilities.parseVoiceOrTextPhoneCommand("turn on flashlight"))
        assertEquals(PhoneActionCommand.SetFlashlight(false), DeviceCapabilities.parseVoiceOrTextPhoneCommand("turn off flashlight"))
        assertEquals(PhoneActionCommand.DialNumber("3525550199"), DeviceCapabilities.parseVoiceOrTextPhoneCommand("call 352-555-0199"))
        assertEquals(PhoneActionCommand.OpenClock, DeviceCapabilities.parseVoiceOrTextPhoneCommand("open alarms"))
        assertEquals(PhoneActionCommand.CheckSystemStatus, DeviceCapabilities.parseVoiceOrTextPhoneCommand("check battery"))
        assertEquals(PhoneActionCommand.CheckLocation, DeviceCapabilities.parseVoiceOrTextPhoneCommand("where am i"))
        assertEquals(PhoneActionCommand.CheckClock, DeviceCapabilities.parseVoiceOrTextPhoneCommand("what time is it"))
    }

    @Test
    fun parsesContactNameInVoiceCallAndTextCommands() {
        assertEquals(PhoneActionCommand.DialNumber("CONTACT:John Smith"), DeviceCapabilities.parseVoiceOrTextPhoneCommand("call John Smith"))
        assertEquals(PhoneActionCommand.SendSms("CONTACT_RAW:RJ on my way", ""), DeviceCapabilities.parseVoiceOrTextPhoneCommand("text RJ on my way"))
    }
}
