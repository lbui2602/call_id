package com.callerid.call.blocker.security.ui.uninstall

import android.content.Intent
import android.view.LayoutInflater
import androidx.core.view.isVisible
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityUninstallBinding
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UninstallActivity : BaseActivity<ActivityUninstallBinding>() {


    private fun loadNativeUninstall() {
        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this)
                .canRequestAds() && AdsConfig.is_load_native_uninstall && Admob.getInstance().isLoadFullAds
        ) {
//            val idNativeUninstall = Admob.getInstance().getAdItem("native_uninstall").ids[0]
            val idNativeUninstall =
                Admob.getInstance().getAdItem("native_uninstall")?.ids?.firstOrNull() ?: ""
            Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                this@UninstallActivity,
                idNativeUninstall,
                object : NativeCallback() {
                    override fun onNativeAdLoaded(nativeAd: NativeAd) {
                        val adView =
                            LayoutInflater.from(this@UninstallActivity)
                                .inflate(R.layout.native_home_full_ads, null) as NativeAdView
                        binding.frAds.removeAllViews()
                        binding.frAds.addView(adView)
                        Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
                    }

                    override fun onAdFailedToLoad() {
                        binding.frAds.removeAllViews()
                    }
                }
            )
        } else {
            binding.frAds.removeAllViews()
        }
    }


    override fun setBinding(layoutInflater: LayoutInflater): ActivityUninstallBinding {
        return ActivityUninstallBinding.inflate(layoutInflater)
    }

    override fun initView() {
        binding.btnStart.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        binding.btnStart2.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        binding.btnDontUninstall.setOnClickListener {
//            if (!sharePref.isChooseFavorite) {
//                startActivity(Intent(this@UninstallActivity, FavoriteSoundAct::class.java))
//                finish()
//                return@setOnClickListener
//            }
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        binding.imgBack.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        binding.layoutNative.isVisible =
            Admob.getInstance().isLoadFullAds && hasNetworkAvailable(this) && ConsentHelper.getInstance(
                this
            )
                .canRequestAds()
        loadNativeUninstall()
        binding.tvStillUninstall.setOnClickListener {
            if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this)
                    .canRequestAds() && AdsConfig.is_load_inter_uninstall && Admob.getInstance().isLoadFullAds && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(
                    this
                )
            ) {
                val idInterUninstall = Admob.getInstance().getAdItem("inter_uninstall").ids
                val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
                if (AdsConfig.is_load_native_full_all) {
                    Admob.getInstance().loadAndShowInterWithNativeFullScreenFromConfig(
                        this,
                        "inter_uninstall",
                        "native_full_all",
                        true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                super.onNextAction()
                                startActivity(
                                    Intent(
                                        this@UninstallActivity,
                                        UninstallReasonActivity::class.java
                                    )
                                )
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                super.onAdFailedToLoad(p0)
                                startActivity(
                                    Intent(
                                        this@UninstallActivity,
                                        UninstallReasonActivity::class.java
                                    )
                                )
                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
                } else {
                    Admob.getInstance().loadAndShowInterFromConfig(
                        this,
                        "inter_uninstall",
                        true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                super.onNextAction()
                                startActivity(
                                    Intent(
                                        this@UninstallActivity,
                                        UninstallReasonActivity::class.java
                                    )
                                )
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                super.onAdFailedToLoad(p0)
                                startActivity(
                                    Intent(
                                        this@UninstallActivity,
                                        UninstallReasonActivity::class.java
                                    )
                                )
                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
                }

            } else {
                startActivity(
                    Intent(
                        this@UninstallActivity,
                        UninstallReasonActivity::class.java
                    )
                )
            }

        }
    }

}