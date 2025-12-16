package com.example.teachercontractnotifier.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.teachercontractnotifier.data.NotificationPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { NotificationPreferences(context) }
    
    var soundEnabled by remember { mutableStateOf(prefs.soundEnabled) }
    var vibrationEnabled by remember { mutableStateOf(prefs.vibrationEnabled) }
    var ledEnabled by remember { mutableStateOf(prefs.ledEnabled) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bildirim Ayarları") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Bildirim Tercihleri",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Sound Setting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🔊 Bildirim Sesi",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Bildirim geldiğinde ses çal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = {
                                soundEnabled = it
                                prefs.soundEnabled = it
                            }
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // Vibration Setting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📳 Titreşim",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Bildirim geldiğinde titreşim",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = vibrationEnabled,
                            onCheckedChange = {
                                vibrationEnabled = it
                                prefs.vibrationEnabled = it
                            }
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // LED Setting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🔴 LED Işığı",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Bildirim LED ışığı yanıp sönsün",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = ledEnabled,
                            onCheckedChange = {
                                ledEnabled = it
                                prefs.ledEnabled = it
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Test Notification Button
            Button(
                onClick = {
                    sendTestNotification(context, prefs)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("🔔 Test Bildirimi Gönder")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ℹ️ Bilgi",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bu ayarlar sözleşme bitiş bildirimlerinin nasıl gösterileceğini kontrol eder. Değişiklikler hemen uygulanır. Test butonu ile ayarlarınızı deneyebilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

private fun sendTestNotification(context: Context, prefs: NotificationPreferences) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    
    val channelId = "test_notification_channel"
    
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        // Ayarların güncellenmesi için eski kanalı sil
        notificationManager.deleteNotificationChannel(channelId)
        
        val channel = android.app.NotificationChannel(
            channelId,
            "Test Bildirimleri",
            android.app.NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Test bildirimleri için kanal"
            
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
                val soundUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                val audioAttributes = android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                setSound(soundUri, audioAttributes)
            } else {
                setSound(null, null)
            }
        }
        notificationManager.createNotificationChannel(channel)
    }
    
    val notificationBuilder = androidx.core.app.NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("🔔 Test Bildirimi")
        .setContentText("Bildirim ayarlarınız çalışıyor!")
        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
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
    notificationManager.notify(999, notification)
}
