package com.callerid.call.blocker.security.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import com.callerid.call.blocker.security.databinding.LayoutDialogBlockContactBinding
import com.callerid.call.blocker.security.databinding.LayoutDialogDeleteBinding
import androidx.core.graphics.drawable.toDrawable

class DialogDelete(
    context: Context,
    var binding: LayoutDialogDeleteBinding,
    var style: Int
) :
    AlertDialog(context, style) {
    var listenerNo: (() -> Unit)? = null
    var listenerYes: (() -> Unit)? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.setCancelable(true)
        initData()
        initView()
        initListener()
    }

    private fun initData() {
    }

    private fun initView() {
        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        setContentView(binding.root)
    }

    private fun initListener() {
        binding.btnNo.setOnClickListener {
            listenerNo?.invoke()
        }
        binding.btnYes.setOnClickListener {
            listenerYes?.invoke()
        }
    }
}