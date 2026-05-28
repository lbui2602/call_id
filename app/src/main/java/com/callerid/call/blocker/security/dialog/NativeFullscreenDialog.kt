package com.callerid.call.blocker.security.dialog

import android.app.Dialog
import android.content.Context
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.nlbn.ads.R
import com.nlbn.ads.util.Admob

class NativeFullscreenDialog(context: Context, val onDismissListener: () -> Unit) :
    Dialog(context, R.style.FullScreenDialog) {
    var layoutAdsContainer: FrameLayout
    var btnClose: ImageView
    var tvCountDown: TextView

    var countDownTimer: CountDownTimer? = null

    init {
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window?.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        setContentView(com.callerid.call.blocker.security.R.layout.nativead_fullscreen_dialog)

        layoutAdsContainer = findViewById<FrameLayout>(R.id.layoutAdFullScreen)
        btnClose = findViewById<ImageView>(R.id.btn_close)
        tvCountDown = findViewById<TextView>(R.id.tv_count_down)
        countDownTimer = object : CountDownTimer(4000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvCountDown.text = (millisUntilFinished / 1000).toString()
            }

            override fun onFinish() {
                tvCountDown.visibility = View.GONE
                btnClose.setVisibility(View.VISIBLE)
            }
        }
    }

    override fun show() {
        countDownTimer?.cancel()
        countDownTimer?.start()
        window?.decorView?.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
        window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
        super.show()
    }

    fun setNativeAd(nativeAd: NativeAd?) {
        val nativeAdView =
            LayoutInflater.from(context).inflate(R.layout.admod_native_full_screen, null) as NativeAdView?
        layoutAdsContainer.removeAllViews()
        layoutAdsContainer.addView(nativeAdView)
        Admob.getInstance().pushAdsToViewCustom(nativeAd, nativeAdView)
        btnClose.setOnClickListener { v: View? ->
            onDismissListener.invoke()
            dismiss()
        }
    }
}

