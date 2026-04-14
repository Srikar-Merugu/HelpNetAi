package com.niraj.helpnetai.util

object Constants {

    // Emergency Numbers (India)
    val EMERGENCY_NUMBERS = mapOf(
        "Police" to "100",
        "Fire" to "101",
        "Ambulance" to "102",
        "Disaster" to "108",
        "Women Helpline" to "1091",
        "National Emergency" to "112"
    )

    // Firestore Collection Paths
    const val USERS_COLLECTION = "users"
    const val CONTACTS_COLLECTION = "emergency_contacts"

    // Permission Request Codes
    const val RC_LOCATION = 1001
    const val RC_SMS = 1002
    const val RC_CONTACTS = 1003
    const val RC_PHONE = 1004
    const val RC_NOTIFICATION = 1005
    const val RC_PICK_CONTACT = 2001
    const val RC_GOOGLE_SIGN_IN = 3001

    // SOS Configuration
    const val SOS_HOLD_DURATION_MS = 3000L
    const val SOS_VIBRATION_PATTERN_MS = 200L
    const val LOCATION_UPDATE_INTERVAL_MS = 10000L

    // Safe Walk Default Timer (minutes)
    const val DEFAULT_SAFE_WALK_MINUTES = 30

    // Shared Preferences
    const val PREFS_NAME = "helpnet_prefs"
    const val PREF_SOS_DURATION = "sos_duration"
    const val PREF_NOTIFICATIONS_ENABLED = "notifications_enabled"
    const val PREF_SAFE_WALK_ACTIVE = "safe_walk_active"
    const val PREF_SAFE_WALK_END_TIME = "safe_walk_end_time"
}
