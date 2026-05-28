package com.callerid.call.blocker.security.ui.home.call

import android.content.Intent
import android.content.res.ColorStateList
import android.util.Log
import android.view.View
import android.widget.PopupWindow
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentCallBinding
import com.callerid.call.blocker.security.models.ClearAllRecent
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ui.home.contact.ContactListFragment
import com.callerid.call.blocker.security.ui.home.search.SearchNumberActivity
import com.callerid.call.blocker.security.ui.premium.PremiumActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.popup.PopupUtil
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.visible
import com.nlbn.ads.billing.AppBillingHelper
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.hideKeyboard
import com.simplemobiletools.commons.extensions.onTextChangeListener
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

@AndroidEntryPoint
class CallFragment : BaseFragment<FragmentCallBinding>() {


    var callPagerAdapter: CallPagerAdapter? = null
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()

    private var currentPosition = 0
    override fun getViewBinding(): FragmentCallBinding {
        return FragmentCallBinding.inflate(layoutInflater)
    }

    private var popupWindow: PopupWindow? = null
    override fun initView() {
        binding.tvSearch.clearFocus()
        callPagerAdapter = CallPagerAdapter(this)
        binding.viewPager.adapter = callPagerAdapter

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentPosition = position
                updateButtonState(position)
                binding.editSearch.isVisible = position != 0
                binding.tvSearch.isVisible = position == 0
                val fragment = childFragmentManager.findFragmentByTag("f$position")
                when (fragment) {
                    is FavoriteFragment -> {
                        fragment.forceRefresh()
                    }

                    is ContactListFragment -> {
                        fragment.forceRefresh()
                    }

                    is RecentFragment -> {
                        fragment.forceRefresh()
                    }
                }

            }
        })

        PopupUtil.popupMoreHome(
            binding.root.context,
            actionOutgoingCall = {
                context?.let {
                    startActivity(
                        FilterCallLogActivity.newIntent(
                            it,
                            FilterCallLogActivity.OUTGOING_CALL
                        )
                    )
                }

            },
            actionMissed = {
                context?.let {
                    startActivity(
                        FilterCallLogActivity.newIntent(
                            it,
                            FilterCallLogActivity.MISSED_CALL
                        )
                    )
                }
            },
            actionIncoming = {
                context?.let {
                    startActivity(
                        FilterCallLogActivity.newIntent(
                            it,
                            FilterCallLogActivity.INCOMING_CALL
                        )
                    )
                }
            },
            actionSpam = {

            },
            actionBlock = {
                context?.let {
                    startActivity(
                        FilterCallLogActivity.newIntent(
                            it,
                            FilterCallLogActivity.BLOCKED_CALL
                        )
                    )
                }
            },
            actionClearAll = {
                EventBus.getDefault().post(ClearAllRecent())
            },
            actionDismiss = {
                dialogStateViewModel.isShowingDialog.postValue(false)
            },
            popup = {
                popupWindow = it
            }
        )



        binding.imgMoreRecent.setOnSafeClick {
            dialogStateViewModel.isShowingDialog.postValue(true)
            popupWindow?.showAsDropDown(binding.imgMoreRecent)
        }

        binding.tabRecent.setOnClickListener {
            binding.viewSearch.gone()
            binding.viewToolBar.visible()
            binding.viewPager.setCurrentItem(0, false)
        }
        binding.tabContact.setOnClickListener {
            binding.viewPager.setCurrentItem(1, false)
        }
        binding.tabFavourite.setOnClickListener {
            binding.viewPager.setCurrentItem(2, false)
        }
        binding.tvSearch.setOnClickListener {
            context?.let {
                startActivity(Intent(it, SearchNumberActivity::class.java))
            }
        }

        binding.imgSearchRecent.setOnSafeClick {
            if (currentPosition != 0) {
                binding.viewSearch.visible()
                binding.viewToolBar.gone()
            } else {
                context?.let { startActivity(Intent(it, SearchNumberActivity::class.java)) }
            }
        }
        binding.imgCloseSearch.setOnSafeClick {
            binding.viewSearch.gone()
            binding.viewToolBar.visible()
            requireActivity().hideKeyboard()
        }

        binding.editSearch.onTextChangeListener {
            callPagerAdapter?.getCurrentFragment(binding.viewPager.currentItem)
                ?.onSearchQueryChanged(it.toString())
        }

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

    }

    fun forceCurrentTabRefresh() {
        val currentItem = binding.viewPager.currentItem
        val tag = "f$currentItem"
        val fragment = childFragmentManager.findFragmentByTag(tag)
        when (fragment) {
            is FavoriteFragment -> {
                if (fragment.view != null) {
                    fragment.forceRefresh()
                }
            }

            is ContactListFragment -> {
                if (fragment.view != null) {
                    fragment.forceRefresh()
                }
            }

            is RecentFragment -> {
                if (fragment.view != null) {
                    fragment.forceRefresh()
                }
            }
        }
    }

    fun forceRecentFragmentRefresh() {
        val recentFragment = childFragmentManager.findFragmentByTag("f0") as? RecentFragment
        if (recentFragment?.view != null) {
            recentFragment.forceRefresh()
        }
    }

    private fun updateButtonState(position: Int) {
        context?.let {
            val unselectedColor = ContextCompat.getColor(it, R.color.color_text_not_select)
            val selectedColorRecent = ContextCompat.getColor(it, R.color.color_primary)
            val selectedColorContact = ContextCompat.getColor(it, R.color.color_D47A00)
            val selectedColorFavourite = ContextCompat.getColor(it, R.color.color_DA2E29)
            val selectedLineColor = ContextCompat.getColor(it, R.color.color_primary)
            val unselectLineColor = ContextCompat.getColor(it, R.color.color_line_not_select)


            binding.tvRecent.setTextColor(ColorStateList.valueOf(if (position == 0) selectedColorRecent else unselectedColor))
            binding.tvContact.setTextColor(ColorStateList.valueOf(if (position == 1) selectedColorRecent else unselectedColor))
            binding.tvFavourite.setTextColor(ColorStateList.valueOf(if (position == 2) selectedColorRecent else unselectedColor))

            binding.imgRecent.beVisibleIf(position == 0)
            binding.imgContact.beVisibleIf(position == 1)
            binding.imgFavourite.beVisibleIf(position == 2)

//            binding.tabRecent.setBackgroundResource(if (position == 0) R.drawable.bg_top_white else 0)
//            binding.tabContact.setBackgroundResource(if (position == 1) R.drawable.bg_top_white else 0)
//            binding.tabFavourite.setBackgroundResource(if (position == 2) R.drawable.bg_top_white else 0)

            binding.viewSelectRecent.setBackgroundColor(if (position == 0) selectedLineColor else unselectLineColor)
            binding.viewSelectContact.setBackgroundColor(if (position == 1) selectedLineColor else unselectLineColor)
            binding.viewSelectFavourite.setBackgroundColor(if (position == 2) selectedLineColor else unselectLineColor)
        }


    }

    override fun getObservable() {
    }

    class CallPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        val fragmentList =
            mutableListOf(RecentFragment(), ContactListFragment(), FavoriteFragment())

        override fun getItemCount(): Int {
            return fragmentList.size
        }

        override fun createFragment(position: Int): Fragment {
            return fragmentList[position]
        }

        fun getCurrentFragment(position: Int): BaseFragment<*>? {
            return fragmentList[position]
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