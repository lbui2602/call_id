package com.callerid.call.blocker.security.dialog

import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.callerid.call.blocker.security.databinding.DialogShowGroupedCallsBinding
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.ui.home.call.RecentCalls2Adapter
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.extensions.getAlertDialogBuilder
import com.simplemobiletools.commons.extensions.setupDialogStuff
import com.simplemobiletools.commons.extensions.viewBinding
import com.timehop.stickyheadersrecyclerview.StickyRecyclerHeadersDecoration

class ShowGroupedCallsDialog(val activity: BaseSimpleActivity, callIds: ArrayList<Int>) {
    private var dialog: AlertDialog? = null
    private val binding by activity.viewBinding(DialogShowGroupedCallsBinding::inflate)

    init {
        fun shouldShowAds(list : MutableList<RecentCall>) = hasNetworkAvailable(activity) && ConsentHelper.getInstance(
            activity)
            .canRequestAds() && AdsConfig.is_load_native_home && Admob.getInstance().isLoadFullAds && list.isEmpty().not()

        RecentsHelper(activity).getRecentCalls(false) { allRecents ->
            val recents = allRecents.filter { callIds.contains(it.id) }.toMutableList() as ArrayList<RecentCall>
            val showAds = shouldShowAds(recents)
            if (showAds) {
                val recentCall = RecentCall(
                    id = -1,
                    phoneNumber = "",
                    name = "",
                    photoUri = "",
                    startTS = 0,
                    duration = 0,
                    type = 0,
                    neighbourIDs = mutableListOf(),
                    simID = 0,
                    specificNumber = "",
                    specificType = "",
                    isUnknownNumber = false
                )
                recents.add(0,recentCall)
            }

            activity.runOnUiThread {
                RecentCalls2Adapter(activity, showAds,binding.selectGroupedCallsList, null) {data,pos->
                }.apply {
                    binding.selectGroupedCallsList.adapter = this
                    val decoration = StickyRecyclerHeadersDecoration(this)
                    binding.selectGroupedCallsList.addItemDecoration(decoration)

                    this.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
                        override fun onChanged() {
                            decoration.invalidateHeaders()
                        }
                    })
                    val sorted = recents.sortedByDescending { it.startTS }
                    this.setUpData(sorted)
                }
            }

        }

        activity.getAlertDialogBuilder()
            .apply {
                activity.setupDialogStuff(binding.root, this) { alertDialog ->
                    dialog = alertDialog
                }
            }
    }
}
