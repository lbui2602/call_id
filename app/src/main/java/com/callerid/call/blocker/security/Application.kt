package com.callerid.call.blocker.security

import android.app.Application
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Intent
import android.os.PersistableBundle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.callerid.call.blocker.security.ui.splash.SplashActivity
import com.callerid.call.blocker.security.workers.ShowingActivityLockJobService
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Adjust
import com.nlbn.ads.util.AdsApplication
import com.nlbn.ads.util.AppOpenManager
import dagger.hilt.android.HiltAndroidApp


private var application: Application? = null
fun getApplication() = application ?: throw NullPointerException("Application is null")

@HiltAndroidApp
class Application : AdsApplication() {
    val LOCK_SCREEN_JOB_ID = 3010
    override fun onCreate() {
        super<AdsApplication>.onCreate()
        application = this
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun enableAdsResume(): Boolean = false

    override fun getKeyRemoteIntervalShowInterstitial(): String {
        return "interval_show_inter"
    }

    override fun getListTestDeviceId(): MutableList<String>? {
        return null
    }

    override fun getResumeAdId(): String {
        return ""
    }

    override fun buildDebug(): Boolean = BuildConfig.DEBUG

    override fun getAdjustToken(): String {
        return "405bdo4fjha8"
    }

    override fun enableAdjustTracking(): Boolean {
        return true
    }

    override fun getIntentOpenNotification(): Intent? {
        return Intent(applicationContext, SplashActivity::class.java)
    }

    override fun getVersionCode(): Int {
        return BuildConfig.VERSION_CODE
    }

    override fun logRevenueAdjustWithCustomEvent(p0: Double, p1: String?) {
        Adjust.getInstance().logRevenueWithCustomEvent("tku2v3", p0, p1)
    }

    override fun onStop(owner: LifecycleOwner) {
        super<AdsApplication>.onStop(owner)
        startLockActivityJobService()
    }

    override fun onStart(p0: LifecycleOwner) {
        super<AdsApplication>.onStart(p0)
        val scheduler = applicationContext.getSystemService(JOB_SCHEDULER_SERVICE) as JobScheduler
        if (isJobScheduled(applicationContext, LOCK_SCREEN_JOB_ID)) {
            scheduler.cancel(LOCK_SCREEN_JOB_ID)
        }
    }

    private fun startLockActivityJobService() {
        val scheduler = applicationContext.getSystemService(JOB_SCHEDULER_SERVICE) as JobScheduler
        if (isJobScheduled(applicationContext, LOCK_SCREEN_JOB_ID)) {
            scheduler.cancel(LOCK_SCREEN_JOB_ID)
        }
        val bundle = PersistableBundle()

        val componentName = ComponentName(applicationContext, ShowingActivityLockJobService::class.java)
        val jobInfo = JobInfo.Builder(LOCK_SCREEN_JOB_ID, componentName)
            .setExtras(bundle)
            .setMinimumLatency(15 * 60 * 1000L)
            .build()
        scheduler.schedule(jobInfo)
    }

    override fun getSkuId(): List<String?>? {
        return listOf("callerid.subs.weekly")
    }
}