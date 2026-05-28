package com.callerid.call.blocker.security.services

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.util.Log
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.isOutgoing
import com.callerid.call.blocker.security.extensions.powerManager
import com.callerid.call.blocker.security.helpers.CallManager
import com.callerid.call.blocker.security.helpers.CallNotificationManager
import com.callerid.call.blocker.security.helpers.NoCall
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager
import com.callerid.call.blocker.security.ui.home.call.CallActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class InCallService : InCallService() {
    private val callNotificationManager by lazy { CallNotificationManager(this) }

    @Inject
    lateinit var verifiedCallViewManager: VerifiedCallViewManager

    private val callListener = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            Log.d("vtn", "onStateChanged: ${state.toString()}")
            Log.e("onStateChanged", state.toString())
            if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
                callNotificationManager.cancelNotification()
                verifiedCallViewManager.showEndCallPopup()
            } else {
                callNotificationManager.setupNotification()
            }
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        Log.d("vtn", "onCallAdded: ")
        CallManager.onCallAdded(call)
        CallManager.inCallService = this
        call.registerCallback(callListener)

        Log.e("onCallAdded", "onCallAdded")

        AdsConfig.loadNativeEndCall(applicationContext, AdsConfig.is_load_native_endcall)

        val isScreenLocked =
            (getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
        if (!powerManager.isInteractive || call.isOutgoing() || isScreenLocked || config.alwaysShowFullscreen) {
            try {
                callNotificationManager.setupNotification(true)
                startActivity(CallActivity.getStartIntent(this))
            } catch (e: Exception) {
                // seems like startActivity can throw AndroidRuntimeException and ActivityNotFoundException, not yet sure when and why, lets show a notification
                callNotificationManager.setupNotification()
            }
        } else {
            callNotificationManager.setupNotification()
        }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        Log.d("vtn", "onCallRemoved: ")
        call.unregisterCallback(callListener)
        verifiedCallViewManager.removeIncomingPopup()
        val wasPrimaryCall = call == CallManager.getPrimaryCall()
        CallManager.onCallRemoved(call)
        if (CallManager.getPhoneState() == NoCall) {
            CallManager.inCallService = null
            callNotificationManager.cancelNotification()
            Log.e("CallManager", "onCallRemoved")

            //Comment to fix show view end call and close it recently
            if (CallActivity.isOpenScreen) {
//                startActivity(CallActivity.getStartIntent(this).apply {
//                    putExtra("end_call", true)
//                })
                val intent = Intent("ACTION_CALL_ENDED")
                LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
            }
        } else {
            callNotificationManager.setupNotification()
            if (wasPrimaryCall) {
                startActivity(CallActivity.getStartIntent(this))
            }
        }
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
//        if (audioState != null) {
//            CallManager.onAudioStateChanged(audioState)
//        }
    }

    override fun onDestroy() {
        super.onDestroy()
        callNotificationManager.cancelNotification()
    }
}
