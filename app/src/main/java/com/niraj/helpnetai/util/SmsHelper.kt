package com.niraj.helpnetai.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.widget.Toast

object SmsHelper {

    /**
     * Send SOS SMS with location to a list of phone numbers.
     * Falls back to SMS Intent if SmsManager fails.
     */
    fun sendSOSSms(
        context: Context,
        phoneNumbers: List<String>,
        latitude: Double,
        longitude: Double,
        onComplete: (successCount: Int, failCount: Int) -> Unit
    ) {
        val message = buildSOSMessage(latitude, longitude)
        var successCount = 0
        var failCount = 0

        if (phoneNumbers.isEmpty()) {
            onComplete(0, 0)
            return
        }

        try {
            @Suppress("DEPRECATION")
            val smsManager = SmsManager.getDefault()

            for (phone in phoneNumbers) {
                try {
                    val parts = smsManager.divideMessage(message)
                    smsManager.sendMultipartTextMessage(phone, null, parts, null, null)
                    successCount++
                } catch (e: Exception) {
                    failCount++
                    // Try fallback for this number
                    try {
                        sendSmsFallback(context, phone, message)
                    } catch (_: Exception) {
                        // Fallback also failed
                    }
                }
            }
        } catch (e: Exception) {
            // SmsManager not available, use intent for first number
            if (phoneNumbers.isNotEmpty()) {
                sendSmsFallback(context, phoneNumbers.first(), message)
                successCount = 1
                failCount = phoneNumbers.size - 1
            }
        }

        onComplete(successCount, failCount)
    }

    /**
     * Fallback: Open SMS app with pre-filled message
     */
    private fun sendSmsFallback(context: Context, phone: String, message: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("sms:$phone")
            putExtra("sms_body", message)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    /**
     * Build the SOS message with Google Maps link
     */
    private fun buildSOSMessage(latitude: Double, longitude: Double): String {
        return "🚨 EMERGENCY SOS! I need help!\n\n" +
                "📍 My current location:\n" +
                "https://maps.google.com/?q=$latitude,$longitude\n\n" +
                "Please send help immediately!\n\n" +
                "— Sent via HelpNet Emergency App"
    }

    /**
     * Make an emergency phone call
     */
    fun makeEmergencyCall(context: Context, phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: SecurityException) {
            // Fallback to dial intent (doesn't need permission)
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    }

    /**
     * Open dialer with number pre-filled (doesn't require CALL_PHONE permission)
     */
    fun openDialer(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        context.startActivity(intent)
    }
}
