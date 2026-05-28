package com.callerid.call.blocker.security.ui.premium

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import com.callerid.call.blocker.security.databinding.DialogCongratulationsPremiumBinding

class DialogCongratulationsPremium(
    context: Context,
    private var listenerYes: (() -> Unit),
) :
    AlertDialog(context) {
    private lateinit var binding: DialogCongratulationsPremiumBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.setCancelable(false)

        initData()
        initView()
        initListener()
    }

    private fun initData() {

    }

    private fun initView() {
        binding = DialogCongratulationsPremiumBinding.inflate(LayoutInflater.from(context))
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        setContentView(binding.root)

    }

    private fun initListener() {
        binding.btnContinue.setOnClickListener {
            listenerYes.invoke()
            dismiss()
        }
    }

}