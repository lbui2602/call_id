package com.callerid.call.blocker.security.ui.profile.history

import android.content.Context
import android.content.Intent
import android.provider.CallLog
import android.view.LayoutInflater
import android.widget.PopupWindow
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityHistoryCallBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.ui.profile.HistoryCallAdapter
import com.callerid.call.blocker.security.ui.profile.ProfileViewModel
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.popup.PopupUtil
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HistoryCallActivity : BaseActivity<ActivityHistoryCallBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    val viewModel: ProfileViewModel by viewModels()

    private var dataProfile: MutableList<RecentCall>? = null

    lateinit var historyCallAdapter: HistoryCallAdapter

    private var popupWindow: PopupWindow? = null
    var isClear = false

    override fun setBinding(layoutInflater: LayoutInflater): ActivityHistoryCallBinding {
        return ActivityHistoryCallBinding.inflate(layoutInflater)
    }

    override fun initView() {
        if (intent != null) {
            val gson = Gson()
            val contactJson = intent.getStringExtra(DATA_LIST_CONTACT)

            val type = object : TypeToken<MutableList<RecentCall>>() {}.type
            dataProfile = gson.fromJson(contactJson, type)

        } else {
            finish()
            return
        }
        setUpData()
        initEvent()
        setListeners()
//       getObservable()
        AdsConfig.adClickEvent.observe(this) { clicked  ->
            if (clicked) {
                if (dataProfile?.size!! >= 2) {
                    pushAdsToView()
                } else {
                    binding.frAds.gone()
                    binding.frAds.removeAllViews()
                }
            }
        }
    }


    fun setUpData() {
        if (dataProfile != null) {

            //adapter
            historyCallAdapter = HistoryCallAdapter(this@HistoryCallActivity)
            val layoutManager = LinearLayoutManager(this@HistoryCallActivity, LinearLayoutManager.VERTICAL, false)
            binding.rcvCallHistory.layoutManager = layoutManager
            binding.rcvCallHistory.adapter = historyCallAdapter

            if (dataProfile?.size!! >= 2) {
                pushAdsToView()
            } else {
                binding.frAds.gone()
                binding.frAds.removeAllViews()
            }
            historyCallAdapter.setData(dataProfile!!)

        } else {
            toast(getString(R.string.unknown_error_occurred_sending_message))
            finish()
        }
    }

    private fun setListeners() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

        setUpPopupMore()


        binding.apply {

        }

    }

    override fun onBackPressed() {
        if (isClear) setResult(RESULT_OK)
        finish()
    }

    private fun setUpPopupMore() {
        PopupUtil.popupMoreHistory(
            binding.root.context,
            actionOutgoingCall = {
                filterCallHistory(CallLog.Calls.OUTGOING_TYPE)
            },
            actionMissed = {
                filterCallHistory(CallLog.Calls.MISSED_TYPE)
            },
            actionIncoming = {
                filterCallHistory(CallLog.Calls.INCOMING_TYPE)
            },
            actionClearAll = {
//                resetCallHistory()
                removeRecents()
            },
            popup = {
                popupWindow = it
            }
        )

        binding.imgMore.setOnSafeClick {
            popupWindow?.showAsDropDown(binding.imgMore)
        }
    }

    private fun filterCallHistory(callType: Int) {
        val filteredList = dataProfile?.filter { it.type == callType } ?: emptyList()
        historyCallAdapter.setData(filteredList)
    }

    private fun removeRecents() {
        if (dataProfile?.isEmpty() == true){
            return
        }
        val callsToRemove = dataProfile
        val idsToRemove = ArrayList<Int>()
        callsToRemove?.forEach {
            idsToRemove.add(it.id)
            it.neighbourIDs.mapTo(idsToRemove, { it })
        }

        RecentsHelper(this).removeRecentCalls(idsToRemove) {
            runOnUiThread {
                dataProfile?.clear()

                binding.frAds.gone()
                historyCallAdapter.setData(dataProfile?:emptyList())
                isClear = true
                toast(R.string.success)

            }

        }
    }

    private fun resetCallHistory() {
        dataProfile?.let {
            historyCallAdapter.setData(it) // Hiển thị lại toàn bộ danh sách ban đầu
        }
    }

    private fun initEvent() {

    }

    private fun pushAdsToView() {
        if (hasNetworkAvailable(this) && AdsConfig.is_load_native_history
            && Admob.getInstance().isLoadFullAds && ConsentHelper.getInstance(
                this
            ).canRequestAds()
        ) {
            binding.frAds.visible()
            val adView = LayoutInflater.from(this@HistoryCallActivity)
                .inflate(R.layout.layout_native_small_media_shimer, null)
            binding.frAds.removeAllViews()
            binding.frAds.addView(adView)
            if (AdsConfig.nativeAll != null) {
                val adView = AdsConfig.viewAdsMediaSmall(this)
                binding.frAds.removeAllViews()
                binding.frAds.addView(adView)
                Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeAll, adView)
                AdsConfig.postEventFalse()
            } else {
                lifecycleScope.launch {
                    AdsConfig.loadNativeAll(
                        this@HistoryCallActivity,
                        true,
                        binding.frAds
                    )
                }
            }
        } else {
            binding.frAds.gone()
            binding.frAds.removeAllViews()
        }
    }

    companion object {
        const val DATA_LIST_CONTACT = "DATA_LIST_CONTACT"
        fun newIntent(context: Context, data: String?): Intent {
            val intent = Intent(context, HistoryCallActivity::class.java)
            intent.putExtra(DATA_LIST_CONTACT, data)
            return intent
        }
    }
}