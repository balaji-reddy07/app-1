package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Appointment(
    val id: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialty: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val date: String = "", // YYYY-MM-DD
    val slot: String = "", // e.g. "10:30 AM"
    val timestamp: Long = System.currentTimeMillis()
)
