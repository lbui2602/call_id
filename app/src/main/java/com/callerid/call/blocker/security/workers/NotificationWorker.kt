package com.callerid.call.blocker.security.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.ui.splash.SplashActivity

class NotificationWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    override fun doWork(): Result {
        showNotification()
        return Result.success()
    }

    private fun showNotification() {
        val channelId = "notification_channel"
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create Notification Channel for Android Oreo and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Caller ID",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }
        val openAppIntent = Intent(applicationContext, SplashActivity::class.java)
        val openAppPendingIntent =
            PendingIntent.getActivity(applicationContext, 0, openAppIntent, PendingIntent.FLAG_IMMUTABLE)
        // Build Notification
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("New Unknown Numbers Found!")
            .setContentText("Click to see more")
            .setContentIntent(openAppPendingIntent)
            .setSmallIcon(R.mipmap.ic_launcher_foreground)
            .setAutoCancel(true)
            .build()

        // Show Notification
        notificationManager.notify(2, notification)
    }
}