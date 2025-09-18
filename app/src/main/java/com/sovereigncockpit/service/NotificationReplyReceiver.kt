// File: app/src/main/java/com/sovereigncockpit/service/NotificationReplyReceiver.kt
package com.sovereigncockpit.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.sovereigncockpit.util.EventBus
import com.sovereigncockpit.util.Constants
import com.sovereigncockpit.di.AppModule // Assuming AppModule knows how to provide EventBus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReplyReceiver : BroadcastReceiver() {

    @Inject
    lateinit var eventBus: EventBus

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == SystemMonitorService.ACTION_REPLY_VIA_NOTIFICATION) {
            val results = RemoteInput.getResultsFromIntent(intent)
            if (results != null) {
                val repliedText = results.getCharSequence(SystemMonitorService.EXTRA_NOTIFICATION_REPLY)?.toString()
                if (!repliedText.isNullOrBlank()) {
                    // Publish the user's input to the EventBus, where CockpitViewModel can pick it up
                    // This requires CockpitViewModel to be initialized and listening
                    CoroutineScope(Dispatchers.Main).launch {
                        eventBus.publish(Constants.EVENT_BUS_TAG_USER_INPUT, repliedText)
                        // Optionally update the ongoing notification to show the user's reply
                        // and indicate AI is processing
                        // val systemMonitorServiceIntent = Intent(context, SystemMonitorService::class.java)
                        // context?.startService(systemMonitorServiceIntent) // Will call onStartCommand if running
                        // Ideally, update the notification here to reflect "Thinking..." and the user's message
                    }
                }
            }
        }
    }
}
