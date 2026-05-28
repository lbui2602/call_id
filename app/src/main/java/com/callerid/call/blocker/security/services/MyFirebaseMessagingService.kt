package com.callerid.call.blocker.security.services

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("TOKEN", token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("MESSAGE", remoteMessage.notification.toString())
//        remoteMessage.notification?.let {
//            sendNotification(remoteMessage.notification?.title, remoteMessage.notification?.body)
//        }
    }

//    private fun sendNotification(
//        title: String?,
//        body: String?,
//    ) {
//        val intent = if (ACCESS_TOKEN.isNotEmpty()) {
//            Intent(this, HomeActivity::class.java)
//        } else {
//            Intent(this, SplashActivity::class.java)
//        }
//        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)
//        val channelId = getString(R.string.default_notification_channel_id)
//        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
//        val notificationBuilder = NotificationCompat.Builder(this, channelId)
//            .setSmallIcon(R.drawable.ic_notification)
//            .setContentTitle(title)
//            .setColor(ContextCompat.getColor(this, R.color.colorBlue))
//            .setContentText(body)
//            .setAutoCancel(true)
//            .setSound(defaultSoundUri)
//            .setContentIntent(pendingIntent)
//            .setNumber(1)
//        val notificationManager =
//            getSystemService(NOTIFICATION_SERVICE) as NotificationManager
//
//        val channel = NotificationChannel(
//            channelId,
//            getString(R.string.app_name),
//            NotificationManager.IMPORTANCE_HIGH
//        )
//        notificationManager.createNotificationChannel(channel)
//        val randomId = (0..1000).random()
//        notificationManager.notify(randomId, notificationBuilder.build())
//    }
//
//
//
//
//    private fun getBitmapFromURL(strURL: String): Bitmap? {
//        try {
//            val url = URL(strURL)
//            val connection = url.openConnection() as HttpURLConnection
//            connection.doInput = true
//            connection.connect()
//            val input = connection.inputStream
//            return BitmapFactory.decodeStream(input)
//        } catch (e: IOException) {
//            e.printStackTrace()
//            return null
//        }
//
//    }
}