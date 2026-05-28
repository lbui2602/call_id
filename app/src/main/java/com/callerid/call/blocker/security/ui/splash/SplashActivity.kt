package com.callerid.call.blocker.security.ui.splash

import android.content.Intent
import android.content.res.Resources
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.os.bundleOf
import com.callerid.call.blocker.security.BuildConfig
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivitySplashBinding
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.helpers.INTENT_FROM
import com.callerid.call.blocker.security.helpers.NOTIFICATION_SEARCH_ACTION
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager
import com.callerid.call.blocker.security.network.TokenManager
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.home.message.ThreadActivity
import com.callerid.call.blocker.security.ui.home.search.SearchNumberActivity
import com.callerid.call.blocker.security.ui.intro.IntroRandomActivity
import com.callerid.call.blocker.security.ui.language.LanguageActivity
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.callerid.call.blocker.security.ui.profile.detailpopup.DetailProfileActivity
import com.callerid.call.blocker.security.ui.profile.edit.EditProfileCallActivity
import com.callerid.call.blocker.security.ui.uninstall.UninstallActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.ads.InAppUpdate
import com.callerid.call.blocker.security.ultil.ads.InstallUpdatedListener
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.notification.NotificationPermissionHelper
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.helpers.SystemUtilCommon
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : BaseActivity<ActivitySplashBinding>() {
    private var interCallback: AdCallback? = null
    private lateinit var inAppUpdate: InAppUpdate
    private var interShortcutCallback: AdCallback? = null

    private lateinit var notificationPermissionLauncher: ActivityResultLauncher<String>
    private var isLauncherReady = false
    private var pendingNotificationRequest = false
    private var notificationPermissionHelper: NotificationPermissionHelper? = null

    private var isSubPreSuccess = false

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        Admob.getInstance().billingHelper.checkPremiumAccount() { isSub ->
//
//            isSubPreSuccess = isSub

        initRemoteConfig()

//        }


        if (config.enableLoadData) {
            config.isLoadDataSecondTime = false
        }
        AdsConfig.isLoadDataLive.postValue(config.enableLoadData)

        notificationPermissionHelper =
            NotificationPermissionHelper(
                this,
                false,
                object : NotificationPermissionHelper.GrantedCallback {
                    override fun onGranted() {
                        checkAndLoadInterSplash()
                    }

                },
                object : NotificationPermissionHelper.DeniedCallback {
                    override fun onDenied() {
                        checkAndLoadInterSplash()
                    }

                })
        notificationPermissionHelper?.register(this@SplashActivity)


        Handler(Looper.getMainLooper()).postDelayed({
            if (Admob.getInstance().isLoadFullAds) {
                val shortcut = ShortcutInfoCompat.Builder(this, "shortcut_uninstall")
                    .setShortLabel(getString(R.string.uninstall))
                    .setLongLabel(getString(R.string.uninstall))
                    .setIcon(
                        IconCompat.createWithResource(
                            this@SplashActivity,
                            R.drawable.ic_uninstall
                        )
                    )
                    .setIntent(
                        Intent(
                            Intent.ACTION_VIEW,
                            null, this@SplashActivity, SplashActivity::class.java
                        ).putExtras(bundleOf("shortcut_value" to "uninstall"))
                    )
                    .build()

                ShortcutManagerCompat.pushDynamicShortcut(this, shortcut)
            }

        }, 3000)
        if (preferenceHelper.isFirstTimeInApp) {
            val langCode =
                if (preferenceHelper.getString(PreferenceHelper.PREF_CURRENT_LANGUAGE) == null) {
                    Resources.getSystem().configuration.locales.get(0).language
                } else {
                    preferenceHelper.getString(PreferenceHelper.PREF_CURRENT_LANGUAGE)
                }
            Log.d(
                "dncSplash",
                "onCreate: langApp: ${SystemUtilCommon.getPreLanguage(this@SplashActivity)}, langSystem: ${
                    Resources.getSystem().configuration.locales.get(0).language
                }, ::${preferenceHelper.getString(PreferenceHelper.PREF_CURRENT_LANGUAGE)}"
            )
            SystemUtilCommon.changeLang(langCode, this@SplashActivity)
            binding.tvSp.text = getString(R.string.this_action_can_contain_ads)
        }


        binding.loadFile.onProgress = object : ICallBackProgress {
            override fun onProgress(progress: Int) {
                val localeContext = SystemUtilCommon.getLocalContext(this@SplashActivity)
                binding.tvLoading.text =
                    localeContext.getString(R.string.txt_loading_value, progress)
            }
        }

        notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

        }


    }


    private fun loadInterAdsSplashFromShortCut() {
        interShortcutCallback = object :
            AdCallback() {
            override fun onNextAction() {
                super.onNextAction()
                startActivity(Intent(this@SplashActivity, UninstallActivity::class.java))
                finishAffinity()
            }
        }
        val interSplashUninstall =
            AdsConfig.getIdAdsFromConfig("inter_splash_from_uninstall") { getString(R.string.inter_splash_from_uninstall) }
        val nativeFullSplash =
            AdsConfig.getIdAdsFromConfig("native_full_splash") { getString(R.string.native_full_splash) }
        Admob.getInstance()
            .loadInterSplashWithNativeFullScreen(
                this,
                interSplashUninstall,
                nativeFullSplash,
                interShortcutCallback
            )

    }

    fun startNextAct() {
        binding.loadFile.startProgress()

        val isClear = AdsConfig.isAppDataClearedOrFirstRun(this)

        if (isSubPreSuccess) {
            if (!isClear) {
                val dataFrom = intent.extras?.getString(INTENT_FROM)

                if (intent.getBooleanExtra(
                        VerifiedCallViewManager.FROM_VERIFIED_POPUP_ADD,
                        false
                    )
                ) {
                    val userJson = intent.getStringExtra(VerifiedCallViewManager.USER_DATA_JSON)
                    val number = intent.getStringExtra(VerifiedCallViewManager.USER_NUMBER)
                    val userData = Gson().fromJson(userJson, Contact::class.java)

                    if (userData != null) {
                        startActivity(
                            EditProfileCallActivity.newIntent(
                                this@SplashActivity, userJson,
                                true
                            )
                        )
                    }
                    finish()
                    return
                }

                if (intent.getBooleanExtra(VerifiedCallViewManager.FROM_VERIFIED_POPUP, false)) {
                    val userJson = intent.getStringExtra(VerifiedCallViewManager.USER_DATA_JSON)
                    val number = intent.getStringExtra(VerifiedCallViewManager.USER_NUMBER)
                    val isSpam = intent.getBooleanExtra(VerifiedCallViewManager.IS_SPAM, false)
                    val userData = Gson().fromJson(userJson, Contact::class.java)

                    // Sau đó điều hướng sang DetailActivity

                    if (userData != null) {
                        startActivity(
                            DetailProfileActivity.newIntent(
                                this@SplashActivity, userJson,
                                number.toString(), isSpam, true
                            )
                        )
                    }
                    finish()
                    return
                }

                if (preferenceHelper.isFirstTimeInApp) {
                    startActivity(LanguageActivity.newIntent(this@SplashActivity, true))
                    finish()
                } else {
                    if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
                        startActivity(
                            DefaultAppPermissionActivity.newIntent(
                                this@SplashActivity,
                                true
                            )
                        )
                        finish()
                    } else {
                        if (dataFrom == NOTIFICATION_SEARCH_ACTION) {
                            startActivity(SearchNumberActivity.getStartIntent(this))
                        } else {
                            if (checkRoleDialer() && checkDefaultCallerIdApp()) {
                                val intent = Intent(this@SplashActivity, HomeActivity::class.java)
                                startActivity(
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                )
                            } else {
                                startActivity(
                                    DefaultAppPermissionActivity.newIntent(
                                        this@SplashActivity,
                                        true
                                    )
                                )
                                finish()
                            }
                        }
                    }
                }

//                if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
//                    startActivity(DefaultAppPermissionActivity.newIntent(this@SplashActivity, true))
//                    finish()
//                } else {
//                    if (dataFrom == NOTIFICATION_SEARCH_ACTION) {
//                        startActivity(SearchNumberActivity.getStartIntent(this))
//                    } else {
//                        if (checkRoleDialer() && checkDefaultCallerIdApp()) {
//
//                            val intent = Intent(this@SplashActivity, HomeActivity::class.java)
//                            startActivity(
//                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                            )
//
//                        } else {
//                            startActivity(
//                                DefaultAppPermissionActivity.newIntent(
//                                    this@SplashActivity,
//                                    true
//                                )
//                            )
//                            finish()
//                        }
//                    }
//                }

            } else {
                nextAct()
            }
        } else {
            nextAct()
        }

    }

    private fun nextAct() {
        val dataFrom = intent.extras?.getString(INTENT_FROM)

        if (intent.getBooleanExtra(VerifiedCallViewManager.FROM_VERIFIED_POPUP_ADD, false)) {
            val userJson = intent.getStringExtra(VerifiedCallViewManager.USER_DATA_JSON)
            val number = intent.getStringExtra(VerifiedCallViewManager.USER_NUMBER)
            val userData = Gson().fromJson(userJson, Contact::class.java)

            if (userData != null) {
                startActivity(
                    EditProfileCallActivity.newIntent(
                        this@SplashActivity, userJson,
                        true
                    )
                )
            }
            finish()
            return
        }

        if (intent.getBooleanExtra(VerifiedCallViewManager.FROM_VERIFIED_POPUP, false)) {
            val userJson = intent.getStringExtra(VerifiedCallViewManager.USER_DATA_JSON)
            val number = intent.getStringExtra(VerifiedCallViewManager.USER_NUMBER)
            val isSpam = intent.getBooleanExtra(VerifiedCallViewManager.IS_SPAM, false)
            val userData = Gson().fromJson(userJson, Contact::class.java)

            // Sau đó điều hướng sang DetailActivity

            if (userData != null) {
                startActivity(
                    DetailProfileActivity.newIntent(
                        this@SplashActivity, userJson,
                        number.toString(), isSpam, true
                    )
                )
            }
            finish()
            return
        }
        if (preferenceHelper.isFirstTimeInApp) {
            startActivity(LanguageActivity.newIntent(this@SplashActivity, true))
            finish()
        } else {
            if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
                startActivity(DefaultAppPermissionActivity.newIntent(this@SplashActivity, true))
                finish()
            } else {
                if (dataFrom == NOTIFICATION_SEARCH_ACTION) {
                    startActivity(SearchNumberActivity.getStartIntent(this))
                } else {
                    if (checkRoleDialer() && checkDefaultCallerIdApp()) {
                        startActivity(IntroRandomActivity.newIntent(this@SplashActivity))
                    } else {
                        startActivity(
                            DefaultAppPermissionActivity.newIntent(
                                this@SplashActivity,
                                true
                            )
                        )
                        finish()
                    }
                }
            }
        }

//        startActivity(LanguageActivity.newIntent(this@SplashActivity, true))
//        startActivity(Intent(this@SplashActivity, HomeActivity::class.java))
    }

    override fun setBinding(layoutInflater: LayoutInflater): ActivitySplashBinding {
        return ActivitySplashBinding.inflate(layoutInflater)
    }

    override fun initView() {

    }

    private fun initRemoteConfig(safeAction: () -> Unit = {}) {
        val index = BuildConfig.MINIMUM_FETCH
        Log.e("TAG", "initRemoteConfig: " + index)
        val mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(index)
            .build()
        mFirebaseRemoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
        mFirebaseRemoteConfig.setConfigSettingsAsync(configSettings)
        mFirebaseRemoteConfig.fetchAndActivate()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {

                    Admob.getInstance()
                        .fetchAdUnits(mFirebaseRemoteConfig.getString("ads_unit_id_app446y"))

                    Log.d(
                        "vtn",
                        "is_load_inter_splash :isSuccessful  ${mFirebaseRemoteConfig.getBoolean("is_load_inter_splash")} "
                    )
                    tokenManager.token = mFirebaseRemoteConfig.getString("token_app446y")
                    Log.d(
                        "vtn",
                        "initRemoteConfig: token: ${mFirebaseRemoteConfig.getString("token_app446y")}"
                    )

                    Admob.getInstance().setIntervalShowInterstitial(
                        mFirebaseRemoteConfig.getLong("interval_show_inter")
                            .toInt()
                    )

                    AdsConfig.is_load_inter_splash =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_splash")
                    AdsConfig.is_load_inter_splash_from_uninstall =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_splash_from_uninstall")
                    AdsConfig.isShowIap =
                        mFirebaseRemoteConfig.getBoolean("config_iap_446y")
                    AdsConfig.interval_show_inter =
                        mFirebaseRemoteConfig.getLong("interval_show_inter")
                    AdsConfig.is_load_native_language =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_language")
                    AdsConfig.is_load_native_full_splash =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_full_splash")

                    AdsConfig.is_load_native_language_select =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_language_select")
                    AdsConfig.is_load_native_language_setting =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_language_setting")
                    AdsConfig.is_load_native_intro1 =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_intro1")
                    AdsConfig.is_load_native_full_intro2 =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_full_intro2")
                    AdsConfig.is_load_native_intro3 =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_intro3")
                    AdsConfig.is_load_native_full_intro3 =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_full_intro3")
                    AdsConfig.is_load_native_intro4 =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_intro4")
                    AdsConfig.is_load_inter_intro =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_intro")

                    AdsConfig.is_load_native_full_all =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_full_all")

                    AdsConfig.is_load_native_uninstall =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_uninstall")
                    AdsConfig.is_load_inter_uninstall =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_uninstall")

                    AdsConfig.is_load_native_permission =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_permission")
                    AdsConfig.is_load_native_permission_notification =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_permission_notification")
                    AdsConfig.is_load_native_permission_dialer =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_permission_dialer")
                    AdsConfig.is_load_native_permission_caller_id =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_permission_caller_id")
                    AdsConfig.is_load_native_popup_permission =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_popup_permission")
                    AdsConfig.is_load_banner_all =
                        mFirebaseRemoteConfig.getBoolean("is_load_banner_all")
                    AdsConfig.is_load_native_exit =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_exit")
                    AdsConfig.is_load_native_home =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_home")
                    AdsConfig.is_load_inter_home =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_home")

                    AdsConfig.is_load_inter_tab =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_tab")
                    AdsConfig.is_load_inter_back =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_back")
                    AdsConfig.is_load_inter_search =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_search")
                    AdsConfig.is_load_inter_conversation =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_conversation")
                    AdsConfig.is_load_native_detail =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_detail")
                    AdsConfig.is_load_native_messag_block =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_messag_block")
                    AdsConfig.is_load_native_call =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_call")
                    AdsConfig.is_load_native_endcall =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_endcall")
                    AdsConfig.is_load_native_setting =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_setting")
                    AdsConfig.is_load_native_history =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_history")
                    AdsConfig.is_load_native_random_intro =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_random_intro")

                    AdsConfig.is_load_inter_apply_language =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_apply_language")
                    AdsConfig.is_load_native_full_apply_language =
                        mFirebaseRemoteConfig.getBoolean("is_load_native_full_apply_language")

                    isLauncherReady = true
                    AdsConfig.is_load_inter_splash =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_splash")

                    AdsConfig.is_load_inter_splash_from_uninstall =
                        mFirebaseRemoteConfig.getBoolean("is_load_inter_splash_from_uninstall")
                    AdsConfig.link_policy = mFirebaseRemoteConfig.getString("link_policy")

//                    AdsConfig.noAds()

                    try {
                        notificationPermissionHelper?.checkAndRequest()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                } else {
                    Log.d(
                        "vtn",
                        "is_load_inter_splash :isSuccessfulfalse  ${AdsConfig.is_load_inter_splash} "
                    )
                    Handler(Looper.getMainLooper()).postDelayed({
                        startNextAct()
                    }, 3000)
                }
            }

    }

    private fun checkAndLoadInterSplash() {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        val consentHelper = ConsentHelper.getInstance(this@SplashActivity)
        if (!consentHelper.canLoadAndShowAds()) {
            consentHelper.reset()
        }
        inAppUpdate = InAppUpdate(this, remoteConfig.getBoolean("force_update"), object :
            InstallUpdatedListener {
            override fun onUpdateNextAction() {
                if (hasNetworkAvailable(this@SplashActivity)) {
                    consentHelper.obtainConsentAndShow(this@SplashActivity) {
                        val shortcutValue = if (intent.hasExtra("shortcut_value")) {
                            intent.getStringExtra("shortcut_value")
                        } else {
                            null
                        }
                        if (shortcutValue != null) {
                            if (Admob.getInstance().isLoadFullAds && AdsConfig.is_load_inter_splash_from_uninstall) {
                                loadInterAdsSplashFromShortCut()
                            } else {
                                Handler(Looper.getMainLooper()).postDelayed({
                                    startActivity(
                                        Intent(
                                            this@SplashActivity,
                                            UninstallActivity::class.java
                                        )
                                    )
                                    finishAffinity()
                                }, 3000)
                            }
                        } else {
                            if (hasNetworkAvailable(this@SplashActivity) && AdsConfig.is_load_inter_splash) {
                                loadInterAdsSplash1()
                            } else {
                                Handler(Looper.getMainLooper()).postDelayed({
                                    startNextAct()
                                }, 3000)
                            }
                        }
                    }
                } else {
                    Handler(Looper.getMainLooper()).postDelayed({
                        startNextAct()
                    }, 3000)
                }
            }

            override fun onUpdateCancel() {
                finish()
            }
        })
    }

    private fun loadInterAdsSplash1() {
        if (hasNetworkAvailable(this) && AdsConfig.is_load_inter_splash) {
            interCallback = object : AdCallback() {
                override fun onNextAction() {
                    super.onNextAction()
                    startNextAct()
                }
            }

            Admob.getInstance().loadInterSplashFromConfig(
                this,
                "inter_splash",
                interCallback
            )
        } else {
            Handler(Looper.getMainLooper()).postDelayed({
                startNextAct()
            }, 3000)
        }
    }

    override fun onStop() {
        super.onStop()
        Admob.getInstance().dismissLoadingDialog()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::inAppUpdate.isInitialized)
            inAppUpdate.onDestroy()
        Admob.getInstance().dismissLoadingDialog()
    }

    override fun onResume() {
        super.onResume()
        if (::inAppUpdate.isInitialized)
            inAppUpdate.onResume()
        Admob.getInstance().onCheckShowSplashWhenFail(this, interCallback, 3000)
        if (interShortcutCallback != null) {
            Admob.getInstance().onCheckShowSplashWhenFail(this, interShortcutCallback, 3000)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (::inAppUpdate.isInitialized)
            inAppUpdate.onActivityResult(requestCode, resultCode, data)
    }
}