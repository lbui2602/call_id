package com.callerid.call.blocker.security.workers

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.ForegroundInfo
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.ui.splash.SplashActivity
import dagger.hilt.android.AndroidEntryPoint

class NotificationAfter30MinWorker(val context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    override fun doWork(): Result {
        createForegroundInfo()
        getRandomNotification()
        try {
            while (!isStopped) {
                Thread.sleep(5000) // Prevent CPU overload
            }
        } catch (e: InterruptedException) {
        } finally {
            this@NotificationAfter30MinWorker.onStopped()
        }
        return Result.success()
    }

    private fun getRandomNotification() {
        val randomNumber = (1..100).random()
        val contentOfNotification = if (randomNumber % 2 == 0) {
            context.getString(R.string.new_unknown_numbers_found_notification)
        } else {
            context.getString(R.string.you_have_unread_messages_notification)
        }
        showNotification(contentOfNotification)
    }

    private fun showNotification(title: String) {
        val channelId = context.getString(R.string.app_name)
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create Notification Channel for Android Oreo and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, context.getString(R.string.app_name),
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }
        val openAppIntent = Intent(applicationContext, SplashActivity::class.java)
        val openAppPendingIntent =
            PendingIntent.getActivity(applicationContext, 0, openAppIntent, PendingIntent.FLAG_IMMUTABLE)
        // Build Notification
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle(title)
            .setContentText(context.getString(R.string.click_to_see_more))
            .setContentIntent(openAppPendingIntent)
            .setSmallIcon(R.mipmap.ic_launcher_foreground)
            .setAutoCancel(true)
            .build()

        // Show Notification
        notificationManager.notify((1..100).random(), notification)
    }

    private fun createForegroundInfo(): ForegroundInfo {
        val channelId = "Foreground_Chanel"
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, context.getString(R.string.app_name),
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("Foreground notification")
            .setContentText("Notification is running in the background")
            .setSmallIcon(R.mipmap.ic_launcher_foreground)
            .setOngoing(true)
            .build()

        return ForegroundInfo(1, notification)
    }
}