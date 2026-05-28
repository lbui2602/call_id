package com.callerid.call.blocker.security.workers

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.helpers.INTENT_FROM
import com.callerid.call.blocker.security.helpers.NOTIFICATION_SEARCH_ACTION
import com.callerid.call.blocker.security.ui.splash.SplashActivity

class SearchNumberNotificationWorker(val context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    override fun doWork(): Result {
        showNotification()
        return Result.success()
    }

    private fun showNotification() {
        val channelId = "notification_channel_search"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create Notification Channel for Android Oreo and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Search Number",
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }
        val openAppIntent = Intent(context, SplashActivity::class.java).apply {
            putExtra(
                INTENT_FROM,
                NOTIFICATION_SEARCH_ACTION
            )
        }
        val openAppPendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        val collapsedView = RemoteViews(context.packageName, R.layout.search_number_notification).apply {
            setOnClickPendingIntent(R.id.notification_decline_call, openAppPendingIntent)
        }
        // Build Notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setContentIntent(openAppPendingIntent)
            .setCustomContentView(collapsedView)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSmallIcon(R.mipmap.ic_launcher_foreground)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setOngoing(true)
            .build()

        // Show Notification
        notificationManager.notify(3, notification)
    }
}