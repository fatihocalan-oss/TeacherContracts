package com.example.teachercontractnotifier

import android.app.Application
import com.example.teachercontractnotifier.data.AppDatabase
import com.example.teachercontractnotifier.data.TeacherRepository

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.teachercontractnotifier.worker.NotificationWorker
import java.util.concurrent.TimeUnit

import com.example.teachercontractnotifier.data.SampleDataInitializer

class TeacherApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { TeacherRepository(database.teacherDao()) }

    override fun onCreate() {
        super.onCreate()
        setupWorker()
        // Initialize sample data on first launch
        SampleDataInitializer.initializeSampleData(this, repository)
    }

    private fun setupWorker() {
        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(1, TimeUnit.DAYS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "ContractCheckWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
