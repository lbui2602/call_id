package com.callerid.call.blocker.security.ui.intro

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.widget.AppCompatButton
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentIntroBinding
import com.callerid.call.blocker.security.models.NextIntroEvent
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.eventbus.EnableSwipingViewPagerEvent
import com.callerid.call.blocker.security.ultil.eventbus.UpdateEvent
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import org.greenrobot.eventbus.EventBus

class FragmentIntro : BaseFragment<FragmentIntroBinding>() {

    private val introAdList = mutableListOf<String>()

    private val introAdListFull = mutableListOf<String>()

    private var positionFullAds = 0

    private val _adClickEventIntro = MutableLiveData<Boolean>()
    private val adClickEventIntro: LiveData<Boolean> get() = _adClickEventIntro

    override fun onAttach(context: Context) {

        super.onAttach(context)

        context.let {
            introAdList.add("native_intro1")
            introAdList.add(if (Admob.getInstance().isLoadFullAds) "native_intro4" else "native_intro3")
            introAdListFull.add("native_full_intro2")
            introAdListFull.add("native_full_intro3")
        }
    }

    override fun getViewBinding(): FragmentIntroBinding {
        return FragmentIntroBinding.inflate(layoutInflater)
    }

    override fun initView() {

        adClickEventIntro.observe(viewLifecycleOwner) { checked ->
            if (checked) loadNativeIntroFull(positionFullAds)
        }
        initData()
    }

    override fun getObservable() {
    }

    fun initData() {
        arguments?.let {
            it.getInt(KEY_POSITION).also { position ->
                binding.imgBanner.setImageResource(
                    ViewPagerSlideAdapter.IntroPage.getImageResId(
                        position
                    )
                )
                binding.textIntroduceTitle.text = context?.let {
                    getString(
                        ViewPagerSlideAdapter.IntroPage.getIntroduceTitle(position),
                        it
                    )
                }
                binding.textIntroduceDescription.text = context?.let {
                    getString(
                        ViewPagerSlideAdapter.IntroPage.getIntroduceDescription(position),
                        it
                    )
                }

                binding.tvSwitch.setOnClickListener {
                    EventBus.getDefault().post(UpdateEvent("actionNext"))
                }
                Glide.with(binding.lottieViewIcon.context).load(R.raw.json_swipe1)
                    .into(binding.lottieViewIcon)

                updateDotIndicator(position)

                when (position) {
                    0 -> {
                        binding.layoutAds.visibility = View.VISIBLE
                        binding.layoutAdsFull.visibility = View.GONE

                        binding.lottieViewIcon.visibility = View.GONE

                        if (AdsConfig.is_load_native_intro1) {
                            binding.frNativeAds.visibility = View.VISIBLE
                            loadNativeIntro(0)
                        } else {
                            binding.frNativeAds.removeAllViews()
                            EventBus.getDefault().post(EnableSwipingViewPagerEvent())
                        }
                    }

                    1 -> {
                        binding.layoutAds.visibility = View.VISIBLE
                        binding.layoutAdsFull.visibility = View.GONE

                        binding.frNativeAds.visibility = View.GONE
                        if (Admob.getInstance().isLoadFullAds) {
                            binding.lottieViewIcon.visibility = View.VISIBLE
                        } else {
                            binding.lottieViewIcon.visibility = View.INVISIBLE
                        }
                        //
                    }

                    2 -> {
                        binding.layoutAds.visibility = View.GONE
                        binding.layoutAdsFull.visibility = View.VISIBLE

                        binding.lottieViewIcon.visibility = View.GONE

                        if (AdsConfig.is_load_native_full_intro2 && Admob.getInstance().isLoadFullAds) {
                            binding.frAdsFull.visibility = View.VISIBLE
                            positionFullAds = 0
                            loadNativeIntroFull(0)
                        } else {
                            binding.frAdsFull.removeAllViews()
                        }
                        //
//                        binding.lottieViewIcon.visibility = View.VISIBLE
                    }

                    3 -> {
                        binding.layoutAds.visibility = View.VISIBLE
                        binding.layoutAdsFull.visibility = View.GONE

                        binding.frNativeAds.visibility = View.GONE
                        if (Admob.getInstance().isLoadFullAds) {
                            binding.lottieViewIcon.visibility = View.VISIBLE
                        } else {
                            binding.lottieViewIcon.visibility = View.INVISIBLE
                        }
                        Log.d(
                            "vtn",
                            "intro: is_load_native_intro3 ${AdsConfig.is_load_native_intro3} % ${Admob.getInstance().isLoadFullAds.not()} "
                        )
                        if (AdsConfig.is_load_native_intro3 && Admob.getInstance().isLoadFullAds.not()) {
                            binding.frNativeAds.visibility = View.VISIBLE
                            loadNativeIntro(1)

                            Log.d("vtn", "intro: is_load_native_intro3")

                        } else {
                            binding.frNativeAds.removeAllViews()
                            Log.d("vtn", "intro: is_load_native_intro3 removeAllViews")

                        }
                        //
//                        binding.lottieViewIcon.visibility = View.VISIBLE
                    }

                    4 -> {
                        binding.layoutAds.visibility = View.GONE
                        binding.layoutAdsFull.visibility = View.VISIBLE

                        binding.lottieViewIcon.visibility = View.GONE

                        if (AdsConfig.is_load_native_full_intro3 && Admob.getInstance().isLoadFullAds) {
                            binding.frAdsFull.visibility = View.VISIBLE
                            positionFullAds = 1
                            loadNativeIntroFull(1)
                        } else {
                            binding.frAdsFull.removeAllViews()
                        }
                        //
//                        binding.lottieViewIcon.visibility = View.VISIBLE
                    }

                    5 -> {
                        binding.layoutAds.visibility = View.VISIBLE
                        binding.layoutAdsFull.visibility = View.GONE

                        binding.lottieViewIcon.visibility = View.GONE

                        if (AdsConfig.is_load_native_intro4 && Admob.getInstance().isLoadFullAds) {
                            binding.frNativeAds.visibility = View.VISIBLE
                            loadNativeIntro(1)
                        } else {
                            binding.frNativeAds.removeAllViews()
                        }

//                        binding.lottieViewIcon.visibility = View.VISIBLE
                    }

                }
            }
        }
    }


    private fun updateDotIndicator(position: Int) {
        when (position) {
            0 -> {
                binding.view1.setImageResource(R.drawable.ic_current_dot_page)
                binding.view2.setImageResource(R.drawable.ic_dot_page)
                binding.view3.setImageResource(R.drawable.ic_dot_page)
                binding.view4.setImageResource(R.drawable.ic_dot_page)
            }

            1 -> {
                binding.view1.setImageResource(R.drawable.ic_dot_page)
                binding.view2.setImageResource(R.drawable.ic_current_dot_page)
                binding.view3.setImageResource(R.drawable.ic_dot_page)
                binding.view4.setImageResource(R.drawable.ic_dot_page)
            }

            2, 3 -> {
                binding.view1.setImageResource(R.drawable.ic_dot_page)
                binding.view2.setImageResource(R.drawable.ic_dot_page)
                binding.view3.setImageResource(R.drawable.ic_current_dot_page)
                binding.view4.setImageResource(R.drawable.ic_dot_page)
            }

            4, 5 -> {
                binding.view1.setImageResource(R.drawable.ic_dot_page)
                binding.view2.setImageResource(R.drawable.ic_dot_page)
                binding.view3.setImageResource(R.drawable.ic_dot_page)
                binding.view4.setImageResource(R.drawable.ic_current_dot_page)
            }
        }
    }

    private fun loadNativeIntroFull(position: Int) {
        context?.let {
            if (hasNetworkAvailable(it) && ConsentHelper.getInstance(it)
                    .canRequestAds()
            ) {

                Admob.getInstance()
                    .loadNativeAdFromConfig(
                        it,
                        introAdListFull[position],
                        object : NativeCallback() {
                            override fun onNativeAdLoaded(nativeAd: NativeAd?) {
                                val adView =
                                    LayoutInflater.from(it)
                                        .inflate(
                                            R.layout.ads_native_full_screen,
                                            null
                                        ) as NativeAdView
                                binding.frAdsFull.removeAllViews()
                                binding.frAdsFull.addView(adView)
                                Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
                                val btnNext = adView.findViewById<AppCompatButton>(R.id.btn_next)
                                btnNext.isVisible = true
                                btnNext.setOnClickListener {
                                    EventBus.getDefault().post(NextIntroEvent())
                                }
                            }

                            override fun onAdFailedToLoad() {
//                            binding.frAdsFull.visibility = View.GONE

                            }

                            override fun onAdClick() {
                                super.onAdClick()
                                _adClickEventIntro.postValue(true)
                            }
                        })
            } else {
//            binding.frAdsFull.visibility = View.GONE
            }
        }


    }

    private fun loadNativeIntro(position: Int) {
        context?.let {
            if (hasNetworkAvailable(it) && ConsentHelper.getInstance(it)
                    .canRequestAds()
            ) {
                binding.lottieViewIcon.gone()
                binding.frNativeAds.visible()
                if (position == 0 && AdsConfig.nativeIntro1 != null) {
                    val adView = AdsConfig.viewAdsFull(it)
                    val nativeAdView = adView as NativeAdView
                    binding.frNativeAds.removeAllViews()
                    binding.frNativeAds.addView(adView)
                    Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeIntro1, nativeAdView)

                    EventBus.getDefault().post(EnableSwipingViewPagerEvent())

                } else {
                    Admob.getInstance().loadNativeAdFromConfig(
                        it,
                        introAdList[position],
                        object : NativeCallback() {
                            override fun onNativeAdLoaded(nativeAd: NativeAd?) {
                                val adView = AdsConfig.viewAdsFull(it)
                                val nativeAdView = adView as NativeAdView
                                binding.frNativeAds.removeAllViews()
                                binding.frNativeAds.addView(adView)
                                Admob.getInstance().pushAdsToViewCustom(nativeAd, nativeAdView)
                                if (position == 0) {
                                    EventBus.getDefault().post(EnableSwipingViewPagerEvent())
                                }
                            }

                            override fun onAdFailedToLoad() {
                                binding.frNativeAds.removeAllViews()
                                if (position == 0) {
                                    EventBus.getDefault().post(EnableSwipingViewPagerEvent())
                                }
                            }
                        }
                    )
                }
            } else {
                binding.frNativeAds.removeAllViews()
            }
        }

    }


    companion object {
        const val KEY_POSITION = "KEY_POSITION"

        @JvmStatic
        fun newInstance(position: Int): FragmentIntro {
            return FragmentIntro().apply {
                arguments = bundleOf(KEY_POSITION to position)
            }
        }
    }
}
