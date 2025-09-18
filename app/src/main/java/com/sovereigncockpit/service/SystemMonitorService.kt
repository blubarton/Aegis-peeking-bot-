// File: app/src/main/java/com/sovereigncockpit/service/SystemMonitorService.kt
package com.sovereigncockpit.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.sovereigncockpit.R
import com.sovereigncockpit.core.PowerManagement
import com.sovereigncockpit.di.AppModule
import com.sovereigncockpit.util.EventBus
import com.sovereigncockpit.util.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.math.roundToInt

@AndroidEntryPoint
class SystemMonitorService : Service() { // Changed to Service, but could use LifecycleService if needed for coroutines scope

    @Inject
    lateinit var powerManagement: PowerManagement

    @Inject
    lateinit var eventBus: EventBus

    private var serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // State flows for system metrics
    private val _cpuUsage = MutableStateFlow(0f)
    val cpuUsage = _cpuUsage.asStateFlow()

    private val _ramUsage = MutableStateFlow(0f)
    val ramUsage = _ramUsage.asStateFlow() 

    private val _batteryLevel = MutableStateFlow(0)
    val batteryLevel = _batteryLevel.asStateFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging = _isCharging.asStateFlow()

    private val _networkStatus = MutableStateFlow(false)
    val networkStatus = _networkStatus.asStateFlow()

    private val _storageStatus = MutableStateFlow(0f)
    val storageStatus = _storageStatus.asStateFlow()

    private val _deviceTemperature = MutableStateFlow(0f)
    val deviceTemperature = _deviceTemperature.asStateFlow()

    private var currentNotificationText: String = "AI is active."

    companion object {
        const val CHANNEL_ID = "SovereignCockpitServiceChannel"
        const val NOTIFICATION_ID = 1
        const val ACTION_REPLY_VIA_NOTIFICATION = "REPLY_VIA_NOTIFICATION"
        const val EXTRA_NOTIFICATION_REPLY = "extra_notification_reply"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification("AI is active."))

        // Start FloatingChatService
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && android.provider.Settings.canDrawOverlays(this)) {
            val floatingChatIntent = Intent(this, FloatingChatService::class.java)
            startService(floatingChatIntent)
        } else {
            // Handle scenario where overlay permission is not granted
            //eventBus.publish(Constants.EVENT_BUS_TAG_ALERT, "Overlay permission not granted. Floating chat disabled.")
        }


        // Start monitoring in a coroutine
        serviceScope.launch {
            launch { monitorCpuUsage() }
            launch { monitorRamUsage() }
            //launch { powerManagement.batteryLevelFlow.collect { _batteryLevel.value = it } }
            //launch { powerManagement.isChargingFlow.collect { _isCharging.value = it } }
            launch { monitorNetworkStatus() }
            launch { monitorStorageStatus() }
            launch { monitorDeviceTemperature() }

            // Observe AI responses to update notification
            eventBus.events.collect { event ->
                if (event.tag == Constants.EVENT_BUS_TAG_AI_RESPONSE && event.data is String) {
                    val aiResponse = event.data as String
                    currentNotificationText = "AI: ${aiResponse.take(80)}..." // Truncate for notification
                    updateNotification(currentNotificationText)
                } else if (event.tag == Constants.EVENT_BUS_TAG_UI_MESSAGE && event.data is String) {
                    val uiMessage = event.data as String
                    currentNotificationText = "System: ${uiMessage.take(80)}..."
                    updateNotification(currentNotificationText)
                }
            }
        }
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Sovereign Cockpit Service Channel",
                NotificationManager.IMPORTANCE_LOW // Use IMPORTANCE_LOW for ongoing background service
            ).apply {
                description = "Monitors system and provides quick access to AI."
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun createNotification(currentText: String): Notification {
        val notificationIntent = Intent(this, com.sovereigncockpit.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // RemoteInput for direct reply
        val remoteInput: RemoteInput = RemoteInput.Builder(EXTRA_NOTIFICATION_REPLY).run {
            setLabel("Talk to AI...")
            build()
        }

        // Action for direct reply
        val replyIntent = Intent(this, NotificationReplyReceiver::class.java).apply {
            action = ACTION_REPLY_VIA_NOTIFICATION
        }
        val replyPendingIntent: PendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            0,
            replyIntent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val replyAction: NotificationCompat.Action = NotificationCompat.Action.Builder(
            R.drawable.ic_ai_chat, // Use an appropriate icon
            "Reply",
            replyPendingIntent
        )
            .addRemoteInput(remoteInput)
            .build()
        
        // Action to expand to main Cockpit screen
        val expandToAppIntent = Intent(this, com.sovereigncockpit.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val expandToAppPendingIntent = PendingIntent.getActivity(
            this,
            1, // Different request code
            expandToAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val expandAction = NotificationCompat.Action.Builder(
            R.drawable.ic_expand_full, // Use an appropriate icon
            "Open App",
            expandToAppPendingIntent
        ).build()

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Sovereign Cockpit AI Active")
            .setContentText(currentText)
            .setSmallIcon(R.drawable.ic_stat_ai_active) // Ensure you have this icon
            .setContentIntent(pendingIntent) // Tap main notification to open app
            .setOngoing(true) // Makes the notification non-dismissible
            .addAction(replyAction)
            .addAction(expandAction)
            .setStyle(NotificationCompat.BigTextStyle().bigText(currentText)) // For expanded view
            .build()
    }

    private fun updateNotification(newText: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification(newText))
    }

    // --- Monitoring functions (unchanged, just placed here for context) ---
    // Make sure these are properly implemented within your SystemMonitorService.
    private suspend fun monitorCpuUsage() { /* ... existing implementation ... */
        _cpuUsage.value = (Math.random() * 100).toFloat() // Placeholder
        delay(1000)
    }
    private suspend fun monitorRamUsage() { /* ... existing implementation ... */
        _ramUsage.value = (Math.random() * 1024).toFloat()
        delay(1000)
    }

    private suspend fun monitorNetworkStatus() { /* ... existing implementation ... */
        _networkStatus.value = true // Placeholder
        delay(5000)
    }

    private suspend fun monitorStorageStatus() { /* ... existing implementation ... */
        _storageStatus.value = (Math.random() * 100).toFloat()
        delay(10000)
    }

    private suspend fun monitorDeviceTemperature() { /* ... existing implementation ... */
        _deviceTemperature.value = (Math.random() * 40 + 20).toFloat() // Placeholder
        delay(15000)
    }
    // --- End of Monitoring functions ---


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return START_STICKY // Service will be restarted if killed by system
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel() // Cancel all coroutines when service is destroyed
        // Stop FloatingChatService too
        val floatingChatIntent = Intent(this, FloatingChatService::class.java)
        stopService(floatingChatIntent)
    }

    override fun onBind(intent: Intent?): IBinder? {
        // We do not provide binding, so return null
        return null
    }
}
