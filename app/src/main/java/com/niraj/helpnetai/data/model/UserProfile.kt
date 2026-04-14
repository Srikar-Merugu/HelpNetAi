package com.niraj.helpnetai.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String? = null,
    val bloodType: String? = null,
    val allergies: String? = null,
    val medicalConditions: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "uid" to uid,
            "fullName" to fullName,
            "email" to email,
            "phone" to phone,
            "photoUrl" to photoUrl,
            "bloodType" to bloodType,
            "allergies" to allergies,
            "medicalConditions" to medicalConditions,
            "createdAt" to createdAt
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): UserProfile {
            return UserProfile(
                uid = map["uid"] as? String ?: "",
                fullName = map["fullName"] as? String ?: "",
                email = map["email"] as? String ?: "",
                phone = map["phone"] as? String ?: "",
                photoUrl = map["photoUrl"] as? String,
                bloodType = map["bloodType"] as? String,
                allergies = map["allergies"] as? String,
                medicalConditions = map["medicalConditions"] as? String,
                createdAt = (map["createdAt"] as? Long) ?: System.currentTimeMillis()
            )
        }
    }
}
