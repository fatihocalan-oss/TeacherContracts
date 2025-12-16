package com.example.teachercontractnotifier.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object SampleDataInitializer {
    private const val PREFS_NAME = "sample_data_prefs"
    private const val KEY_INITIALIZED = "sample_data_initialized"

    fun initializeSampleData(context: Context, repository: TeacherRepository) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isInitialized = prefs.getBoolean(KEY_INITIALIZED, false)

        if (!isInitialized) {
            CoroutineScope(Dispatchers.IO).launch {
                insertSampleTeachers(repository)
                prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            }
        }
    }

    private suspend fun insertSampleTeachers(repository: TeacherRepository) {
        val calendar = Calendar.getInstance()
        
        // Anasınıfı Teachers (5)
        val kindergartenTeachers = listOf(
            TeacherContract(
                name = "Ayşe Yılmaz",
                branch = "Okul Öncesi",
                school = "Anasınıfı",
                endDate = calendar.apply { set(2025, 5, 15) }.timeInMillis // June 15, 2025
            ),
            TeacherContract(
                name = "Fatma Demir",
                branch = "Okul Öncesi",
                school = "Anasınıfı",
                endDate = calendar.apply { set(2025, 8, 1) }.timeInMillis // September 1, 2025
            ),
            TeacherContract(
                name = "Zeynep Kaya",
                branch = "Okul Öncesi",
                school = "Anasınıfı",
                endDate = calendar.apply { set(2025, 11, 31) }.timeInMillis // December 31, 2025
            ),
            TeacherContract(
                name = "Elif Şahin",
                branch = "Okul Öncesi",
                school = "Anasınıfı",
                endDate = calendar.apply { set(2026, 2, 15) }.timeInMillis // March 15, 2026
            ),
            TeacherContract(
                name = "Merve Çelik",
                branch = "Okul Öncesi",
                school = "Anasınıfı",
                endDate = calendar.apply { set(2026, 5, 30) }.timeInMillis // June 30, 2026
            )
        )

        // İlkokul Teachers (5)
        val primaryTeachers = listOf(
            TeacherContract(
                name = "Mehmet Arslan",
                branch = "Sınıf Öğretmeni",
                school = "İlkokul",
                endDate = calendar.apply { set(2025, 6, 20) }.timeInMillis // July 20, 2025
            ),
            TeacherContract(
                name = "Ali Öztürk",
                branch = "Sınıf Öğretmeni",
                school = "İlkokul",
                endDate = calendar.apply { set(2025, 9, 10) }.timeInMillis // October 10, 2025
            ),
            TeacherContract(
                name = "Ahmet Yıldız",
                branch = "Beden Eğitimi",
                school = "İlkokul",
                endDate = calendar.apply { set(2026, 0, 15) }.timeInMillis // January 15, 2026
            ),
            TeacherContract(
                name = "Mustafa Aydın",
                branch = "Müzik",
                school = "İlkokul",
                endDate = calendar.apply { set(2026, 3, 1) }.timeInMillis // April 1, 2026
            ),
            TeacherContract(
                name = "Hasan Koç",
                branch = "İngilizce",
                school = "İlkokul",
                endDate = calendar.apply { set(2026, 6, 15) }.timeInMillis // July 15, 2026
            )
        )

        // Ortaokul Teachers (5)
        val middleSchoolTeachers = listOf(
            TeacherContract(
                name = "Emre Yılmaz",
                branch = "Matematik",
                school = "Ortaokul",
                endDate = calendar.apply { set(2025, 7, 25) }.timeInMillis // August 25, 2025
            ),
            TeacherContract(
                name = "Can Özdemir",
                branch = "Fen Bilgisi",
                school = "Ortaokul",
                endDate = calendar.apply { set(2025, 10, 5) }.timeInMillis // November 5, 2025
            ),
            TeacherContract(
                name = "Burak Şen",
                branch = "Türkçe",
                school = "Ortaokul",
                endDate = calendar.apply { set(2026, 1, 20) }.timeInMillis // February 20, 2026
            ),
            TeacherContract(
                name = "Serkan Akar",
                branch = "Sosyal Bilgiler",
                school = "Ortaokul",
                endDate = calendar.apply { set(2026, 4, 10) }.timeInMillis // May 10, 2026
            ),
            TeacherContract(
                name = "Oğuz Tekin",
                branch = "İngilizce",
                school = "Ortaokul",
                endDate = calendar.apply { set(2026, 7, 30) }.timeInMillis // August 30, 2026
            )
        )

        // Insert all teachers
        (kindergartenTeachers + primaryTeachers + middleSchoolTeachers).forEach { teacher ->
            repository.insertTeacher(teacher)
        }
    }
}
