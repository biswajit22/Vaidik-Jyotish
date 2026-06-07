package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "birth_profiles")
data class BirthProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dateOfBirth: String, // YYYY-MM-DD
    val timeOfBirth: String, // HH:MM (24-hour style)
    val placeOfBirth: String, // City, State, Country
    val gender: String, // Male, Female, Other
    val isPrimary: Boolean = false,
    val latitude: Double = 22.5726,
    val longitude: Double = 88.3639,
    val timezone: String = "GMT+5:30",
    val timestamp: Long = System.currentTimeMillis()
)
