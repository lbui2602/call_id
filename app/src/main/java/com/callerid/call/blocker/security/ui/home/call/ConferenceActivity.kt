package com.callerid.call.blocker.security.ui.home.call

import android.os.Bundle
import android.view.LayoutInflater
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityConferenceBinding
import com.callerid.call.blocker.security.helpers.CallManager
import com.simplemobiletools.commons.helpers.NavigationIcon

class ConferenceActivity : BaseActivity<ActivityConferenceBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        isMaterialActivity = true
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.apply {
            updateMaterialActivityViews(
                conferenceCoordinator,
                conferenceList,
                useTransparentNavigation = true,
                useTopSearchMenu = false
            )
            setupMaterialScrollListener(conferenceList, conferenceToolbar)
            conferenceList.adapter = ConferenceCallsAdapter(
                this@ConferenceActivity,
                conferenceList,
                ArrayList(CallManager.getConferenceCalls())
            ) {data,pos->}
        }
    }

    override fun setBinding(layoutInflater: LayoutInflater): ActivityConferenceBinding {
        return ActivityConferenceBinding.inflate(layoutInflater)
    }

    override fun initView() {
    }

    override fun onResume() {
        super.onResume()
        setupToolbar(binding.conferenceToolbar, NavigationIcon.Arrow)
    }
}
