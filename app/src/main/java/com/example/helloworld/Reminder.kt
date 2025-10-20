package com.example.helloworld

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val reminderTime: Long? = null, // Timestamp in milliseconds
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
