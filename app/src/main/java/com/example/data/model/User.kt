package com.example.data.model

import com.squareup.moshi.JsonClass

enum class UserRole {
    PATIENT,
    DOCTOR
}

@JsonClass(generateAdapter = true)
data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val role: UserRole = UserRole.PATIENT,
    val phoneNumber: String = "",
    val pinHashSpecified: String = "" // For secure local pin
)
