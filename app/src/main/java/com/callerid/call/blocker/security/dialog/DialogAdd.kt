package com.callerid.call.blocker.security.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.callerid.call.blocker.security.databinding.LayoutDialogBlockContactBinding
import com.callerid.call.blocker.security.databinding.LayoutDialogDeleteBinding
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.DialogFragment
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.LayoutDialogAddBinding
import com.callerid.call.blocker.security.databinding.LayoutDialogCountryPickerBinding

class DialogAdd: DialogFragment() {

    private var _binding: LayoutDialogAddBinding? = null
    private val binding get() = _binding!!
    var listenerNo: (() -> Unit)? = null
    var listenerYes: ((String) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.dialog)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = LayoutDialogAddBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View,savedInstanceState: Bundle?) {
        super.onViewCreated(view,savedInstanceState)
        this.setCancelable(true)
        initData()
        initListener()
    }

    private fun initData() {

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    override fun onStart() {
        super.onStart()
        dialog?.getWindow()?.setBackgroundDrawableResource(android.R.color.transparent);

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }

    private fun initListener() {
        binding.btnNo.setOnClickListener {
            listenerNo?.invoke()
        }
        binding.btnYes.setOnClickListener {
            listenerYes?.invoke(binding.edtNumber.text.toString())
        }
    }
}