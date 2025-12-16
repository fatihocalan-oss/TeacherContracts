package com.example.teachercontractnotifier.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teachers")
data class TeacherContract(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val branch: String = "", // Teacher's subject/branch
    val endDate: Long, // Timestamp in milliseconds
    val school: String = "" // School type: Anasınıfı, İlkokul, Ortaokul
)
