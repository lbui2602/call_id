package com.callerid.call.blocker.security.ultil.ads

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.callerid.call.blocker.security.BuildConfig
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.ultil.SingleLiveEvent
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.nlbn.ads.banner.BannerPlugin
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper

class AdsConfig {

    companion object {
        internal val _adClickEvent = MutableLiveData<Boolean>()
        val adClickEvent: LiveData<Boolean> get() = _adClickEvent

        internal val isLoadDataLive = SingleLiveEvent<Boolean>()
        val isLoadData: LiveData<Boolean> get() = isLoadDataLive
        fun postLoadDataFalse() {
            isLoadDataLive.postValue(false)
        }

        fun postLoadDataTrue() {
            isLoadDataLive.postValue(true)
        }

        fun postLoadData() {
            isLoadDataLive.postValue(isLoadDataLive.value)
        }

        var nativeAdLangStartSelect: NativeAd? = null
        var nativeAll: NativeAd? = null
        var nativeEndCall: NativeAd? = null
        var nativeAdsHome: NativeAd? = null
        var nativeAdsTool: NativeAd? = null

        var switchBannerCollapseHome = true
        var switchBannerCollapseCalculator = true
        var isDeleteNumber = false

        var interval_show_inter: Long = 15L
        var is_load_native_full_splash = true
        var is_load_native_language = true
        var is_load_native_language_select = true
        var is_load_native_intro1 = true
        var is_load_native_full_intro2 = true
        var is_load_native_intro3 = true
        var is_load_native_full_intro3 = true
        var is_load_native_intro4 = true
        var is_load_inter_intro = true
        var is_load_native_full_all = true
        var is_load_inter_splash = true
        var is_load_inter_splash_from_uninstall = true
        var is_load_native_uninstall = true
        var is_load_inter_uninstall = true
        var is_load_native_permission = true
        var is_load_native_permission_notification = true
        var is_load_native_permission_dialer = true
        var is_load_native_permission_caller_id = true
        var is_load_native_popup_permission = true
        var is_load_banner_all = true
        var is_load_native_exit = true
        var is_load_native_home = true
        var is_load_inter_home = true
        var is_load_inter_tab = true
        var is_load_inter_back = true
        var is_load_inter_search = true
        var is_load_inter_conversation = true
        var is_load_native_detail = true
        var is_load_native_messag_block = true
        var is_load_native_call = true
        var is_load_native_endcall = true
        var is_load_native_random_intro = true
        var is_load_native_setting = true
        var is_load_native_history = true
        var is_load_native_language_setting = true

        var is_load_inter_apply_language = true
        var is_load_native_full_apply_language = true

        var isShowIap = true

        var isSubPremiumSuccess = false
        var link_policy = ""

//        var is_load_native_full_splash = false
//        var is_load_native_language = false
//        var is_load_native_language_select = false
//        var is_load_native_intro1 = false
//        var is_load_native_full_intro2 = false
//        var is_load_native_intro3 = false
//        var is_load_native_full_intro3 = false
//        var is_load_native_intro4 = false
//        var is_load_inter_intro = false
//        var is_load_native_full_all = false
//        var is_load_inter_splash = false
//        var is_load_inter_splash_from_uninstall = false
//        var is_load_native_uninstall = false
//        var is_load_inter_uninstall = false
//        var is_load_native_permission = false
//        var is_load_native_permission_notification = false
//        var is_load_native_permission_dialer = false
//        var is_load_native_permission_caller_id = false
//        var is_load_native_popup_permission = false
//        var is_load_banner_all = false
//        var is_load_native_exit = false
//        var is_load_native_home = false
//        var is_load_inter_home = false
//        var is_load_inter_tab = false
//        var is_load_inter_back = false
//        var is_load_inter_search = false
//        var is_load_inter_conversation = false
//        var is_load_native_detail = false
//        var is_load_native_messag_block = false
//        var is_load_native_call = false
//        var is_load_native_endcall = false
//        var is_load_native_random_intro = false
//        var is_load_native_setting = false
//        var is_load_native_history = false
//        var is_load_native_language_setting = false

        var nativeIntro1: NativeAd? = null

        fun preloadNativeIntro1(context: Context, onNext: () -> Unit) {
            if (hasNetworkAvailable(context) &&
                ConsentHelper.getInstance(context)
                    .canRequestAds() &&
                nativeIntro1 == null &&
                is_load_native_intro1
            ) {
                Admob.getInstance().loadNativeAdFromConfig(
                    context,
                    "native_intro1",
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd?) {
                            nativeIntro1 = nativeAd
                            onNext.invoke()
                        }

                        override fun onAdFailedToLoad() {
                            nativeIntro1 = null
                            onNext.invoke()
                        }

                        override fun onAdImpression() {
                            super.onAdImpression()
                            nativeIntro1 = null
                        }
                    })
            } else {
                onNext.invoke()
            }
        }


        var isRequestNotifyFromSplash = true

        fun showInterBack(context: Context, activity: Activity, intent: Intent?) {
            if (ConsentHelper.getInstance(context).canRequestAds()
                && Admob.getInstance().isLoadFullAds
                && readyToShowInter()
            ) {
                if (is_load_inter_back) {
                    Admob.getInstance().loadAndShowInter(
                        activity as AppCompatActivity,
                        context.getString(R.string.inter_back),
                        true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                super.onNextAction()
                                if (intent != null) {
                                    context.startActivity(intent)
                                }
                                activity.finish()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                onNextAction()
                            }
                        })
                } else {
                    if (intent != null) {
                        context.startActivity(intent)
                    }
                    activity.finish()

                }

            } else {
                if (intent != null) {
                    context.startActivity(intent)
                }
                activity.finish()
            }
        }

        fun postEventFalse() {
            _adClickEvent.postValue(false)
        }

        fun postEventTrue() {
            _adClickEvent.postValue(true)
        }

        fun loadNativeAll(context: Context, isShow: Boolean, viewGroup: ViewGroup?) {
            if (hasNetworkAvailable(context) && ConsentHelper.getInstance(context)
                    .canRequestAds()
            ) {
                Admob.getInstance().loadNativeAdFromConfig(
                    context,
                    "native_all",
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
                            nativeAll = nativeAd
                            if (isShow) {
                                val adView = viewAdsMediaSmall(context)
                                viewGroup?.removeAllViews()
                                viewGroup?.addView(adView)
                                Admob.getInstance().pushAdsToViewCustom(nativeAll, adView)
//                                _adClickEvent.postValue(false)
                            }
                        }

                        override fun onAdFailedToLoad() {
                            nativeAll = null
                            viewGroup?.removeAllViews()
                        }

                        override fun onAdImpression() {
                            super.onAdImpression()
                            nativeAll = null
                        }

                        override fun onAdClick() {
                            super.onAdClick()
                            Log.d("vtn", "onAdClick: ")
                            _adClickEvent.postValue(true)
                        }
                    })
            } else {
                nativeAll = null
                viewGroup?.removeAllViews()
            }

        }


        fun loadNativeEndCall(context: Context, isLoad: Boolean) {
            if (hasNetworkAvailable(context) && ConsentHelper.getInstance(context)
                    .canRequestAds() && isLoad
            ) {
                Admob.getInstance().loadNativeAdFromConfig(
                    context,
                    "native_endcall",
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
                            nativeEndCall = nativeAd

                        }

                        override fun onAdFailedToLoad() {
                            nativeEndCall = null
                        }

                        override fun onAdImpression() {
                            super.onAdImpression()
                            nativeEndCall = null
                        }
                    })
            } else {
                nativeEndCall = null
            }
        }

        fun loadBanner(activity: Activity, bannerView: ViewGroup, shimmer: ViewGroup) {
            if (hasNetworkAvailable(activity) &&
                ConsentHelper.getInstance(activity)
                    .canRequestAds() && is_load_banner_all && !AppBillingHelper.isPremium(activity)
            ) {
                val config = BannerPlugin.Config()
                config.defaultBannerType = BannerPlugin.BannerType.Adaptive
                Admob.getInstance().loadBannerPluginFromConfig(
                    activity,
                    bannerView,
                    shimmer,
                    "banner_all",
                    config
                )
            } else {
                bannerView.removeAllViews()
            }
        }

        var lastTimeResumeAdShowed = 0L
        var lastTimeInterShow = 0L


        fun readyToShowInter(): Boolean {
            return System.currentTimeMillis() - lastTimeInterShow > interval_show_inter * 1000
        }

        fun viewAdsMediaSmallHome(context: Context): NativeAdView {
            return LayoutInflater.from(context)
                .inflate(R.layout.native_home_full_ads, null) as NativeAdView
        }

        fun viewAdsMediaSmall(context: Context): NativeAdView {
            return if (Admob.getInstance().isLoadFullAds) {
                LayoutInflater.from(context)
                    .inflate(R.layout.native_home_full_ads, null) as NativeAdView
            } else {

                LayoutInflater.from(context)
                    .inflate(R.layout.native_admod_home, null) as NativeAdView
            }
        }

        fun viewAdsMedia(context: Context): NativeAdView {
            return if (Admob.getInstance().isLoadFullAds) {
                LayoutInflater.from(context)
                    .inflate(R.layout.ads_native_btn_top_intro, null) as NativeAdView
            } else {
                LayoutInflater.from(context)
                    .inflate(R.layout.native_admod_language, null) as NativeAdView
            }
        }

        fun viewAdsFull(context: Context): NativeAdView {
            return if (Admob.getInstance().isLoadFullAds) {
                LayoutInflater.from(context)
                    .inflate(R.layout.ads_native_lang_full, null) as NativeAdView
            } else {
                LayoutInflater.from(context)
                    .inflate(R.layout.ads_native_intro, null) as NativeAdView
            }
        }

        fun isAppDataClearedOrFirstRun(context: Context): Boolean {
            val prefs = context.getSharedPreferences("PREF_NAME", Context.MODE_PRIVATE)

            val isInitialized = prefs.getBoolean("IS_CLEAR_DATA", false)

            if (!isInitialized) {
                // Đây là lần đầu hoặc sau clear data
                with(prefs.edit()) {
                    putBoolean("IS_CLEAR_DATA", true)
                    putLong("KEY_INSTALL_TIMESTAMP", System.currentTimeMillis())
                    putInt("KEY_LAST_VERSION", BuildConfig.VERSION_CODE)
                    apply()
                }
                return true
            }

            return false

        }

        fun noAds() {
            // 1. Tắt toàn bộ các biến flag quảng cáo (Boolean)
            AdsConfig.apply {
                is_load_inter_splash = false
                is_load_inter_splash_from_uninstall = false
                isShowIap =
                    false // Thường IAP sẽ giữ true nếu bạn muốn bán gói, nhưng ở đây tôi gán false theo yêu cầu
                is_load_native_language = false
                is_load_native_full_splash = false
                is_load_native_language_select = false
                is_load_native_language_setting = false
                is_load_native_intro1 = false
                is_load_native_full_intro2 = false
                is_load_native_intro3 = false
                is_load_native_full_intro3 = false
                is_load_native_intro4 = false
                is_load_inter_intro = false
                is_load_native_full_all = false
                is_load_native_uninstall = false
                is_load_inter_uninstall = false
                is_load_native_permission = false
                is_load_native_permission_notification = false
                is_load_native_permission_dialer = false
                is_load_native_permission_caller_id = false
                is_load_native_popup_permission = false
                is_load_banner_all = false
                is_load_native_exit = false
                is_load_native_home = false
                is_load_inter_home = false
                is_load_inter_tab = false
                is_load_inter_back = false
                is_load_inter_search = false
                is_load_inter_conversation = false
                is_load_native_detail = false
                is_load_native_messag_block = false
                is_load_native_call = false
                is_load_native_endcall = false
                is_load_native_setting = false
                is_load_native_history = false
                is_load_native_random_intro = false
                is_load_inter_apply_language = false
                is_load_native_full_apply_language = false
            }
        }

        fun getIdAdsFromConfig(key: String, fallbackFailure: () -> String): String {
            return Admob.getInstance().getAdItem(key)?.ids?.firstOrNull() ?: fallbackFailure.invoke()
        }
    }
}