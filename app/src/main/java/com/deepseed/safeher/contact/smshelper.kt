package com.deepseed.safeher.contact

import android.content.Context
import android.telephony.SmsManager
import com.deepseed.safeher.location.SosLocation

data class SmsResult(
    val contact: TrustedContact,
    val success: Boolean,
)

fun sendEmergencySms(
    context: Context,
    contacts: List<TrustedContact>,
    location: SosLocation?,
): List<SmsResult> {
    val smsManager = try {
        context.getSystemService(SmsManager::class.java)
    } catch (_: Exception) {
        null
    }

    val locationText = if (location != null) {
        "https://maps.google.com/?q=${location.latitude},${location.longitude}"
    } else {
        "Location unavailable"
    }

    val message = "EMERGENCY. I may be in danger. My current location is: $locationText. " +
            "Please call me immediately and contact authorities if you cannot reach me."

    return contacts.map { contact ->
        val success = try {
            val parts = smsManager?.divideMessage(message)
            if (parts != null && parts.size > 1) {
                smsManager.sendMultipartTextMessage(contact.phoneNumber, null, parts, null, null)
            } else {
                smsManager?.sendTextMessage(contact.phoneNumber, null, message, null, null)
            }
            true
        } catch (_: Exception) {
            false
        }
        SmsResult(contact = contact, success = success)
    }
}