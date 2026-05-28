package com.callerid.call.blocker.security.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup.LayoutParams
import android.view.Window
import com.callerid.call.blocker.security.databinding.DialogRequestDefaultCallerIdBinding
import com.callerid.call.blocker.security.databinding.DialogRequestDefaultSmsBinding
import com.callerid.call.blocker.security.extensions.screenSize

class DialogRequestDefaultCallerId(context: Context, dismiss: () -> Unit) : Dialog(context) {
    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setCancelable(false)
        val binding = DialogRequestDefaultCallerIdBinding.inflate(LayoutInflater.from(context))
        val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        params.width = (context.screenSize().widthPx * 0.9).toInt()
        setContentView(binding.root, params)

        binding.btnNext.setOnClickListener {
            dismiss.invoke()
            this@DialogRequestDefaultCallerId.dismiss()
        }

    }
}