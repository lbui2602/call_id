package com.callerid.call.blocker.security.ui.home.block

import android.content.Intent
import android.content.res.ColorStateList
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentSpamBlockBinding
import com.callerid.call.blocker.security.ui.premium.PremiumActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.nlbn.ads.billing.AppBillingHelper
import com.simplemobiletools.commons.extensions.beVisibleIf


class BlockSpamFragment : BaseFragment<FragmentSpamBlockBinding>() {

    override fun getViewBinding(): FragmentSpamBlockBinding {
        return FragmentSpamBlockBinding.inflate(layoutInflater)
    }

    override fun initView() {
        binding.viewPager.offscreenPageLimit = 1
        binding.viewPager.adapter = CallPagerAdapter(this)


        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateButtonState(position)
            }
        })

        binding.imgPremium.setOnClickListener {
            context?.let { it ->
                try {
                    startActivity(Intent(it, PremiumActivity::class.java).apply {
                        putExtra("open", "home")
                    })

                } catch (e: Exception) {
                    Log.d("vtn", " Err: $e")
                }
            }
        }

        binding.tabSpam.setOnSafeClick {
            binding.viewPager.setCurrentItem(0, true)
        }
        binding.tabBlock.setOnSafeClick {
            binding.viewPager.setCurrentItem(1, true)
        }


    }

    fun forceCurrentTabRefresh() {
        val currentItem = binding.viewPager.currentItem
        val tag = "f$currentItem"
        val fragment = childFragmentManager.findFragmentByTag(tag)
        when (fragment) {
            is BlockFragment -> {
                fragment.forceRefresh()
            }

            is SpamFragment -> {
                fragment.forceRefresh()
            }

        }
    }

    private fun updateButtonState(position: Int) {
        context?.let {
            val unselectedColor = ContextCompat.getColor(it, R.color.color_text_not_select)
            val selectedColorBlock = ContextCompat.getColor(it, R.color.color_primary)
            val selectedColorSpam = ContextCompat.getColor(it, R.color.color_selected_spam)

            binding.tvSpam.setTextColor(ColorStateList.valueOf(if (position == 0) selectedColorSpam else unselectedColor))
            binding.tvBlock.setTextColor(ColorStateList.valueOf(if (position == 1) selectedColorBlock else unselectedColor))

            val spamParams = binding.tabSpam.layoutParams as LinearLayout.LayoutParams
            val blockParams = binding.tabBlock.layoutParams as LinearLayout.LayoutParams
//            spamParams.weight = if (position == 0) 0.7f else 0.3f
//            blockParams.weight = if (position == 1) 0.7f else 0.3f
//            binding.tabSpam.layoutParams = spamParams
//            binding.tabBlock.layoutParams = blockParams

            binding.viewSelectedSpam.beVisibleIf(position == 0)
            binding.viewSelectedBlock.beVisibleIf(position == 1)

            binding.imgSpam.beVisibleIf(position == 0)
            binding.imgBlock.beVisibleIf(position == 1)

//            binding.tabSpam.alpha = if (position == 0) 1.0f else 0.5f
//            binding.tabBlock.alpha = if (position == 1) 1.0f else 0.5f

//            binding.tabSpam.setBackgroundResource(if (position == 0) R.drawable.ic_bg_tab_red_left else 0)
//            binding.tabBlock.setBackgroundResource(if (position == 1) R.drawable.ic_bg_tab_blue_right else 0)
        }


    }

    override fun getObservable() {
    }

    class CallPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int {
            return 2
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> SpamFragment()
                1 -> BlockFragment()
                else -> SpamFragment()
            }
        }
    }


    override fun onResume() {
        super.onResume()

        context?.let { context ->
            if (!AppBillingHelper.isPremium(context) && AdsConfig.isShowIap) {
                binding.imgPremium.visibility = View.VISIBLE
            } else {
                binding.imgPremium.visibility = View.GONE
            }
        }
    }


}