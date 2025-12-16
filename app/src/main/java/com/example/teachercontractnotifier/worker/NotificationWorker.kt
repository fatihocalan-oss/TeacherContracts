package com.example.teachercontractnotifier.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.teachercontractnotifier.R
import com.example.teachercontractnotifier.data.AppDatabase
import java.util.Calendar

class NotificationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.teacherDao()

        val calendar = Calendar.getInstance()
        val today = calendar.timeInMillis
        
        // Check for next 30 days (1 month)
        calendar.add(Calendar.DAY_OF_YEAR, 30)
        val oneMonthLater = calendar.timeInMillis

        val expiringTeachers = dao.getTeachersWithContractEndingBetween(today, oneMonthLater)

        if (expiringTeachers.isNotEmpty()) {
            sendNotification(expiringTeachers)
        }

        return Result.success()
    }

    private fun sendNotification(teachers: List<com.example.teachercontractnotifier.data.TeacherContract>) {
        val prefs = com.example.teachercontractnotifier.data.NotificationPreferences(applicationContext)
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "contract_expiry_channel"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Sözleşme Bitiş Bildirimleri",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Öğretmen sözleşmelerinin bitiş tarihlerini bildirir"
                
                // Apply user preferences
                if (prefs.vibrationEnabled) {
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 500, 200, 500)
                } else {
                    enableVibration(false)
                }
                
                if (prefs.ledEnabled) {
                    enableLights(true)
                    lightColor = android.graphics.Color.RED
                } else {
                    enableLights(false)
                }
                
                if (prefs.soundEnabled) {
                    setSound(
                        android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION),
                        android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                } else {
                    setSound(null, null)
                }
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create detailed notification text
        val teacherNames = teachers.take(3).joinToString(", ") { it.name }
        val contentText = if (teachers.size <= 3) {
            "$teacherNames - sözleşme bitiş tarihi yaklaşıyor"
        } else {
            "$teacherNames ve ${teachers.size - 3} öğretmen daha - sözleşme bitiş tarihi yaklaşıyor"
        }

        val notificationBuilder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("⚠️ Sözleşme Hatırlatması (1 Ay)")
            .setContentText("${teachers.size} öğretmenin sözleşmesi 30 gün içinde bitiyor")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        
        // Apply user preferences for older Android versions
        if (prefs.soundEnabled) {
            notificationBuilder.setSound(android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION))
        }
        
        if (prefs.vibrationEnabled) {
            notificationBuilder.setVibrate(longArrayOf(0, 500, 200, 500))
        }
        
        if (prefs.ledEnabled) {
            notificationBuilder.setLights(android.graphics.Color.RED, 1000, 1000)
        }
        
        val notification = notificationBuilder.build()

        notificationManager.notify(1, notification)
    }
}
