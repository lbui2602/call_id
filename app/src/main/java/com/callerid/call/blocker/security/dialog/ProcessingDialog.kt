package com.callerid.call.blocker.security.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.CountDownTimer
import android.util.Log
import android.view.Window
import com.callerid.call.blocker.security.R

class ProcessingDialog(context: Context, val onFinish: () -> Unit) : Dialog(context) {
    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setContentView(R.layout.dialog_processing)
        setCancelable(false)
        val countDownTimer = object : CountDownTimer(5000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
            }

            override fun onFinish() {
                try {
                    onFinish.invoke()
                    this@ProcessingDialog.dismiss()
                } catch (e: Exception) {
                    Log.d("vtn", "onFinish: ${e.printStackTrace()}")
                }
            }
        }
        countDownTimer.start()
    }
}