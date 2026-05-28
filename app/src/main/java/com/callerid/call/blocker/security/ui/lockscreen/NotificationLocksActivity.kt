package com.callerid.call.blocker.security.ui.lockscreen

import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.view.LayoutInflater
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityNotificationLocksBinding
import com.callerid.call.blocker.security.ui.splash.SplashActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NotificationLocksActivity : BaseActivity<ActivityNotificationLocksBinding>() {
    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)
        window.setBackgroundDrawableResource(android.R.color.transparent)
    }

    override fun setBinding(layoutInflater: LayoutInflater): ActivityNotificationLocksBinding {
        return ActivityNotificationLocksBinding.inflate(layoutInflater)
    }

    override fun initView() {
        val calendar = Calendar.getInstance() // Get current date
        val formatter = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        val formattedDate = formatter.format(calendar.time)
        binding.tvDate.text = formattedDate
        val timeFormatter = SimpleDateFormat("HH\nmm", Locale.getDefault())
        val formattedTime = timeFormatter.format(calendar.time)
        binding.tvTime.text = formattedTime
        binding.btnClose.setOnClickListener {
            openSplash()
        }
        binding.btnLearnMore.setOnClickListener {
            openSplash()
        }

    }

    fun openSplash() {
        val intent = Intent(this, SplashActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}