package com.callerid.call.blocker.security.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.callerid.call.blocker.security.helpers.ACCEPT_CALL
import com.callerid.call.blocker.security.helpers.CallManager
import com.callerid.call.blocker.security.helpers.DECLINE_CALL
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager
import com.callerid.call.blocker.security.ui.home.call.CallActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CallActionReceiver : BroadcastReceiver() {
    @Inject
    lateinit var verifiedCallViewManager: VerifiedCallViewManager
    override fun onReceive(context: Context, intent: Intent) {

        when (intent.action) {
            ACCEPT_CALL -> {
                Log.d("vtn", "onReceive: ACCEPT_CALL")
                verifiedCallViewManager.removeIncomingPopup()
                verifiedCallViewManager.removeEndCallPopup()
                context.startActivity(CallActivity.getStartIntent(context).apply {
                    putExtra("clear_popups", true)
                })
                CallManager.accept()
            }

            DECLINE_CALL -> {
                Log.d("vtn", "onReceive: DECLINE_CALL")
                Log.e("REJECT CALL", "REJECT CALL")
                CallManager.reject()
            }
        }
    }
}
