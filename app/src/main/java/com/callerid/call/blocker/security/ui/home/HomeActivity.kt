package com.callerid.call.blocker.security.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityHomeBinding
import com.callerid.call.blocker.security.databinding.DialogExitBinding
import com.callerid.call.blocker.security.dialog.DialogRatting
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.models.GetRecentCallEvent
import com.callerid.call.blocker.security.ui.home.block.BlockSpamFragment
import com.callerid.call.blocker.security.ui.home.call.CallFragment
import com.callerid.call.blocker.security.ui.home.call.CallViewModel
import com.callerid.call.blocker.security.ui.home.message.MessageFragment
import com.callerid.call.blocker.security.ui.home.setings.SettingFragment
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.Utils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.visible
import com.callerid.call.blocker.security.workers.SearchNumberNotificationWorker
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.play.core.review.ReviewManagerFactory
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.SMT_PRIVATE
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.getValue
import kotlin.system.exitProcess

@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    private lateinit var navController: NavController


    @Inject
    lateinit var preferenceHelper: PreferenceHelper
    val dialogStateViewModel: DialogStateViewModel by viewModels()
    val callViewModel: CallViewModel by viewModels()

    private val callLogObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {

        override fun onChange(selfChange: Boolean) {
            super.onChange(selfChange)
            callViewModel.refreshRecent.postValue(true)
        }
    }
    private var isCallLogObserverRegistered = false
    private var allContacts = ArrayList<Contact>()

    private var lastSearchedText = ""

    private val REQUIRED_PERMISSIONS: Array<String> = arrayOf(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.CALL_PHONE
    )
    private val PERMISSIONS_REQUEST_CODE: Int = 4556

    private var rateReceiver = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            val count = Utils.countBackDetail
            if (!preferenceHelper.isRate() && count % 2 != 0) {
                showDialogRate(false)
            }
            Log.d("dncRate", "onResumeHome: countBack $count")
        }
    }

    override fun onStart() {
        super.onStart()
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(rateReceiver, IntentFilter(ACTION_SHOW_RATE))
    }

    override fun onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(rateReceiver)
        try {
            contentResolver.unregisterContentObserver(callLogObserver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        isCallLogObserverRegistered = false
        super.onDestroy()
    }


    override fun setBinding(layoutInflater: LayoutInflater): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }

    override fun initView() {
        registerCallLogObserverIfAllowed()
        binding.bottomNav.itemIconTintList = null
        initViewPager()
        val consentHelper = ConsentHelper.getInstance(this)
        if (!consentHelper.canLoadAndShowAds()) {
            consentHelper.reset()
        }
        consentHelper.obtainConsentAndShow(this) {

            lifecycleScope.launch {
                val loadNativeAll =
                    async { AdsConfig.loadNativeAll(this@HomeActivity, false, null) }
                awaitAll(loadNativeAll)
            }
        }
        getContact({})
        scheduleSearchNumberNotification(this, System.currentTimeMillis() + 2 * 60 * 1000)

        if (preferenceHelper.isFirstPermis) {
            preferenceHelper.isFirstPermis = false
        } else {
            if (!areAllPermissionsGranted()) {
                ActivityCompat.requestPermissions(
                    this, REQUIRED_PERMISSIONS, PERMISSIONS_REQUEST_CODE
                )
            } else {
                checkOverlayPermission()
            }
        }

        if (config.enableLoadData == false) {
            binding.loading.visible()
            DialogUtils.showPermissionDialog(
                supportFragmentManager,
                done = {
                    binding.loading.gone()
                    config.enableLoadData = true
                    config.isLoadDataSecondTime = true
                    AdsConfig.postLoadDataTrue()

                    val fragment = supportFragmentManager.findFragmentByTag("f0")
                    if (fragment is CallFragment) {
                        fragment.forceCurrentTabRefresh()
                    }
                },
                cancel = {
                    binding.loading.gone()
                }
            )


        }
    }

    private fun registerCallLogObserverIfAllowed() {
        if (isCallLogObserverRegistered) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
            == PackageManager.PERMISSION_GRANTED) {
            try {
                contentResolver.registerContentObserver(
                    CallLog.Calls.CONTENT_URI, true, callLogObserver
                )
                isCallLogObserverRegistered = true
            } catch (_: SecurityException) { /* OEM vẫn có thể chặn */ }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            registerCallLogObserverIfAllowed()
            if (!areAllPermissionsGranted()) {
                Toast.makeText(
                    this,
                    getString(R.string.permissions_not_granted),
                    Toast.LENGTH_SHORT
                )
                    .show()
                ActivityCompat.requestPermissions(
                    this, REQUIRED_PERMISSIONS, PERMISSIONS_REQUEST_CODE
                )
            } else {
                checkOverlayPermission()
            }
        }
    }

    private fun checkOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            showDialogOverlay()
        }
    }

    private val requestOverlayLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        }

    private fun showDialogOverlay() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.overlay_permission_title))
            .setPositiveButton(getString(R.string.txt_continue)) { dialog, _ ->
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                requestOverlayLauncher.launch(intent)
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun initViewPager() {
        binding.mainViewPager.adapter = HomeViewPager(this)
        binding.mainViewPager.isUserInputEnabled = false
        binding.mainViewPager.offscreenPageLimit = 1
        binding.bottomNav.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.callFragment -> {
                    loadAdsInterTab(0)
//                    val fragment = supportFragmentManager.findFragmentByTag("f0")
//                    if (fragment is CallFragment) {
//                        fragment.forceCurrentTabRefresh()
//                    }
//                    true
                }

                R.id.messageFragment -> {
                    loadAdsInterTab(1)
//                    val fragment = supportFragmentManager.findFragmentByTag("f1")
//                    if (fragment is BlockSpamFragment) {
//                        fragment.forceCurrentTabRefresh()
//                    }
//                    true
                }

                R.id.blockFragment -> {
                    loadAdsInterTab(2)
//                    val fragment = supportFragmentManager.findFragmentByTag("f2")
//                    if (fragment is BlockSpamFragment) {
//                        fragment.forceCurrentTabRefresh()
//                    }
//                    true
                }

                R.id.settingFragment -> loadAdsInterTab(3)
                else -> loadAdsInterTab(0)
            }
            true
        }
    }

    override fun onResume() {
        super.onResume()
        if (checkLoadNative) {
            checkLoadNative = false
            if (AdsConfig.nativeAll == null) {
                Log.d("vtn", "onResume: loadnative all null")
                lifecycleScope.launch {
                    AdsConfig.loadNativeAll(this@HomeActivity, false, null)
                }
            }
        }

//        val count = preferenceHelper.countBackDetailTime
    }

    private fun loadAdsInterTab(numberTab: Int) {
        Log.d(
            "vtn", "loadAdsInterTab: isPremium: ${
                AppBillingHelper.isPremium(
                    this
                )
            }"
        )
        val refreshTab = {
            binding.mainViewPager.currentItem = numberTab

            val fragment = supportFragmentManager.findFragmentByTag("f$numberTab")
            when (fragment) {
                is CallFragment -> fragment.forceCurrentTabRefresh()
                is MessageFragment -> fragment.forceCurrentTabRefresh()
                is BlockSpamFragment -> fragment.forceCurrentTabRefresh()
            }
        }

        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this).canRequestAds()
            && Admob.getInstance().isLoadFullAds && AdsConfig.is_load_inter_tab && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(
                this
            )
        ) {
            val idInterTab = Admob.getInstance().getAdItem("inter_tab").ids
            val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
            if (AdsConfig.is_load_native_full_all) {
                Admob.getInstance()
                    .loadAndShowInterWithNativeFullScreenFromConfig(
                        this, "inter_tab", "native_full_all", true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                refreshTab()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                refreshTab()

                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
            } else {
                Admob.getInstance()
                    .loadAndShowInterFromConfig(
                        this, "inter_tab", true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                refreshTab()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                refreshTab()

                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
            }

        } else {
            refreshTab()
        }
    }

    private fun cacheContacts(contacts: List<Contact>) {
        try {
            cachedContacts.clear()
            cachedContacts.addAll(contacts)
            setCacheContactData(contacts)

        } catch (e: Exception) {
        }
    }

    fun getContact1(isDone: () -> Unit) {
        binding.loading.visible()
        val privateCursor = getMyContactsCursor(false, true)
        ContactsHelper(this).getContacts(
            getAll = true,
            showOnlyContactsWithNumbers = true
        ) { contacts ->
            allContacts = contacts

            if (SMT_PRIVATE !in baseConfig.ignoredContactSources) {
                val privateContacts =
                    MyContactsContentProvider.getContacts(this@HomeActivity, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }
            cacheContacts(allContacts)
            EventBus.getDefault().post(GetRecentCallEvent())
            isDone.invoke()

        }
    }

    fun getContact(isDone: () -> Unit) {
        binding.loading.visible() // main thread

        ContactsHelper(this).getContacts(
            getAll = true,
            showOnlyContactsWithNumbers = true
        ) { contacts ->
            allContacts = contacts

            if (SMT_PRIVATE !in baseConfig.ignoredContactSources) {
                lifecycleScope.launch {
                    val privateCursor = withContext(Dispatchers.IO) {
                        getMyContactsCursor(false, true)
                    }

                    val privateContacts =
                        MyContactsContentProvider.getContacts(this@HomeActivity, privateCursor)
                    if (privateContacts.isNotEmpty()) {
                        allContacts.addAll(privateContacts)
                        allContacts.sort()
                    }

                    cacheContacts(allContacts)
//                    EventBus.getDefault().postSticky(GetRecentCallEvent())
                    callViewModel.refreshRecent.postValue(true)
                    isDone.invoke()
                }
            } else {
                cacheContacts(allContacts)
//                EventBus.getDefault().postSticky(GetRecentCallEvent())
                callViewModel.refreshRecent.postValue(true)
                isDone.invoke()
            }
        }
    }


    fun hideLoading() {
        binding.loading.gone()
    }

    private fun scheduleSearchNumberNotification(context: Context, triggerTimeInMillis: Long) {
        val currentTime = System.currentTimeMillis()
        val delay = triggerTimeInMillis - currentTime

        val workRequest = OneTimeWorkRequestBuilder<SearchNumberNotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }

    private fun showDialogExit() {
        val dialog = Dialog(this@HomeActivity)
        val bindingMenu = DialogExitBinding.inflate(LayoutInflater.from(this@HomeActivity))
        dialog.setContentView(bindingMenu.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            RelativeLayout.LayoutParams.MATCH_PARENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT
        )
        dialog.setCancelable(false)
        bindingMenu.linExit.setOnClickListener {
            preferenceHelper.countExitTime += 1
            dialog.dismiss()
            finishAffinity()
        }
        bindingMenu.linCancel.setOnClickListener {
            dialog.dismiss()
        }
        pushAdsToViewNativeExit(this@HomeActivity, bindingMenu.frAds)

        dialog.setOnDismissListener {
            dialogStateViewModel.isShowingDialog.value = false

        }
        dialogStateViewModel.isShowingDialog.value = true
        dialog.show()
    }

    override fun onBackPressed() {
        val countOpenApp = preferenceHelper.countExitTime
        if (!preferenceHelper.isRate() && countOpenApp % 2 == 0) {
            showDialogRate(true)
        } else {
            showDialogExit()
        }
    }

    private fun pushAdsToViewNativeExit(context: Context, viewGroup: ViewGroup) {
        if (hasNetworkAvailable(this@HomeActivity) && ConsentHelper.getInstance(context)
                .canRequestAds() && AdsConfig.is_load_native_exit && Admob.getInstance().isLoadFullAds
        ) {

            Admob.getInstance().loadNativeAdFromConfig(
                context,
                "native_exit",
                object : NativeCallback() {
                    @SuppressLint("InflateParams")
                    override fun onNativeAdLoaded(nativeAd: NativeAd) {
                        val adView = if (Admob.getInstance().isLoadFullAds) {
                            LayoutInflater.from(context)
                                .inflate(
                                    R.layout.native_home_full_ads,
                                    null
                                ) as NativeAdView
                        } else {
                            LayoutInflater.from(context)
                                .inflate(R.layout.layout_native_small_media, null) as NativeAdView
                        }
                        viewGroup.removeAllViews()
                        viewGroup.addView(adView)
                        Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)

                    }

                    override fun onAdFailedToLoad() {
                        viewGroup.removeAllViews()

                    }
                })
        } else {
            viewGroup.removeAllViews()
        }

    }

    private fun showDialogRate(isFinish: Boolean) {
        val ratingDialog = DialogRatting(this@HomeActivity)
        ratingDialog.init(this@HomeActivity, object : DialogRatting.OnPress {
            override fun sendThank() {
                preferenceHelper.forceRated()
                preferenceHelper.countExitTime += 1
                ratingDialog.dismiss()
                dialogStateViewModel.isShowingDialog.value = false
                Toast.makeText(
                    this@HomeActivity,
                    getString(R.string.string_thanks_for_your_feedback),
                    Toast.LENGTH_SHORT
                ).show()
                if (isFinish) {
                    exitApp()
                }
            }

            override fun rating() {
                val manager = ReviewManagerFactory.create(this@HomeActivity)
                val request = manager.requestReviewFlow()
                request.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val reviewInfo = task.result
                        val flow = manager.launchReviewFlow(this@HomeActivity, reviewInfo)
                        flow.addOnSuccessListener {
                            preferenceHelper.forceRated()
                            preferenceHelper.countExitTime += 1
                            ratingDialog.dismiss()
                            dialogStateViewModel.isShowingDialog.value = false
                            if (isFinish) exitApp()
                        }
                    } else {
                        preferenceHelper.forceRated()
                        preferenceHelper.countExitTime += 1
                        ratingDialog.dismiss()
                        dialogStateViewModel.isShowingDialog.value = false
                        if (isFinish) exitApp()
                    }
                }

            }

            override fun later() {
                ratingDialog.dismiss()
                dialogStateViewModel.isShowingDialog.value = false
                if (isFinish) {
                    preferenceHelper.countExitTime += 1
                    exitApp()
                }

            }
        })

        try {
            dialogStateViewModel.isShowingDialog.value = true
            ratingDialog.show()
        } catch (e: WindowManager.BadTokenException) {
            e.printStackTrace()
        }

    }

    private fun exitApp() {
        finishAffinity()
        Handler(Looper.getMainLooper()).postDelayed({
            exitProcess(0)
        }, 200)
    }

    private fun areAllPermissionsGranted(): Boolean {
        for (permission in REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
        }
        return true
    }

    companion object {
        var isShowingDialog: (Boolean) -> Unit = {}

        val ACTION_SHOW_RATE = "ACTION_SHOW_RATE"
    }


    class HomeViewPager(fragment: FragmentActivity) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int {
            return 4
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> CallFragment()
                1 -> MessageFragment()
                2 -> BlockSpamFragment()
                else -> SettingFragment()
            }
        }
    }

}