package com.callerid.call.blocker.security.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.callerid.call.blocker.security.workers.NotificationWorker
import java.util.concurrent.TimeUnit

class ScreenOffReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_SCREEN_OFF) {
            Log.e("ScreenOffReceiver", "Screen turned off")
            if (context != null) {
                scheduleNotification(context, System.currentTimeMillis() + 5000)
            }
        }
    }

    fun scheduleNotification(context: Context, triggerTimeInMillis: Long) {
        val currentTime = System.currentTimeMillis()
        val delay = triggerTimeInMillis - currentTime

        val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}