package com.callerid.call.blocker.security.ui.apply

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityApplyLanguageBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.PreferenceHelper.Companion.PREF_SHOWED_START_LANGUAGE
import com.callerid.call.blocker.security.ui.intro.IntroActivity
import com.callerid.call.blocker.security.ui.intro.IntroRandomActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.show
import com.google.android.gms.ads.LoadAdError
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ApplyLanguageActivity : BaseActivity<ActivityApplyLanguageBinding>() {

    private var languageCodeSelect = "en"

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    override fun setBinding(layoutInflater: LayoutInflater): ActivityApplyLanguageBinding {
        return ActivityApplyLanguageBinding.inflate(layoutInflater)
    }

    override fun initView() {
        languageCodeSelect = intent.getStringExtra("languageCode") ?: "en"

        binding.btnSave.isEnabled = false
        binding.btnSave.alpha = 0.3f

        when (languageCodeSelect) {
            "hi" -> setInformationLanguage("हिंदी भाषा", "Hindi", R.drawable.ic_hindi_flag)
            "es" -> setInformationLanguage("Español", "Spanish", R.drawable.ic_span_flag)
            "pt-rBR" -> setInformationLanguage(
                "Português",
                "Brazilian Portuguese",
                R.drawable.ic_por_flag
            )

            "pt-BR" -> setInformationLanguage(
                "Português",
                "Brazilian Portuguese",
                R.drawable.ic_por_flag
            )

            "en" -> setInformationLanguage("English", "", R.drawable.ic_english_flag)
            "pt" -> setInformationLanguage("Português", "Portugal", R.drawable.ic_por_flag)
            "fr" -> setInformationLanguage("Français", "French", R.drawable.ic_lg_french)
            "ar" -> setInformationLanguage("اللغة العربية", "Arabic", R.drawable.ic_flag_arabic)
            "ru" -> setInformationLanguage("русский язык", "Russian", R.drawable.ic_flag_russia)
            "de" -> setInformationLanguage("Deutsch", "German", R.drawable.ic_flag_german)
            "ja" -> setInformationLanguage("日本語", "Japanese", R.drawable.ic_flag_japanese)
            "tr" -> setInformationLanguage("Türkçe", "Turkey", R.drawable.ic_flag_turkey)
            "ko" -> setInformationLanguage("한국어", "Korean", R.drawable.ic_flag_korean)
            "in" -> setInformationLanguage(
                "Bahasa Indonèsia",
                "Indonesian",
                R.drawable.ic_flag_indonesia
            )
            "zh" -> setInformationLanguage(
                "简体汉字",
                "Simplified Chinese",
                R.drawable.ic_flag_china
            )

            "zh-rCN" -> setInformationLanguage(
                "简体汉字",
                "Simplified Chinese",
                R.drawable.ic_flag_china
            )

            "zh-rTW" -> setInformationLanguage(
                "繁體漢字",
                "Traditional Chinese",
                R.drawable.ic_flag_china
            )

            else -> setInformationLanguage("English", "", R.drawable.ic_english_flag)

        }

        if (preferenceHelper.isFirstTimeInApp.not() && checkRoleDialer() && checkDefaultCallerIdApp()) {

            Handler(Looper.getMainLooper()).postDelayed({
                binding.btnSave.alpha = 1f
                binding.btnSave.isEnabled = true
                binding.lottieLoading.gone()
                binding.imgDone.show()
            }, 3000)

        } else {
            AdsConfig.preloadNativeIntro1(this) {
                binding.btnSave.alpha = 1f
                binding.btnSave.isEnabled = true
                binding.lottieLoading.gone()
                binding.imgDone.show()
            }
        }

        binding.btnSave.setOnClickListener {
            loadAndShowInterApplyLanguage()
        }
    }

    private fun setInformationLanguage(
        languageName: String,
        languageDescription: String,
        languageImage: Int
    ) {
        if (languageDescription.isEmpty()) {
            binding.txtDes.gone()
        } else {
            binding.txtDes.show()
        }

        binding.txtName.text = languageName
        binding.txtDes.text = languageDescription
        binding.icLang.setImageResource(languageImage)
    }

    private fun loadAndShowInterApplyLanguage() {
        if (Admob.getInstance().isLoadFullAds
            && hasNetworkAvailable(this)
            && AdsConfig.is_load_inter_apply_language
            && ConsentHelper.getInstance(this).canRequestAds()
            && AdsConfig.readyToShowInter()
        ) {

            val idInterApplyLanguage =
                Admob.getInstance().getAdItem("inter_apply_language")?.ids?.firstOrNull() ?: ""
            val idNativeFullApplyLanguage =
                Admob.getInstance().getAdItem("native_full_apply_language")?.ids?.firstOrNull()
                    ?: ""
            if (AdsConfig.is_load_native_full_apply_language) {
                Admob.getInstance()
                    .loadAndShowInterWithNativeFullScreenFromConfig(
                        this,
                        "inter_apply_language",
                        "native_full_apply_language",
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
                        "inter_apply_language",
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
        preferenceHelper.setBoolean(PREF_SHOWED_START_LANGUAGE, true)

        if (preferenceHelper.isFirstTimeInApp.not() && checkRoleDialer() && checkDefaultCallerIdApp()) {
            startActivity(IntroRandomActivity.newIntent(this@ApplyLanguageActivity))
        } else {
            startActivity(
                IntroActivity.newIntent(this)
            )
        }

        finish()
    }
}