package com.callerid.call.blocker.security.workers

import android.annotation.SuppressLint
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Intent
import com.callerid.call.blocker.security.extensions.isDeviceLocked
import com.callerid.call.blocker.security.ui.lockscreen.NotificationLocksActivity

@SuppressLint("SpecifyJobSchedulerIdRange")
class ShowingActivityLockJobService() : JobService() {

    private fun showNotification() {
        val intent = Intent(
            applicationContext,
            NotificationLocksActivity::class.java
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        applicationContext.startActivity(intent)
    }

    override fun onStartJob(p0: JobParameters?): Boolean {
        if (applicationContext.isDeviceLocked())
            showNotification()
        return false
    }

    override fun onStopJob(p0: JobParameters?): Boolean {
        return false
    }
}