package com.aetherai.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.Location
import android.location.LocationManager
import android.provider.Telephony
import android.telephony.SmsManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.Settings
import androidx.core.content.ContextCompat
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DeviceLocationSnapshot(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val provider: String
) {
    fun formattedLine(): String {
        val acc = accuracyMeters?.let { " (±${it.toInt()}m via $provider)" } ?: " (via $provider)"
        return String.format(Locale.US, "%.5f, %.5f%s", latitude, longitude, acc)
    }
}

data class SmsInboxMessage(
    val id: Long,
    val address: String,
    val body: String,
    val timestampMillis: Long,
    val read: Boolean
)

data class PhoneSystemStatus(
    val batteryPercent: Int?,
    val isCharging: Boolean,
    val networkType: String,
    val wifiState: String,
    val bluetoothState: String,
    val ringerMode: String,
    val deviceModel: String,
    val androidRelease: String
) {
    fun formattedSummary(): String {
        val batt = batteryPercent?.let { "$it%${if (isCharging) " (Charging)" else ""}" } ?: "Unknown"
        return "Battery: $batt | Network: $networkType | Wi-Fi: $wifiState | Bluetooth: $bluetoothState | Ringer: $ringerMode | Device: $deviceModel (Android $androidRelease)"
    }
}

sealed class PhoneActionCommand {
    data class DialNumber(val phoneNumber: String) : PhoneActionCommand()
    data class OpenMaps(val query: String) : PhoneActionCommand()
    data object OpenClock : PhoneActionCommand()
    data class OpenEmail(val subjectFilter: String = "") : PhoneActionCommand()
    data class PostToSocial(val platform: String?, val postText: String) : PhoneActionCommand()
    data class OpenSocialSession(val platform: String?) : PhoneActionCommand()
    data class SetFlashlight(val enabled: Boolean) : PhoneActionCommand()
    data object ToggleFlashlight : PhoneActionCommand()
    data class SendSms(val recipient: String, val body: String) : PhoneActionCommand()
    data class ReadTexts(val filterQuery: String = "") : PhoneActionCommand()
    data class ReplyToText(val targetSenderOrNumber: String, val replyBody: String = "") : PhoneActionCommand()
    data class OpenSystemSettings(val action: String, val label: String) : PhoneActionCommand()
    data class SetVolumeAction(val direction: Int, val label: String) : PhoneActionCommand()
    data object CheckSystemStatus : PhoneActionCommand()
    data object CheckLocation : PhoneActionCommand()
    data object CheckClock : PhoneActionCommand()
    data class MediaControl(val action: MediaControlAction) : PhoneActionCommand()
    data object NowPlayingStatus : PhoneActionCommand()
    data object ReadActiveScreen : PhoneActionCommand()
    data class ClickScreenLabel(val label: String) : PhoneActionCommand()
    data class TypeIntoFocusedField(val text: String) : PhoneActionCommand()
    data class ScrollScreen(val forward: Boolean) : PhoneActionCommand()
    data class RunUiSequence(val steps: List<String>) : PhoneActionCommand()
    data class GlobalNavAction(val actionId: Int, val label: String) : PhoneActionCommand()
}

object DeviceCapabilities {
    val locationPermissions: Array<String> = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun hasCallPhonePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
    }

    fun hasContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
    }

    val smsReadSendPermissions: Array<String> = arrayOf(
        Manifest.permission.READ_SMS,
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.SEND_SMS
    )

    fun hasReadSmsPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED

    fun hasSendSmsPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

    fun formatCurrentClock(now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' hh:mm:ss a z", Locale.getDefault())
        return now.format(formatter)
    }

    fun needsClockContext(prompt: String): Boolean {
        val q = prompt.lowercase(Locale.ROOT)
        return listOf("time", "clock", "date", "today", "day of week", "what day", "timezone", "alarm", "timer", "schedule").any { q.contains(it) }
    }

    fun needsLocationContext(prompt: String): Boolean {
        val q = prompt.lowercase(Locale.ROOT)
        return listOf(
            "where am i", "where is", "my location", "current location", "location",
            "gps", "coordinates", "lat", "lon", "nearby", "near me", "close to me",
            "around me", "local", "weather", "forecast", "temperature", "directions",
            "map", "maps", "lake", "park", "restaurant", "gas station", "county", "city"
        ).any { q.contains(it) }
    }

    fun needsSystemStatusContext(prompt: String): Boolean {
        val q = prompt.lowercase(Locale.ROOT)
        return listOf("battery", "charging", "wifi", "wi-fi", "network", "internet", "bluetooth", "ringer", "silent", "vibrate", "phone status", "device info", "android version").any { q.contains(it) }
    }

    fun extractFlashlightCommand(prompt: String): PhoneActionCommand? {
        val q = prompt.trim().lowercase(Locale.ROOT)
        val hasTorchWord = q.contains("flashlight") || q.contains("torch") || q.contains("flash light")
        if (!hasTorchWord) return null
        val turnOff = listOf(
            "turn off", "switch off", "shut off", "cut off", "kill", "disable", "stop",
            "flashlight off", "torch off", "flash light off"
        ).any { q.contains(it) } || q.endsWith(" off")
        val turnOn = listOf(
            "turn on", "switch on", "flip on", "enable", "light up", "activate",
            "flashlight on", "torch on", "flash light on"
        ).any { q.contains(it) } || q.endsWith(" on")
        return when {
            turnOff && !turnOn -> PhoneActionCommand.SetFlashlight(false)
            turnOn && !turnOff -> PhoneActionCommand.SetFlashlight(true)
            else -> PhoneActionCommand.ToggleFlashlight
        }
    }

    private fun findTorchCameraId(cameraManager: CameraManager): String {
        return cameraManager.cameraIdList.firstOrNull { id ->
            val chars = cameraManager.getCameraCharacteristics(id)
            val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            val facing = chars.get(CameraCharacteristics.LENS_FACING)
            hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
        } ?: cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: error("No camera flashlight/torch found on this device.")
    }

    fun setFlashlight(context: Context, enable: Boolean): Result<Boolean> {
        return runCatching {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
                ?: error("Camera service unavailable on this device.")
            val torchCameraId = findTorchCameraId(cameraManager)
            cameraManager.setTorchMode(torchCameraId, enable)
            enable
        }
    }

    fun registerTorchStateListener(
        context: Context,
        onTorchChanged: (Boolean) -> Unit
    ): (() -> Unit)? {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
        val targetId = runCatching { findTorchCameraId(cameraManager) }.getOrNull() ?: return null
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == targetId) {
                    onTorchChanged(enabled)
                }
            }

            override fun onTorchModeUnavailable(cameraId: String) {
                if (cameraId == targetId) {
                    onTorchChanged(false)
                }
            }
        }
        return runCatching<() -> Unit> {
            cameraManager.registerTorchCallback(callback, android.os.Handler(android.os.Looper.getMainLooper()))
            return@runCatching {
                runCatching { cameraManager.unregisterTorchCallback(callback) }
                Unit
            }
        }.getOrNull()
    }

    fun extractDialCommand(prompt: String): PhoneActionCommand.DialNumber? {
        val trimmed = prompt.trim()
        val lower = trimmed.lowercase(Locale.ROOT)
        val isCallIntent = lower.startsWith("call ") || lower.startsWith("dial ") || lower.contains(" phone ") || lower.startsWith("phone ")
        if (!isCallIntent) return null
        val digitsAndPlus = trimmed.filterIndexed { idx, ch ->
            ch.isDigit() || (ch == '+' && idx == trimmed.indexOfFirst { it.isDigit() || it == '+' }) || ch == '-' || ch == ' ' || ch == '(' || ch == ')'
        }.trim()
        val normalized = digitsAndPlus.filter { it.isDigit() || it == '+' }
        return if (normalized.length >= 7) PhoneActionCommand.DialNumber(normalized) else null
    }

    @SuppressLint("MissingPermission")
    fun readCurrentLocation(context: Context): DeviceLocationSnapshot? {
        if (!hasLocationPermission(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = runCatching { lm.getProviders(true) }.getOrDefault(emptyList())
        var best: Location? = null
        var bestProvider = "gps"
        for (p in providers) {
            val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull() ?: continue
            if (best == null || loc.time > best.time + 120_000L || (kotlin.math.abs(loc.time - best.time) <= 120_000L && loc.accuracy < best.accuracy)) {
                best = loc
                bestProvider = p
            }
        }
        val chosen = best ?: return null
        return DeviceLocationSnapshot(
            latitude = chosen.latitude,
            longitude = chosen.longitude,
            accuracyMeters = if (chosen.hasAccuracy()) chosen.accuracy else null,
            provider = chosen.provider ?: bestProvider
        )
    }

    @SuppressLint("MissingPermission")
    suspend fun readCurrentLocationWithFreshFix(context: Context, timeoutMs: Long = 3500L): DeviceLocationSnapshot? {
        val cached = readCurrentLocation(context)
        val now = System.currentTimeMillis()
        if (cached != null) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val lastLoc = lm?.getProviders(true)?.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }?.maxByOrNull { it.time }
            if (lastLoc != null && (now - lastLoc.time) < 120_000L) {
                return cached
            }
        }
        if (!hasLocationPermission(context)) return cached
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return cached
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val preferredProvider = when {
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) -> LocationManager.GPS_PROVIDER
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) -> LocationManager.NETWORK_PROVIDER
                else -> lm.getProviders(true).firstOrNull()
            } ?: return cached
            val freshLoc: Location? = kotlinx.coroutines.withTimeoutOrNull(timeoutMs) {
                kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                    val cancellationSignal = android.os.CancellationSignal()
                    cont.invokeOnCancellation { cancellationSignal.cancel() }
                    runCatching {
                        lm.getCurrentLocation(
                            preferredProvider,
                            cancellationSignal,
                            context.mainExecutor
                        ) { loc ->
                            if (cont.isActive) cont.resumeWith(Result.success(loc))
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resumeWith(Result.success(null))
                    }
                }
            }
            if (freshLoc != null) {
                return DeviceLocationSnapshot(
                    latitude = freshLoc.latitude,
                    longitude = freshLoc.longitude,
                    accuracyMeters = if (freshLoc.hasAccuracy()) freshLoc.accuracy else null,
                    provider = freshLoc.provider ?: preferredProvider
                )
            }
        }
        return cached
    }

    @SuppressLint("MissingPermission")
    fun readSystemStatus(context: Context): PhoneSystemStatus {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else null
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeCaps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val networkType = when {
            activeCaps == null -> "Offline / None"
            activeCaps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            activeCaps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            activeCaps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }

        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wifiState = when (wifiManager?.wifiState) {
            WifiManager.WIFI_STATE_ENABLED -> "Enabled"
            WifiManager.WIFI_STATE_ENABLING -> "Enabling"
            WifiManager.WIFI_STATE_DISABLED -> "Disabled"
            WifiManager.WIFI_STATE_DISABLING -> "Disabling"
            else -> "Unknown"
        }

        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btAdapter = btManager?.adapter
        val bluetoothState = when {
            btAdapter == null -> "Unavailable"
            btAdapter.isEnabled -> "Enabled (${btAdapter.name ?: "Device"})"
            else -> "Disabled"
        }

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMode = when (audioManager?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            AudioManager.RINGER_MODE_NORMAL -> "Normal"
            else -> "Unknown"
        }

        return PhoneSystemStatus(
            batteryPercent = pct,
            isCharging = charging,
            networkType = networkType,
            wifiState = wifiState,
            bluetoothState = bluetoothState,
            ringerMode = ringerMode,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            androidRelease = Build.VERSION.RELEASE ?: "Unknown"
        )
    }

    @SuppressLint("Range")
    fun searchContacts(context: Context, query: String, limit: Int = 5): List<String> {
        if (!hasContactsPermission(context)) return emptyList()
        val trimmed = query.trim()
        val selection = if (trimmed.isNotBlank()) "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?" else null
        val args = if (trimmed.isNotBlank()) arrayOf("%$trimmed%") else null
        val results = mutableListOf<String>()
        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                selection,
                args,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                while (cursor.moveToNext() && results.size < limit) {
                    val name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)).orEmpty()
                    val num = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)).orEmpty()
                    if (name.isNotBlank() || num.isNotBlank()) {
                        results.add("$name: $num")
                    }
                }
            }
        }
        return results
    }

    fun buildDeviceContextMessage(
        context: Context,
        userPrompt: String,
        preFetchedLocation: DeviceLocationSnapshot? = null
    ): String? {
        val wantClock = needsClockContext(userPrompt)
        val wantLoc = needsLocationContext(userPrompt)
        val wantSys = needsSystemStatusContext(userPrompt)
        if (!wantClock && !wantLoc && !wantSys) return null

        val lines = mutableListOf<String>()
        if (wantClock) {
            lines.add("Current Device Clock: ${formatCurrentClock()}")
        }
        if (wantLoc) {
            val loc = preFetchedLocation ?: readCurrentLocation(context)
            if (loc != null) {
                lines.add("Current GPS/Device Location: ${loc.formattedLine()}")
                lines.add("GPS Instruction: Use these exact device coordinates (${String.format(Locale.US, "%.5f, %.5f", loc.latitude, loc.longitude)}) rather than IP geolocation. Never invent or guess coordinates.")
            } else {
                lines.add("Current GPS/Device Location: Unavailable (location permission not granted or GPS fix pending — ask the user to grant Location permission or tap GPS Location; NEVER fabricate coordinates)")
            }
        }
        if (wantSys) {
            lines.add(readSystemStatus(context).formattedSummary())
        }
        return "[Live Phone Hardware Context]\n" + lines.joinToString("\n")
    }

    fun openDialer(context: Context, phoneNumber: String): Boolean {
        val cleaned = phoneNumber.filter { it.isDigit() || it == '+' }
        return runCatching {
            val uri = if (cleaned.isNotBlank()) Uri.parse("tel:$cleaned") else Uri.parse("tel:")
            val intent = Intent(Intent.ACTION_DIAL, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /** Places a call immediately. Callers must confirm with the user first and hold CALL_PHONE. */
    fun placeCall(context: Context, phoneNumber: String): Boolean {
        val cleaned = phoneNumber.filter { it.isDigit() || it == '+' }
        if (cleaned.isBlank() || !hasCallPhonePermission(context)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$cleaned")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun readSmsInbox(context: Context, limit: Int = 12, filterQuery: String = ""): List<SmsInboxMessage> {
        if (!hasReadSmsPermission(context)) return emptyList()
        val results = mutableListOf<SmsInboxMessage>()
        val cleanFilter = filterQuery.trim().lowercase(Locale.ROOT)
        runCatching {
            val cursor = context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(
                    Telephony.Sms._ID,
                    Telephony.Sms.ADDRESS,
                    Telephony.Sms.BODY,
                    Telephony.Sms.DATE,
                    Telephony.Sms.READ
                ),
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )
            cursor?.use { c ->
                val idIdx = c.getColumnIndex(Telephony.Sms._ID)
                val addrIdx = c.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIdx = c.getColumnIndex(Telephony.Sms.BODY)
                val dateIdx = c.getColumnIndex(Telephony.Sms.DATE)
                val readIdx = c.getColumnIndex(Telephony.Sms.READ)
                while (c.moveToNext() && results.size < limit) {
                    val id = if (idIdx >= 0) c.getLong(idIdx) else results.size.toLong()
                    val addr = if (addrIdx >= 0) c.getString(addrIdx).orEmpty() else ""
                    val body = if (bodyIdx >= 0) c.getString(bodyIdx).orEmpty() else ""
                    val date = if (dateIdx >= 0) c.getLong(dateIdx) else 0L
                    val isRead = if (readIdx >= 0) c.getInt(readIdx) != 0 else true
                    if (cleanFilter.isNotBlank() &&
                        !addr.lowercase(Locale.ROOT).contains(cleanFilter) &&
                        !body.lowercase(Locale.ROOT).contains(cleanFilter)
                    ) {
                        continue
                    }
                    results.add(SmsInboxMessage(id, addr, body, date, isRead))
                }
            }
        }
        return results
    }

    /** Sends a direct SMS via SmsManager. Caller must obtain explicit user confirmation first. */
    fun sendDirectSms(context: Context, phoneNumber: String, messageBody: String): Result<String> {
        val cleaned = phoneNumber.filter { it.isDigit() || it == '+' }
        if (cleaned.length < 3) {
            return Result.failure(IllegalArgumentException("Enter a valid recipient phone number."))
        }
        if (messageBody.isBlank()) {
            return Result.failure(IllegalArgumentException("Message text cannot be empty."))
        }
        if (!hasSendSmsPermission(context)) {
            return Result.failure(SecurityException("SEND_SMS permission is not granted (check App info → Allow restricted settings on sideloaded builds)."))
        }
        return runCatching {
            val smsManager: SmsManager? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            requireNotNull(smsManager) { "SMS service unavailable on this device." }
            val parts = smsManager.divideMessage(messageBody)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(cleaned, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(cleaned, null, messageBody, null, null)
            }
            "Sent SMS to $cleaned."
        }
    }

    fun openSmsComposer(context: Context, phoneNumber: String = "", body: String = ""): Boolean {
        return runCatching {
            val uri = Uri.parse("smsto:${phoneNumber.filter { it.isDigit() || it == '+' }}")
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                if (body.isNotBlank()) putExtra("sms_body", body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openClockApp(context: Context): Boolean {
        return runCatching {
            val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openMapsSearch(context: Context, queryOrCoords: String): Boolean {
        val q = queryOrCoords.trim()
        if (q.isBlank()) return false
        return runCatching {
            val uri = Uri.parse("geo:0,0?q=${Uri.encode(q)}")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openSystemSettings(context: Context, action: String = Settings.ACTION_SETTINGS): Boolean {
        return runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun adjustVolume(context: Context, direction: Int = AudioManager.ADJUST_SAME): String {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return "Audio service unavailable"
        runCatching {
            audioManager.adjustStreamVolume(AudioManager.STREAM_RING, direction, AudioManager.FLAG_SHOW_UI)
        }
        return when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            AudioManager.RINGER_MODE_NORMAL -> "Normal"
            else -> "Updated"
        }
    }

    @SuppressLint("MissingPermission")
    fun vibratePulse(context: Context, durationMs: Long = 120L): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vib?.vibrate(durationMs)
            }
            true
        }.getOrDefault(false)
    }

    fun parseVoiceOrTextPhoneCommand(prompt: String): PhoneActionCommand? {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return null
        val lower = trimmed.lowercase(Locale.ROOT)

        // 1. Flashlight / Torch
        extractFlashlightCommand(trimmed)?.let { return it }

        // 2. Phone Call / Dialer (number or contact name)
        extractDialCommand(trimmed)?.let { return it }
        if (lower.startsWith("call ") || lower.startsWith("dial ")) {
            val targetName = trimmed
                .removePrefix("call ").removePrefix("Call ")
                .removePrefix("dial ").removePrefix("Dial ")
                .trim()
            if (targetName.isNotBlank()) {
                return PhoneActionCommand.DialNumber("CONTACT:$targetName")
            }
        }
        if (lower == "open dialer" || lower == "open phone" || lower == "phone dialer") {
            return PhoneActionCommand.DialNumber("")
        }

        // 3. Read / check / reply / send SMS & text messages
        if (lower == "check texts" || lower == "check text messages" || lower == "read texts" ||
            lower == "read text messages" || lower == "check sms" || lower == "read sms" ||
            lower == "unread texts" || lower == "incoming texts"
        ) {
            return PhoneActionCommand.ReadTexts("")
        }
        if (lower.startsWith("check texts from ") || lower.startsWith("read texts from ") || lower.startsWith("texts from ")) {
            val filter = trimmed
                .removePrefix("check texts from ").removePrefix("Check texts from ")
                .removePrefix("read texts from ").removePrefix("Read texts from ")
                .removePrefix("texts from ").removePrefix("Texts from ")
                .trim()
            return PhoneActionCommand.ReadTexts(filter)
        }
        if (lower.startsWith("reply to ")) {
            val rest = trimmed.removePrefix("reply to ").removePrefix("Reply to ").trim()
            val colonIdx = rest.indexOf(':')
            if (colonIdx > 0) {
                val target = rest.substring(0, colonIdx).trim()
                val body = rest.substring(colonIdx + 1).trim()
                return PhoneActionCommand.ReplyToText(target, body)
            }
            return PhoneActionCommand.ReplyToText(rest, "")
        }
        if (lower.startsWith("text ") || lower.startsWith("send text") || lower.startsWith("send sms") || lower == "open messages" || lower == "open sms") {
            val withoutPrefix = trimmed
                .removePrefix("send text to ").removePrefix("Send text to ")
                .removePrefix("send sms to ").removePrefix("Send sms to ")
                .removePrefix("text ").removePrefix("Text ")
            val digits = withoutPrefix.takeWhile { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }.filter { it.isDigit() || it == '+' }
            val body = if (digits.isNotBlank()) {
                withoutPrefix.dropWhile { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }.trim()
            } else {
                ""
            }
            if (digits.isBlank()) {
                val afterTo = withoutPrefix.removePrefix("to ").removePrefix("To ").trim()
                if (afterTo.isNotBlank()) {
                    return PhoneActionCommand.SendSms("CONTACT_RAW:$afterTo", "")
                }
            }
            return PhoneActionCommand.SendSms(digits, body)
        }

        // 4. Maps / Navigation / Directions
        if (lower.startsWith("navigate to ") || lower.startsWith("directions to ") || lower.startsWith("open maps to ") || lower == "open maps") {
            val query = trimmed
                .removePrefix("navigate to ").removePrefix("Navigate to ")
                .removePrefix("directions to ").removePrefix("Directions to ")
                .removePrefix("open maps to ").removePrefix("Open maps to ")
                .removePrefix("open maps").removePrefix("Open maps")
                .trim()
            return PhoneActionCommand.OpenMaps(query.ifBlank { "nearby" })
        }

        // 5. Alarms & Clock app
        if (lower == "open email" || lower == "open mail" || lower == "open inbox" || lower == "check email" || lower == "read email") {
            return PhoneActionCommand.OpenEmail()
        }
                SocialHubHelper.parseSocialPostCommand(trimmed)?.let { (platform, body) ->
            return PhoneActionCommand.PostToSocial(platform, body)
        }
        if (lower == "open social" || lower == "open social media" || lower == "social login" || lower == "login to social media") {
            return PhoneActionCommand.OpenSocialSession(null)
        }
        if (lower == "open email" || lower == "open mail" || lower == "open inbox" || lower == "check email" || lower == "read email") {
            return PhoneActionCommand.OpenEmail()
        }
        if (lower == "open clock" || lower == "open alarm" || lower == "open alarms" || lower.startsWith("set alarm") || lower.startsWith("set an alarm") || lower.startsWith("set a timer")) {
            return PhoneActionCommand.OpenClock
        }

        // 6. System Settings shortcuts (Wi-Fi, Bluetooth, Location, Settings)
        when {
            lower == "open wifi settings" || lower == "open wi-fi settings" || lower == "wifi settings" ->
                return PhoneActionCommand.OpenSystemSettings(Settings.ACTION_WIFI_SETTINGS, "Wi-Fi Settings")
            lower == "open bluetooth settings" || lower == "bluetooth settings" ->
                return PhoneActionCommand.OpenSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth Settings")
            lower == "open location settings" || lower == "location settings" || lower == "gps settings" ->
                return PhoneActionCommand.OpenSystemSettings(Settings.ACTION_LOCATION_SOURCE_SETTINGS, "Location / GPS Settings")
            lower == "open settings" || lower == "open phone settings" ->
                return PhoneActionCommand.OpenSystemSettings(Settings.ACTION_SETTINGS, "Phone Settings")
        }

        // 7. Volume / Ringer controls
        when {
            lower.contains("volume up") || lower.contains("turn up volume") || lower.contains("increase volume") ->
                return PhoneActionCommand.SetVolumeAction(AudioManager.ADJUST_RAISE, "Raised volume")
            lower.contains("volume down") || lower.contains("turn down volume") || lower.contains("decrease volume") ->
                return PhoneActionCommand.SetVolumeAction(AudioManager.ADJUST_LOWER, "Lowered volume")
            lower == "mute phone" || lower == "silence phone" || lower == "mute ringer" ->
                return PhoneActionCommand.SetVolumeAction(AudioManager.ADJUST_MUTE, "Muted ringer")
            lower == "unmute phone" || lower == "unmute ringer" ->
                return PhoneActionCommand.SetVolumeAction(AudioManager.ADJUST_UNMUTE, "Unmuted ringer")
        }

        // 7b. Media Playback & Now Playing controls (requires conscious opt-in in Deep Phone Control)
        when {
            lower == "pause music" || lower == "pause media" || lower == "pause playback" || lower == "pause audio" ->
                return PhoneActionCommand.MediaControl(MediaControlAction.PAUSE)
            lower == "play music" || lower == "resume music" || lower == "resume playback" || lower == "play media" ->
                return PhoneActionCommand.MediaControl(MediaControlAction.PLAY)
            lower == "play pause" || lower == "toggle playback" || lower == "play/pause" ->
                return PhoneActionCommand.MediaControl(MediaControlAction.PLAY_PAUSE)
            lower == "next track" || lower == "next song" || lower == "skip track" || lower == "skip song" ->
                return PhoneActionCommand.MediaControl(MediaControlAction.NEXT)
            lower == "previous track" || lower == "previous song" || lower == "last song" ->
                return PhoneActionCommand.MediaControl(MediaControlAction.PREVIOUS)
            lower == "stop music" || lower == "stop playback" || lower == "stop media" ->
                return PhoneActionCommand.MediaControl(MediaControlAction.STOP)
            lower == "what is playing" || lower == "what's playing" || lower == "now playing" ->
                return PhoneActionCommand.NowPlayingStatus
        }

        // 7c. Screen UI & Accessibility Controls (locked OFF by default; requires armed timed session)
        when {
            lower == "read screen" || lower == "inspect screen" || lower == "what is on screen" || lower == "what's on my screen" ->
                return PhoneActionCommand.ReadActiveScreen
            lower.startsWith("tap ") || lower.startsWith("click ") -> {
                val target = trimmed.removePrefix("tap ").removePrefix("Tap ")
                    .removePrefix("click ").removePrefix("Click ").trim()
                if (target.isNotBlank()) return PhoneActionCommand.ClickScreenLabel(target)
            }
            lower.startsWith("type on screen ") || lower.startsWith("enter text ") -> {
                val payload = trimmed.removePrefix("type on screen ").removePrefix("Type on screen ")
                    .removePrefix("enter text ").removePrefix("Enter text ").trim()
                if (payload.isNotBlank()) return PhoneActionCommand.TypeIntoFocusedField(payload)
            }
            lower == "scroll down" || lower == "scroll forward" || lower == "scroll up" || lower == "scroll backward" ->
                return PhoneActionCommand.ScrollScreen(forward = lower == "scroll down" || lower == "scroll forward")
            lower.startsWith("ui sequence ") -> {
                val rawSteps = trimmed.removePrefix("ui sequence ").removePrefix("UI sequence ")
                    .split("->").map { it.trim() }.filter { it.isNotEmpty() }.take(4)
                if (rawSteps.isNotEmpty()) return PhoneActionCommand.RunUiSequence(rawSteps)
            }
            lower == "go back" || lower == "press back" ->
                return PhoneActionCommand.GlobalNavAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK, "Back")
            lower == "go home" || lower == "press home" ->
                return PhoneActionCommand.GlobalNavAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME, "Home")
            lower == "open recents" || lower == "show recent apps" ->
                return PhoneActionCommand.GlobalNavAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_RECENTS, "Recents")
        }

        // 8. Direct status queries
        when {
            lower == "check battery" || lower == "battery status" || lower == "phone status" || lower == "check phone status" ->
                return PhoneActionCommand.CheckSystemStatus
            lower == "where am i" || lower == "my location" || lower == "current location" || lower == "gps location" ->
                return PhoneActionCommand.CheckLocation
            lower == "what time is it" || lower == "current time" || lower == "check clock" ->
                return PhoneActionCommand.CheckClock
        }

        return null
    }

    fun resolveContactPhone(context: Context, nameQuery: String): Pair<String, String>? {
        val cleanedName = nameQuery.trim()
            .removePrefix("to ").removePrefix("To ")
            .trim()
        if (cleanedName.isBlank()) return null
        if (!hasContactsPermission(context)) return null
        val matches = searchContacts(context, cleanedName, 5)
        for (entry in matches) {
            val parts = entry.split(":")
            if (parts.size >= 2) {
                val displayName = parts[0].trim()
                val rawNum = parts.drop(1).joinToString(":").trim()
                val digits = rawNum.filter { it.isDigit() || it == '+' }
                if (digits.length >= 3) {
                    return displayName to digits
                }
            }
        }
        return null
    }

    fun resolveContactAndBodyFromRaw(context: Context, rawText: String): Pair<Pair<String, String>, String>? {
        val trimmed = rawText.trim()
        if (trimmed.isBlank() || !hasContactsPermission(context)) return null
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        val maxPrefixWords = minOf(words.size, 4)
        for (count in maxPrefixWords downTo 1) {
            val candidateName = words.take(count).joinToString(" ")
            val match = resolveContactPhone(context, candidateName)
            if (match != null) {
                val remainingBody = words.drop(count).joinToString(" ").trim()
                return match to remainingBody
            }
        }
        return null
    }

    fun openEmailApp(context: Context): Boolean {
        val mailIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_EMAIL)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(mailIntent) }.isSuccess) return true
        val sendToMail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(sendToMail) }.isSuccess
    }



    data class InstalledAppChoice(
        val packageName: String,
        val label: String
    )

    fun findInstalledAppsByPackages(context: Context, candidatePackages: List<String>): List<InstalledAppChoice> {
        val pm = context.packageManager
        val found = mutableListOf<InstalledAppChoice>()
        for (pkg in candidatePackages.distinct()) {
            val launchIntent = pm.getLaunchIntentForPackage(pkg) ?: continue
            val appLabel = runCatching {
                val ai = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(ai).toString()
            }.getOrDefault(pkg)
            found.add(InstalledAppChoice(packageName = pkg, label = appLabel))
        }
        return found
    }

    fun findInstalledAppsByAction(context: Context, intent: Intent): List<InstalledAppChoice> {
        val pm = context.packageManager
        val resolved = runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
        return resolved.mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
            InstalledAppChoice(packageName = pkg, label = label)
        }.distinctBy { it.packageName }
    }

    fun launchPackageApp(context: Context, packageName: String): Boolean = runCatching {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        true
    }.getOrDefault(false)

    val notebookPackages = listOf(
        "com.google.android.keep",
        "com.samsung.android.app.notes",
        "md.obsidian",
        "notion.id",
        "com.joplinapp.joplin",
        "com.evernote",
        "com.microsoft.office.onenote",
        "org.standardnotes",
        "com.automattic.simplenote",
        "com.oneplus.note",
        "com.miui.notes",
        "net.gsantner.markor"
    )

    val terminalPackages = listOf(
        "com.termux",
        "jackpal.androidterm",
        "com.sonelli.juicessh",
        "com.server.auditor.ssh.client",
        "org.connectbot",
        "com.offsec.nethunter",
        "tech.ula",
        "com.foxdebug.acode",
        "com.foxdebug.acodefree",
        "io.spck"
    )

    val officePackages = listOf(
        "com.google.android.apps.docs.editors.docs",
        "com.google.android.apps.docs.editors.sheets",
        "com.google.android.apps.docs.editors.slides",
        "com.google.android.apps.docs",
        "com.microsoft.office.officehubrow",
        "com.microsoft.office.word",
        "com.microsoft.office.excel",
        "com.microsoft.office.powerpoint",
        "cn.wps.moffice_eng",
        "com.mobisystems.office",
        "org.libreoffice.impress",
        "com.collabora.libreoffice",
        "com.infraware.office.link"
    )

    fun openFileManagerApp(context: Context): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val fallback = Intent(Intent.ACTION_VIEW).apply {
            data = android.net.Uri.parse("content://com.android.externalstorage.documents/root/primary")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chosen = if (intent.resolveActivity(context.packageManager) != null) intent else fallback
        context.startActivity(Intent.createChooser(chosen, "Open Files").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)

    fun openCalendarApp(context: Context): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALENDAR)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openCalculatorApp(context: Context): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALCULATOR)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openBrowserSearch(context: Context, query: String = "https://scholar.google.com"): Boolean = runCatching {
        val url = if (query.startsWith("http://") || query.startsWith("https://")) {
            query
        } else {
            "https://www.google.com/search?q=" + android.net.Uri.encode(query)
        }
        val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
