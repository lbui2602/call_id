package com.callerid.call.blocker.security.ui.language

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityLanguageBinding
import com.callerid.call.blocker.security.dialog.NativeFullscreenDialog
import com.callerid.call.blocker.security.dialog.ProcessingDialog
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.PreferenceHelper.Companion.PREF_SHOWED_START_LANGUAGE
import com.callerid.call.blocker.security.ui.apply.ApplyLanguageActivity
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.intro.IntroActivity
import com.callerid.call.blocker.security.ui.intro.IntroRandomActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setLocaleApp
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.helpers.SystemUtilCommon
import com.simplemobiletools.commons.helpers.SystemUtilCommon.getLanguageApp
import com.simplemobiletools.commons.helpers.SystemUtilCommon.saveLocale
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class LanguageActivity : BaseActivity<ActivityLanguageBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    lateinit var languageAdapter: LanguageAdapter
    var count = 0
    val languages = mutableListOf<LanguageModel>()
    var showAds = true
    var nativeAdLanguageSelected: NativeAd? = null
    var fromSplash = false
    private var nativeFullscreenDialog: NativeFullscreenDialog? = null
    var reloadNativeCount = 0
    override fun setBinding(layoutInflater: LayoutInflater): ActivityLanguageBinding {
        return ActivityLanguageBinding.inflate(layoutInflater)
    }

    override fun initView() {
        setTextWithFirstUse()
        initData()
        setupListLanguage()
        initEvent()
        setListeners()
        AdsConfig.adClickEvent.observe(this) { clicked ->
            if (clicked) loadNativeLanguageSetting()
        }
    }

    private fun setTextWithFirstUse() {
        if (preferenceHelper.isFirstTimeInApp) {
            val langCode = if (preferenceHelper.getString(PreferenceHelper.PREF_CURRENT_LANGUAGE) == null) {
                Resources.getSystem().configuration.locales.get(0).language
            } else {
                preferenceHelper.getString(PreferenceHelper.PREF_CURRENT_LANGUAGE)
            }
            SystemUtilCommon.changeLang(langCode, this@LanguageActivity)
            binding.tvTitleStart.text = getString(R.string.string_language)
            binding.tvContent.text = getString(R.string.please_select_language_to_continue)
        }
    }

    private fun setListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun initData() {
        languages.add(LanguageModel("हिंदी भाषा", "Hindi", "hi"))
        languages.add(LanguageModel("Español", "Spanish", "es"))
        languages.add(LanguageModel("Português", "Portugal", "pt"))
        languages.add(LanguageModel("English", "", "en"))
        languages.add(LanguageModel("Português", "Brazilian Portuguese", "pt-rBR"))
        languages.add(LanguageModel("Français", "French", "fr"))
        languages.add(LanguageModel("اللغة العربية", "Arabic", "ar"))
        languages.add(LanguageModel("বাংলা", "Bengali", "bn"))
        languages.add(LanguageModel("Pусский язык", "Russian", "ru"))
        languages.add(LanguageModel("Deutsch","German", "de"))
        languages.add(LanguageModel("日本語","Japanese", "ja"))
        languages.add(LanguageModel("한국어","Korean", "ko"))
        languages.add(LanguageModel("Türkçe","Turkey", "tr"))
        languages.add(LanguageModel("Bahasa Indonèsia","Indonesian", "in"))
        languages.add(LanguageModel("简体汉字","Simplified Chinese ", "zh"))
        languages.add(LanguageModel("繁體漢字","Traditional Chinese", "zh-rTW"))
    }

    private fun initListLanguage(selectedLanguage: String) {

        val languageFound = languages.firstOrNull { it.code == selectedLanguage }
        if (languageFound != null) {
            languages.remove(languageFound)
            languages.add(3, languageFound)
        } else {
            val englishLanguage = languages.find { it.code == "en" }
            englishLanguage?.let {
                languages.remove(it)
                languages.add(3, it)
            }
        }

        if (!fromSplash) {
            if (languages.any { it.code == selectedLanguage }) {
                languages.first { it.code == selectedLanguage }.active = true
            } else {
                languages.first { it.code == "en" }.active = true
            }
        }

        languageAdapter = LanguageAdapter(object : OnClickLang {
            override fun onClick(code: String) {
                if (fromSplash) {
                    binding.btnDone.isEnabled = true
                    binding.btnDone.alpha = 1F
                    if (showAds) {
                        loadAdsNativeLanguageSelect()
                        binding.lavLanguageTap.visible()
                        showAds = false
                    }
                } else {
                    binding.btnDone.isEnabled = true
                }

                textTranslateHeader(code)
            }

        })
        binding.lvLanguage.adapter = languageAdapter
        languageAdapter.submitList(languages)
        languageAdapter.setIsSplash(fromSplash)
    }

    private fun setupListLanguage() {
        fromSplash = intent.getBooleanExtra(FROM_SPLASH, false)
        if (fromSplash) {
            nativeFullscreenDialog = NativeFullscreenDialog(this) {

            }
            loadNativeLanguage()
            loadNativeFullSplash()
            val locale = Locale.getDefault()
            val languageCode = getLanguage()
            initListLanguage(
                when (languageCode) {
                    "pt-BR" -> "pt-rBR"
                    "zh-TW" -> "zh-rTW"
                    else -> languageCode
                }
            )
            binding.btnBack.visibility = View.GONE
            binding.btnDone.isEnabled = false
            binding.btnDone.alpha = 0.1F

        } else {
            loadNativeLanguageSetting()
            binding.btnBack.visibility = View.VISIBLE
            binding.tvContent.visibility = View.GONE
            val selectedLanguage =
                preferenceHelper.getString(PreferenceHelper.PREF_CURRENT_LANGUAGE)
            initListLanguage(selectedLanguage ?: "")
            if (selectedLanguage != null) {
                textTranslateHeader(selectedLanguage)
            }
        }

    }

    private fun getLanguage(): String {
        Locale.getDefault().displayLanguage
        val lang = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Resources.getSystem().configuration.locales[0].language
        } else {
            Resources.getSystem().configuration.locale.language
        }

        Log.d("vtn", "getLanguage: languageCode: $lang")

        return if (!getLanguageApp()
                .contains(lang)
        ) {
            "en"
        } else {
            lang
        }
    }

    private fun initEvent() {
        binding.btnDone.setOnClickListener {
            val selectedLanguage = languageAdapter.getSelectedLanguage()
            if (selectedLanguage == null) {
                Toast.makeText(
                    this,
                    getString(R.string.string_please_select_language),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                if (nativeAdLanguageSelected == null) {
                    val processingDialog = ProcessingDialog(this) {
                        setLocaleApp(selectedLanguage.code)
                        saveLocale(this, selectedLanguage.code)
                        preferenceHelper.setString(
                            PreferenceHelper.PREF_CURRENT_LANGUAGE,
                            selectedLanguage.code
                        )
                        navigateScreen(selectedLanguage.code)
                    }
                    processingDialog.show()
                } else {
                    setLocaleApp(selectedLanguage.code)
                    saveLocale(this, selectedLanguage.code)
                    preferenceHelper.setString(
                        PreferenceHelper.PREF_CURRENT_LANGUAGE,
                        selectedLanguage.code
                    )
                    navigateScreen(selectedLanguage.code)
                }
            }
        }
    }


    fun navigateScreen(languageCodeSelect:String) {
        if (fromSplash) {
            preferenceHelper.setBoolean(PREF_SHOWED_START_LANGUAGE, true)

            if (Admob.getInstance().isLoadFullAds) {
                startActivity(Intent(this, ApplyLanguageActivity::class.java).apply {
                    putExtra("languageCode", languageCodeSelect)
                })
            } else {
                if (preferenceHelper.isFirstTimeInApp.not() && checkRoleDialer() && checkDefaultCallerIdApp()) {
                    startActivity(IntroRandomActivity.newIntent(this@LanguageActivity))
                } else {
                    startActivity(
                        IntroActivity.newIntent(this)
                    )
                }
            }
            finish()

        } else {
            val intent = Intent(this@LanguageActivity, HomeActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finishAffinity()

        }
    }

    private fun textTranslateHeader(stringLanguage: String) {
        when (stringLanguage) {
            "en" -> {
                binding.tvTitleStart.text = "Language"
                binding.tvContent.text = "Please select language to continue"
            }

            "fr" -> {
                binding.tvTitleStart.text = "Langue"
                binding.tvContent.text = "Veuillez sélectionner la langue pour continuer"
            }

            "hi" -> {
                binding.tvTitleStart.text = "भाषा"
                binding.tvContent.text = "कृपया जारी रखने के लिए भाषा चुनें"
            }

            "pt-rBR" -> {
                binding.tvTitleStart.text = "Linguagem"
                binding.tvContent.text = "Selecione o idioma para continuar"
            }

            "es" -> {
                binding.tvTitleStart.text = "Idioma"
                binding.tvContent.text = "Por favor seleccione el idioma para continuar"
            }

            "de" -> {
                binding.tvTitleStart.text = "Sprache"
                binding.tvContent.text = "Bitte wählen Sie die Sprache aus, um fortzufahren"
            }

            "ar" -> {
                binding.tvTitleStart.text = "لغة"
                binding.tvContent.text = "الرجاء تحديد اللغة للمتابعة"
            }

            "tr" -> {
                binding.tvTitleStart.text = "Dil"
                binding.tvContent.text = "Devam etmek için lütfen dili seçin"
            }

            "ko" -> {
                binding.tvTitleStart.text = "언어"
                binding.tvContent.text = "계속하려면 언어를 선택하세요."
            }

            "ja" -> {
                binding.tvTitleStart.text = "言語"
                binding.tvContent.text = "続行するには言語を選択してください"
            }

            "ru" -> {
                binding.tvTitleStart.text = "Язык"
                binding.tvContent.text = "Пожалуйста, выберите язык, чтобы продолжить"
            }

            "zh" -> {
                binding.tvTitleStart.text = "语言"
                binding.tvContent.text = "请选择语言以继续"
            }

            "zh-rTW" -> {
                binding.tvTitleStart.text = "語言"
                binding.tvContent.text = "請選擇語言以繼續"
            }

            "bn" -> {
                binding.tvTitleStart.text = "ভাষা"
                binding.tvContent.text = "চালিয়ে যেতে ভাষা নির্বাচন করুন"
            }

            "pt" -> {
                binding.tvTitleStart.text = "Linguagem"
                binding.tvContent.text = "Selecione o idioma para continuar"
            }
        }
    }


    private fun loadNativeLanguage() {
        try {
            if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this)
                    .canRequestAds() && AdsConfig.is_load_native_language
            ) {

                Admob.getInstance().loadNativeAdFromConfig(
                    this,
                    "native_language",
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
                            val adView = AdsConfig.viewAdsFull(this@LanguageActivity)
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

        } catch (e: Exception) {
            binding.frAds.removeAllViews()
        }

    }

    private fun loadNativeFullSplash() {
        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this)
                .canRequestAds() && AdsConfig.is_load_native_full_splash && Admob.getInstance().isLoadFullAds && AdsConfig.is_load_inter_splash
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

    private fun loadNativeLanguageSetting() {
        try {
            if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this)
                    .canRequestAds() && AdsConfig.is_load_native_language_setting
            ) {
                binding.frAds.visibility = View.VISIBLE
                if (AdsConfig.nativeAll != null) {
                    AdsConfig.nativeAll?.let {
                        val adView = AdsConfig.viewAdsMediaSmall(this@LanguageActivity)
                        binding.frAds.removeAllViews()
                        binding.frAds.addView(adView)

                        Admob.getInstance().pushAdsToViewCustom(it, adView)
                        AdsConfig.postEventFalse()
                    }

                } else {
                    Admob.getInstance().loadNativeAdFromConfig(
                        this,
                        "native_all",
                        object : NativeCallback() {
                            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                                val adView = AdsConfig.viewAdsMediaSmall(this@LanguageActivity)
                                binding.frAds.removeAllViews()
                                binding.frAds.addView(adView)

                                Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)

                            }

                            override fun onAdFailedToLoad() {
                                binding.frAds.removeAllViews()
                            }

                        }
                    )
                }
            } else {
                binding.frAds.removeAllViews()
            }
        } catch (e: Exception) {
            binding.frAds.removeAllViews()
        }
    }

    private fun loadAdsNativeLanguageSelect() {
        if (hasNetworkAvailable(this@LanguageActivity) && AdsConfig.is_load_native_language_select
            && ConsentHelper.getInstance(this).canRequestAds()
        ) {
            binding.frAds.visibility = View.VISIBLE
            Admob.getInstance().loadNativeAdFromConfig(
                this,
                "native_language_select",
                object : NativeCallback() {
                    override fun onNativeAdLoaded(nativeAd: NativeAd) {
                        nativeAdLanguageSelected = nativeAd
                        val adView = AdsConfig.viewAdsFull(this@LanguageActivity)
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
            binding.frAds.visibility = View.GONE
        }
    }

    companion object {
        const val FROM_SPLASH = "from_splash"
        fun newIntent(context: Context, fromSplash: Boolean = false): Intent {
            val intent = Intent(context, LanguageActivity::class.java)
            intent.putExtra(FROM_SPLASH, fromSplash)
            if (fromSplash) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            return intent
        }
    }
}