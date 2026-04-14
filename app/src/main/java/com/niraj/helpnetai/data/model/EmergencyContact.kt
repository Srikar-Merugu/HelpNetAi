package com.niraj.helpnetai.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class EmergencyContact(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val relationship: String = "",
    val photoUri: String? = null,
    val addedAt: Long = System.currentTimeMillis()
) : Parcelable {

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "name" to name,
            "phone" to phone,
            "relationship" to relationship,
            "photoUri" to photoUri,
            "addedAt" to addedAt
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any?>, docId: String): EmergencyContact {
            return EmergencyContact(
                id = docId,
                name = map["name"] as? String ?: "",
                phone = map["phone"] as? String ?: "",
                relationship = map["relationship"] as? String ?: "",
                photoUri = map["photoUri"] as? String,
                addedAt = (map["addedAt"] as? Long) ?: System.currentTimeMillis()
            )
        }
    }
}
