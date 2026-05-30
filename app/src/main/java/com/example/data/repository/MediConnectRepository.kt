package com.example.data.repository

import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.MedicalRecord
import com.example.data.model.UserProfile
import com.example.data.model.UserRole

interface MediConnectRepository {
    suspend fun signIn(email: String, pin: String): Result<UserProfile>
    suspend fun signUp(name: String, email: String, phone: String, role: UserRole, pin: String): Result<UserProfile>
    suspend fun getCurrentUser(): UserProfile?
    suspend fun signOut()
    
    suspend fun getDoctors(): List<Doctor>
    suspend fun searchDoctors(specialty: String, location: String): List<Doctor>
    
    suspend fun getBookedSlots(doctorId: String, date: String): List<String>
    suspend fun bookAppointment(appointment: Appointment): Result<Boolean>
    suspend fun getPatientAppointments(patientId: String): List<Appointment>
    
    suspend fun getMedicalRecords(patientId: String): List<MedicalRecord>
    suspend fun addMedicalRecord(record: MedicalRecord): Result<Boolean>
}
