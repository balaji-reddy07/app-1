package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Doctor(
    val id: String = "",
    val name: String = "",
    val specialty: String = "",
    val location: String = "",
    val rating: Double = 4.5,
    val availabilityDays: List<String> = emptyList(), // Day names e.g. "Monday", "Tuesday"
    val hourlyRate: String = "$120",
    val imageUrl: String = "",
    val availableSlots: List<String> = listOf("09:00 AM", "10:30 AM", "01:00 PM", "03:30 PM")
) {
    companion object {
        val SAMPLE_DOCTORS = listOf(
            Doctor(
                id = "doc1",
                name = "Dr. Sophia Carter",
                specialty = "Cardiologist",
                location = "Boston, MA",
                rating = 4.9,
                availabilityDays = listOf("Monday", "Wednesday", "Friday"),
                hourlyRate = "$150",
                imageUrl = "https://images.unsplash.com/photo-1559839734-2b71ea197ec2?auto=format&fit=crop&q=80&w=300"
            ),
            Doctor(
                id = "doc2",
                name = "Dr. Liam Ramirez",
                specialty = "Pediatrician",
                location = "Los Angeles, CA",
                rating = 4.8,
                availabilityDays = listOf("Tuesday", "Thursday"),
                hourlyRate = "$120",
                imageUrl = "https://images.unsplash.com/photo-1622253692010-333f2da6031d?auto=format&fit=crop&q=80&w=300"
            ),
            Doctor(
                id = "doc3",
                name = "Dr. Evelyn Chen",
                specialty = "Neurologist",
                location = "New York, NY",
                rating = 4.9,
                availabilityDays = listOf("Monday", "Tuesday", "Thursday"),
                hourlyRate = "$180",
                imageUrl = "https://images.unsplash.com/photo-1594824813573-246434de83fb?auto=format&fit=crop&q=80&w=300"
            ),
            Doctor(
                id = "doc4",
                name = "Dr. Marcus Johnson",
                specialty = "Dermatologist",
                location = "Austin, TX",
                rating = 4.7,
                availabilityDays = listOf("Wednesday", "Friday"),
                hourlyRate = "$130",
                imageUrl = "https://images.unsplash.com/photo-1537368910025-700350fe46c7?auto=format&fit=crop&q=80&w=300"
            ),
            Doctor(
                id = "doc5",
                name = "Dr. Aaron Patel",
                specialty = "Psychiatrist",
                location = "Chicago, IL",
                rating = 4.6,
                availabilityDays = listOf("Monday", "Wednesday", "Thursday"),
                hourlyRate = "$140",
                imageUrl = "https://images.unsplash.com/photo-1612349317150-e413f6a5b16d?auto=format&fit=crop&q=80&w=300"
            )
        )
    }
}
