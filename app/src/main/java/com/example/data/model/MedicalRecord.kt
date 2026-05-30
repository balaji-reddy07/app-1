package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MedicalRecord(
    val id: String = "",
    val patientId: String = "",
    val title: String = "",
    val recordType: String = "Lab Report", // "Lab Report", "Prescription", "Vaccination"
    val date: String = "",
    val doctorName: String = "",
    val notes: String = "",
    val fileName: String = "",
    val isEncrypted: Boolean = true,
    val fileBase64Encrypted: String = "" // In a real app this is stored on Firebase Storage, but we can store encrypted String representation here
)
