package com.callerid.call.blocker.security.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.LayoutDialogBlockCallTypeBinding
import com.callerid.call.blocker.security.ultil.getAppColor
import com.callerid.call.blocker.security.ultil.popup.BlockCallType
import com.callerid.call.blocker.security.ultil.setBackGroundDrawable
import com.callerid.call.blocker.security.ultil.setOnSafeClick

class DialogBlockCallType(private var typeSelected: BlockCallType) : DialogFragment() {

    var onBlockTypeClicked: ((BlockCallType) -> Unit)? = null
    private var _binding: LayoutDialogBlockCallTypeBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.dialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = LayoutDialogBlockCallTypeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initData()
        initView()
        initListener()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun initData() {
        updateView(typeSelected)
    }


    private fun updateView(newType: BlockCallType){
        when (newType) {
            BlockCallType.AUTO_REJECT -> {
                binding.ctlAutoReject.setBackGroundDrawable(R.drawable.bg_rec_main_10dp)
                binding.ctlSilent.setBackGroundDrawable(R.drawable.bg_rec_stroke_9f9f9f_10dp)
                binding.imgAutoRejectCheck.setImageResource(R.drawable.ic_lang_selected)
                binding.imgSilentCheck.setImageResource(R.drawable.ic_lang_not_selected)
                binding.tvAutoReject.setTextColor(getAppColor(R.color.white))
                binding.tvSilent.setTextColor(getAppColor(R.color.black))
            }
            BlockCallType.SILENT -> {
                binding.imgAutoRejectCheck.setImageResource(R.drawable.ic_lang_not_selected)
                binding.imgSilentCheck.setImageResource(R.drawable.ic_lang_selected)
                binding.ctlAutoReject.setBackGroundDrawable(R.drawable.bg_rec_stroke_9f9f9f_10dp)
                binding.ctlSilent.setBackGroundDrawable(R.drawable.bg_rec_main_10dp)
                binding.tvAutoReject.setTextColor(getAppColor(R.color.black))
                binding.tvSilent.setTextColor(getAppColor(R.color.white))
            }
        }
    }
    private fun initView() {
    }

    private fun initListener() {

        binding.btnYes.setOnSafeClick {
            if (typeSelected == BlockCallType.AUTO_REJECT) {
                onBlockTypeClicked?.invoke(BlockCallType.SILENT)
            } else {
                onBlockTypeClicked?.invoke(BlockCallType.AUTO_REJECT)
            }
        }
        binding.btnNo.setOnSafeClick {
            dismiss()
        }
        binding.ctlAutoReject.setOnSafeClick {
            typeSelected  = BlockCallType.AUTO_REJECT
            updateView(typeSelected)
        }
        binding.ctlSilent.setOnSafeClick {
            typeSelected = BlockCallType.SILENT
            updateView(typeSelected)
        }


    }




}