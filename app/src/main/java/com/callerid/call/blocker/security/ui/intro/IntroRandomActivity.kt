package com.callerid.call.blocker.security.ui.intro

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.LayoutIntroRandomBinding
import com.callerid.call.blocker.security.dialog.NativeFullscreenDialog
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.callerid.call.blocker.security.ui.premium.PremiumActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.google.android.gms.ads.nativead.NativeAd
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.random.Random


@AndroidEntryPoint
class IntroRandomActivity : BaseActivity<LayoutIntroRandomBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    private var nativeFullscreenDialog: NativeFullscreenDialog? = null
    var reloadNativeCount = 0

    override fun setBinding(layoutInflater: LayoutInflater): LayoutIntroRandomBinding {
        return LayoutIntroRandomBinding.inflate(layoutInflater)
    }

    override fun initView() {
        nativeFullscreenDialog = NativeFullscreenDialog(this) {

        }
        loadAdsNativeRandomIntro()
        loadNativeFullSplash()
        updateView()

    }

    private fun updateView() {
        when (Random.nextInt(0, 4)) {
            1 -> {
                binding.imgIntroRandom.setImageResource(R.drawable.img_intro_random_1)
                binding.tvTitle.text = getString(R.string.text_intro_title_random_1)

            }

            2 -> {
                binding.imgIntroRandom.setImageResource(R.drawable.img_intro_random_2)
                binding.tvTitle.text = getString(R.string.text_intro_title_random_2)

            }

            3 -> {
                binding.imgIntroRandom.setImageResource(R.drawable.img_intro_random_3)
                binding.tvTitle.text = getString(R.string.text_intro_title_random_3)

            }

            4 -> {
                binding.imgIntroRandom.setImageResource(R.drawable.img_intro_random_4)
                binding.tvTitle.text = getString(R.string.text_intro_title_random_4)

            }

            else -> {
                binding.imgIntroRandom.setImageResource(R.drawable.img_intro_random_1)
                binding.tvTitle.text = getString(R.string.text_intro_title_random_1)
            }
        }
        binding.tvContinue.setOnSafeClick {
            nextScreen()
        }
        binding.icArr.setOnSafeClick {
            nextScreen()
        }
    }

    private fun nextScreen() {

        if (AdsConfig.isShowIap && Admob.getInstance().isLoadFullAds && !AppBillingHelper.isPremium(
                this
            )
        ) {
            startActivity(Intent(this, PremiumActivity::class.java))
            finish()
        } else {

            if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
                startActivity(Intent(this, DefaultAppPermissionActivity::class.java))
            } else {
                val intent = Intent(this@IntroRandomActivity, HomeActivity::class.java)
                startActivity(
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }

            finish()
        }

//        if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
//            startActivity(Intent(this, DefaultAppPermissionActivity::class.java))
//        } else {
//            val intent = Intent(this@IntroRandomActivity, HomeActivity::class.java)
//            startActivity(
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//            )
//        }
//
//        finish()
    }

    private fun loadAdsNativeRandomIntro() {
        if (hasNetworkAvailable(this) && AdsConfig.is_load_native_random_intro && ConsentHelper.getInstance(
                this
            )
                .canRequestAds()
        ) {
            val idNativeRandom =
                Admob.getInstance().getAdItem("native_random_intro")?.ids?.firstOrNull() ?: ""

            binding.frAds.visibility = View.VISIBLE
            Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                this,
                idNativeRandom,
                object : NativeCallback() {
                    override fun onNativeAdLoaded(nativeAd: NativeAd) {
                        val adView = AdsConfig.viewAdsMedia(this@IntroRandomActivity)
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
//            binding.frAds.removeAllViews()
//            binding.frAds.visibility = View.GONE
            binding.frAds.visibility = View.INVISIBLE
        }
    }

    private fun loadNativeFullSplash() {
        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this)
                .canRequestAds() && AdsConfig.is_load_native_full_splash && Admob.getInstance().isLoadFullAds
        ) {
            Admob.getInstance().loadNativeAdFromConfig(
                this,
                "native_full_splash",
                object : NativeCallback() {
                    override fun onNativeAdLoaded(nativeAd: NativeAd) {
                        if (isFinishing || isDestroyed) return
                        nativeFullscreenDialog?.setNativeAd(nativeAd)
                        nativeFullscreenDialog?.show()
                    }

                    override fun onAdFailedToLoad() {
                        binding.frAds.removeAllViews()
                    }

                    override fun onAdImpression() {
                        super.onAdImpression()
                        if (reloadNativeCount == 0) {
                            reloadNativeCount++
                            Handler(Looper.getMainLooper()).postDelayed({
                                loadNativeFullSplash()
                            }, 2000)
                        }
                    }
                }
            )
        }
    }

    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, IntroRandomActivity::class.java)
        }
    }
}