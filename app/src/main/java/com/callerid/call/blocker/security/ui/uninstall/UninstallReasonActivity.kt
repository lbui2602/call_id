package com.callerid.call.blocker.security.ui.uninstall

import android.content.Intent
import android.provider.Settings
import android.view.LayoutInflater
import androidx.core.net.toUri
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityUninstallReasonBinding
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ultil.toast
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class UninstallReasonActivity : BaseActivity<ActivityUninstallReasonBinding>() {

    private var currentOption = -1

    fun setUpListener() {
        binding.btnCancel.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    HomeActivity::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
        binding.btnUninstall.setOnClickListener {
            uninstallApp()
        }
        binding.imgBack.setOnClickListener {
            finish()
        }
        binding.llOp1.setOnClickListener {
            changeOption(1)
        }
        binding.llOp2.setOnClickListener {
            changeOption(2)
        }
        binding.llOp3.setOnClickListener {
            changeOption(3)
        }
        binding.llOp4.setOnClickListener {
            changeOption(4)
        }
    }

    private fun uninstallApp() {
        if (currentOption == -1) {
            toast(getString(R.string.txt_please_select_an_option))
            return
        }
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = "package:$packageName".toUri()
        startActivity(intent)
    }

    fun changeOption(option: Int) {
        val listOptionView =
            listOf(binding.rdOption1, binding.rdOption2, binding.rdOption3, binding.rdOption4)

        binding.edtOther.isEnabled = false
        binding.edtOther.setText("")

        listOptionView.forEachIndexed { index, it ->
            it.isSelected = (index == option - 1)
        }
        if (option == 4) binding.edtOther.isEnabled = true

        currentOption = option
    }

    override fun setBinding(layoutInflater: LayoutInflater): ActivityUninstallReasonBinding {
        return ActivityUninstallReasonBinding.inflate(layoutInflater)
    }

    override fun initView() {
        binding.tvTitle.text = getString(R.string.why_uninstall, getString(R.string.app_name))
        binding.edtOther.hint =
            getString(R.string.please_enter_the_reason_why_uninstall_application)
        setUpListener()
    }

}