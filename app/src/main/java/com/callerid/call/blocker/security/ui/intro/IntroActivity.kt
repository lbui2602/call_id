package com.callerid.call.blocker.security.ui.intro

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityIntroBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.models.NextIntroEvent
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.callerid.call.blocker.security.ui.premium.PremiumActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.eventbus.EnableSwipingViewPagerEvent
import com.callerid.call.blocker.security.ultil.eventbus.EventBusHelper
import com.callerid.call.blocker.security.ultil.eventbus.UpdateEvent
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.google.android.gms.ads.LoadAdError
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


@AndroidEntryPoint
class IntroActivity : BaseActivity<ActivityIntroBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    private var isButtonClicked = false

    private val introAdList = mutableListOf<String>()
    private val listShowAdsState = mutableListOf<Boolean>()
    private var isPreLoadNativeHome = false

    private var isLoadingIntro = false
    var count = 0

    val introAdapter = IntroAdapter(supportFragmentManager, lifecycle)
    var previousPosition = 0

    private val introCallBack =
        object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                val isSwipingRight = position > previousPosition
                val isSwipingLeft = position < previousPosition

                binding.pager.postDelayed({
                    if (isSwipingRight) { // Khi vuốt sang phải ➡
                        when (previousPosition) {
                            1 -> { // Vuốt từ page 1 → page 2
                                if (!hasNetworkAvailable(this@IntroActivity) ||
                                    !ConsentHelper.getInstance(this@IntroActivity)
                                        .canRequestAds() ||
                                    !AdsConfig.is_load_native_full_intro2 || !Admob.getInstance().isLoadFullAds
                                ) {

                                    binding.pager.setCurrentItem(
                                        3,
                                        true
                                    ) // Chuyển thẳng sang page 3
                                }
                            }

                            3 -> { // Vuốt từ page 4 → page 5
                                if (!hasNetworkAvailable(this@IntroActivity) ||
                                    !ConsentHelper.getInstance(this@IntroActivity)
                                        .canRequestAds() ||
                                    !AdsConfig.is_load_native_full_intro3 || !Admob.getInstance().isLoadFullAds
                                ) {
                                    binding.pager.setCurrentItem(
                                        5,
                                        true
                                    )
                                }
                            }


                        }
                    } else if (isSwipingLeft) {
                        when (previousPosition) {
                            3 -> { // Vuốt từ page 4 → page 3
                                if (!hasNetworkAvailable(this@IntroActivity) ||
                                    !ConsentHelper.getInstance(this@IntroActivity)
                                        .canRequestAds() ||
                                    !AdsConfig.is_load_native_full_intro2 || !Admob.getInstance().isLoadFullAds
                                ) {

                                    binding.pager.setCurrentItem(1, true) // Chuyển thẳng về page 2
                                }
                            }

                            5 -> { // Vuốt từ page 6 → page 5
                                if (!hasNetworkAvailable(this@IntroActivity) ||
                                    !ConsentHelper.getInstance(this@IntroActivity)
                                        .canRequestAds() ||
                                    !AdsConfig.is_load_native_full_intro3 || !Admob.getInstance().isLoadFullAds
                                ) {

                                    binding.pager.setCurrentItem(3, true) // Chuyển thẳng về page 4
                                }
                            }
                        }
                    }

                    previousPosition = position // Cập nhật vị trí trước đó
                }, 100)
            }
        }

    override fun setBinding(layoutInflater: LayoutInflater): ActivityIntroBinding {
        return ActivityIntroBinding.inflate(layoutInflater)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun initView() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBusHelper.register(this)
        }

        binding.pager.apply {
            try {
                binding.pager.adapter =
                    ViewPagerSlideAdapter(this@IntroActivity, calculatePos())
                (getChildAt(0) as RecyclerView).overScrollMode = RecyclerView.OVER_SCROLL_NEVER
                isSaveEnabled = false
                isUserInputEnabled = false
            } catch (e: Exception) {
                Log.e("vtn", "ClassCastException in ViewPager2 setup", e)
            }
        }

        binding.pager.adapter?.let {
        } ?: Log.e("vtr", "ViewPager2 adapter is null")

    }

    private fun calculatePos(): Int {

        return if (Admob.getInstance().isLoadFullAds && !AppBillingHelper.isPremium(this)) {
            if (AdsConfig.is_load_native_full_intro2
                && AdsConfig.is_load_native_full_intro3
            ) {
                0
            } else if (AdsConfig.is_load_native_full_intro2
            ) {
                1
            } else if (AdsConfig.is_load_native_full_intro3
            ) {
                2
            } else {
                3
            }
        } else {
            3
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEvent(event: UpdateEvent) {
        if (event.name == "actionNext") {
            if (binding.pager.currentItem < binding.pager.adapter!!.itemCount - 1) {
                binding.pager.currentItem += 1
            } else {
                if (AdsConfig.isShowIap && Admob.getInstance().isLoadFullAds && !AppBillingHelper.isPremium(
                        this
                    )
                ) {
                    startActivity(Intent(this, PremiumActivity::class.java))
                    finish()
                } else {
                    loadAndShowInterIntro()
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEnableSwipingViewpagerEvent(event: EnableSwipingViewPagerEvent) {
        binding.pager.isUserInputEnabled = true
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onNextIntroEvent(event: NextIntroEvent) {
        binding.pager.currentItem += 1
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun initEvent() {

    }

    private fun loadAndShowInterIntro() {
        if (Admob.getInstance().isLoadFullAds
            && hasNetworkAvailable(this)
            && AdsConfig.is_load_inter_intro
            && ConsentHelper.getInstance(this).canRequestAds()
            && AdsConfig.readyToShowInter()
        ) {

            val idInterIntro =
                Admob.getInstance().getAdItem("inter_intro")?.ids?.firstOrNull() ?: ""
            val idNativeFullAds =
                Admob.getInstance().getAdItem("native_full_all")?.ids?.firstOrNull() ?: ""
            if (AdsConfig.is_load_native_full_all) {
                Admob.getInstance()
                    .loadAndShowInterWithNativeFullScreenFromConfig(
                        this,
                        "inter_intro",
                        "native_full_all",
                        true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                super.onNextAction()
                                nextScreen()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                super.onAdFailedToLoad(p0)
                                nextScreen()
                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        }
                    )
            } else {
                Admob.getInstance()
                    .loadAndShowInterFromConfig(
                        this,
                        "inter_intro",
                        true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                super.onNextAction()
                                nextScreen()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                super.onAdFailedToLoad(p0)
                                nextScreen()
                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        }
                    )
            }

        } else {
            nextScreen()
        }
    }

    private fun nextScreen() {

        if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
            startActivity(Intent(this, DefaultAppPermissionActivity::class.java))
        } else {
            val intent = Intent(this@IntroActivity, HomeActivity::class.java)
            startActivity(
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }

        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBusHelper.unregister(this)
    }


    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, IntroActivity::class.java)
        }
    }
}