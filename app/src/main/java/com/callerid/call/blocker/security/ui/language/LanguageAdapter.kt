package com.callerid.call.blocker.security.ui.language

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.ItemLanguageBinding
import com.callerid.call.blocker.security.ultil.setBackGroundDrawable


class LanguageAdapter(val onClickLang: OnClickLang) :
    ListAdapter<LanguageModel, LanguageAdapter.LanguageViewHolder>(LanguageDiffCallback()) {

    private var isSplash = true

    private var isLoad = true

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LanguageViewHolder {
        val binding =
            ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LanguageViewHolder(binding)
    }


    override fun onBindViewHolder(holder: LanguageViewHolder, position: Int) {
        holder.bindData(getItem(position))
    }

    fun getSelectedLanguage(): LanguageModel? {
        return currentList.firstOrNull { it.active }
    }

    inner class LanguageViewHolder(val binding: ItemLanguageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindData(languageModel: LanguageModel) {
            binding.txtName.text = languageModel.name
            binding.txtDes.text = languageModel.des
            binding.txtDes.isVisible = languageModel.des.isNotBlank()

            if (languageModel.active) {
                binding.layoutItem.setBackGroundDrawable(R.drawable.bg_item_lang_selected)
                binding.imgSelect.setImageResource(R.drawable.ic_lang_selected)
            } else {
                binding.layoutItem.setBackGroundDrawable(R.drawable.bg_item_lang_not_select)
                binding.imgSelect.setImageResource(R.drawable.ic_lang_normal)

            }

            if (position == 3 && isLoad && isSplash) {
                binding.lottieViewTab.visibility = View.VISIBLE
            } else {
                binding.lottieViewTab.visibility = View.INVISIBLE
            }

            binding.layoutItem.setOnClickListener {
                isLoad = false
                onClickLang.onClick(languageModel.code)
                resetChecked()
                languageModel.active = true
                notifyDataSetChanged()
            }
            when (languageModel.code) {
                "fr" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_lg_french)
                        .into(binding.icLang)
                }

                "es" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_span_flag)
                        .into(binding.icLang)
                }

                "pt" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_por_flag)
                        .into(binding.icLang)
                }

                "en" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_english_flag)
                        .into(binding.icLang)
                }

                "hi" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_hindi_flag)
                        .into(binding.icLang)
                }

                "pt-rBR" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_pt_brazil)
                        .into(binding.icLang)
                }

                "ar" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_arabic)
                        .into(binding.icLang)
                }

                "bn" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_bangle)
                        .into(binding.icLang)
                }

                "ru" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_russia)
                        .into(binding.icLang)
                }

                "tr" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_turkey)
                        .into(binding.icLang)
                }

                "in" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_indonesia)
                        .into(binding.icLang)
                }

                "ko" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_korean)
                        .into(binding.icLang)
                }

                "ja" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_japanese)
                        .into(binding.icLang)
                }

                "zh" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_china)
                        .into(binding.icLang)
                }

                "zh-rTW" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_china)
                        .into(binding.icLang)
                }

                "zh-rCN" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_china)
                        .into(binding.icLang)
                }

                "de" -> {
                    Glide.with(binding.root.context).asBitmap()
                        .load(R.drawable.ic_flag_german)
                        .into(binding.icLang)
                }
            }
        }

        private fun resetChecked() {
            currentList.forEach { it.active = false }
        }
    }

    fun setIsSplash(isSp: Boolean) {
        isSplash = isSp
    }
}

class LanguageDiffCallback : DiffUtil.ItemCallback<LanguageModel>() {
    override fun areItemsTheSame(oldItem: LanguageModel, newItem: LanguageModel): Boolean {
        return oldItem.code == newItem.code
    }

    override fun areContentsTheSame(oldItem: LanguageModel, newItem: LanguageModel): Boolean {
        return oldItem == newItem
    }


}

interface OnClickLang {
    fun onClick(code: String)
}