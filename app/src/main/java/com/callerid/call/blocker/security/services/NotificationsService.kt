package com.callerid.call.blocker.security.services

import android.app.Service
import android.content.Intent
import android.os.IBinder

class NotificationsService : Service() {

    override fun onCreate() {
        super.onCreate()

    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopSelf()
    }
}