package com.callerid.call.blocker.security.ui.premium

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import com.callerid.call.blocker.security.databinding.DialogWatchAdsBinding

class DialogWatchAds(
    context: Context,
    private var listenerYes: (() -> Unit),
    private var listenerNo: (() -> Unit),
) :
    AlertDialog(context) {
    private lateinit var binding: DialogWatchAdsBinding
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
        binding = DialogWatchAdsBinding.inflate(LayoutInflater.from(context))
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        setContentView(binding.root)

    }

    private fun initListener() {
        binding.btnWatchAds.setOnClickListener {
            listenerYes.invoke()
            dismiss()
        }

        binding.btnUpgrade.setOnClickListener {
            listenerNo.invoke()
            dismiss()
        }
    }

}