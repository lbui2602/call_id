package com.callerid.call.blocker.security.ui.permission

import android.Manifest
import android.annotation.SuppressLint
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.provider.Telephony
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityDefaultAppPermissionBinding
import com.callerid.call.blocker.security.dialog.DialogRequestDefaultDialer
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.language.LanguageActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.checkNotification
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.helpers.REQUEST_CODE_SET_DEFAULT_CALLER_ID
import com.simplemobiletools.commons.helpers.REQUEST_CODE_SET_DEFAULT_DIALER
import com.simplemobiletools.commons.helpers.isQPlus
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DefaultAppPermissionActivity : BaseActivity<ActivityDefaultAppPermissionBinding>() {

    private val viewModel: DefaultAppPermissionViewModel by viewModels()

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    private val REQUIRED_PERMISSIONS: Array<String> = arrayOf(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.CALL_PHONE
    )
    var count = 0
    var countCall = 0
    var isSetDefaultCall = false
    var isSetDefaultSMS = false
    var isSetDefaultDialer = false
    var fromSplash = false

    private val PERMISSIONS_REQUEST_CODE: Int = 4556

    var countShowDialogDialer = false
    var countShowDialogCaller = false


    private val requestRoleSMSLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            updateView()
        }

    private val requestOverlayLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            requestBatteryOptimization()
        }


    override fun setBinding(layoutInflater: LayoutInflater): ActivityDefaultAppPermissionBinding {
        return ActivityDefaultAppPermissionBinding.inflate(layoutInflater)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun initView() {
        fromSplash = intent.getBooleanExtra(LanguageActivity.FROM_SPLASH, false)
//        loadNativePermission()

        Log.d("vtn", "initView Permission : isNoti: ${checkNotification()} ")
        updateView()
        binding.btnHowToGrant.paintFlags =
            binding.btnHowToGrant.paintFlags or android.graphics.Paint.UNDERLINE_TEXT_FLAG
        binding.btnHowToGrant.setOnSafeClick {
            val dialogRequestDefaultDialer =
                DialogRequestDefaultDialer(this@DefaultAppPermissionActivity) {
                }
            dialogRequestDefaultDialer.show()
        }
        binding.btnDone.setOnSafeClick {
            preferenceHelper.isFirstTimeInApp = false
            val intent = Intent(this@DefaultAppPermissionActivity, HomeActivity::class.java)
            startActivity(
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }


        binding.switchDefaultDialer.setOnSafeClick {
            launchSetDefaultDialerIntent()
        }

        binding.switchDefaultCallerId.setOnSafeClick {
            if (isQPlus()) {
                setDefaultCallerIdApp()
            } else {
//                toast(R.string.not_supported_below_android_10)
                isSetDefaultCall = true
                binding.switchDefaultCallerId.setBackgroundResource(R.drawable.ic_switch_on)
                updateView()
            }
        }
        binding.switchDefaultSms.setOnClickListener {
            if (isQPlus()) {
                val roleManager = getSystemService(ROLE_SERVICE) as? RoleManager
                if (roleManager?.isRoleAvailable(RoleManager.ROLE_SMS) == true &&
                    !roleManager.isRoleHeld(RoleManager.ROLE_SMS)
                ) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
                    requestRoleSMSLauncher.launch(intent)
                } else {
                    isSetDefaultSMS = true
                    binding.switchDefaultSms.setBackgroundResource(R.drawable.ic_switch_on)
                    updateView()
                }
            } else {
                // Android < 29
                if (Telephony.Sms.getDefaultSmsPackage(this) != packageName) {
                    val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
                    intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
                    try {
                        startActivity(intent)
                    } catch (e: Exception) {
                        toast(getString(R.string.failed))
                    }
                } else {
                    // Đã là SMS mặc định rồi
                    isSetDefaultSMS = true
                    binding.switchDefaultSms.setBackgroundResource(R.drawable.ic_switch_on)
                    updateView()
                }
            }
        }


    }

    //    fun checkDefaultDone() {
//        if (checkRoleDialer() && checkDefaultCallerIdApp()) {
//            val intent = Intent(this@DefaultAppPermissionActivity, HomeActivity::class.java)
//            startActivity(
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//            )
//            finish()
//            return
//        }
//    }
    override fun onResume() {
        super.onResume()
        if (isQPlus().not()) {
            isSetDefaultSMS = checkRoleSMS(this)
            binding.switchDefaultSms.setBackgroundResource(
                if (isSetDefaultSMS) R.drawable.ic_switch_on else R.drawable.ic_switch_off
            )
            updateView()
        }
    }

    private fun updateView() {
//        checkDefaultDone()
        isSetDefaultDialer = checkRoleDialer()
        isSetDefaultCall = checkDefaultCallerIdApp()
        isSetDefaultSMS = checkRoleSMS(this)
        binding.switchDefaultDialer.setBackgroundResource(if (isSetDefaultDialer) R.drawable.ic_switch_on else R.drawable.ic_switch_off)
        binding.switchDefaultCallerId.setBackgroundResource(if (isSetDefaultCall) R.drawable.ic_switch_on else R.drawable.ic_switch_off)
        binding.switchDefaultSms.setBackgroundResource(if (isSetDefaultSMS) R.drawable.ic_switch_on else R.drawable.ic_switch_off)
        binding.switchDefaultDialer.isEnabled = isSetDefaultDialer.not()
        binding.switchDefaultCallerId.isEnabled = isSetDefaultCall.not()

        if (count >= 2 && countCall >= 2) {
            binding.btnDone.visible()
            return
        }
        binding.btnDone.isVisible = isSetDefaultDialer && isSetDefaultCall
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            if (!areAllPermissionsGranted()) {
                Toast.makeText(this, "Permissions not granted!", Toast.LENGTH_SHORT).show()
            } else {
                checkOverlayPermission()
            }
        }

    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (requestCode == REQUEST_CODE_SET_DEFAULT_CALLER_ID) {
            if (checkDefaultCallerIdApp()) {
                isSetDefaultCall = true
                updateView()
            } else {
                countCall++
                if (countCall < 2) {
                    showDefaultCallerIdDialog(false)
                } else {
                    updateView()
                }
            }
        }

        if (requestCode == REQUEST_CODE_SET_DEFAULT_DIALER) {
            if (checkRoleDialer()) {
                isSetDefaultDialer = true
                updateView()
            } else {
                count++
                if (count < 2) {
                    showDefaultCallerIdDialog(true)
                } else {
                    updateView()
                }
            }
        }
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

    private fun checkOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            requestOverlayLauncher.launch(intent)
        } else {
            requestBatteryOptimization()
        }
    }


    @SuppressLint("BatteryLife")
    private fun requestBatteryOptimization() {
        val intent = Intent()
        val packageName = packageName
        val pm = getSystemService(POWER_SERVICE) as PowerManager

        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            intent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.setData(Uri.parse("package:$packageName"))
            startActivity(intent)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun showDefaultCallerIdDialog(isDialer: Boolean) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.set_default_caller_id_app))
            .setPositiveButton(getString(R.string.txt_continue)) { _, _ ->
                if (isDialer) {
//                    requestRole()
                    launchSetDefaultDialerIntent()
                } else {
                    if (isQPlus()) {
                        setDefaultCallerIdApp()
                    } else {
                        isSetDefaultCall = true
                        binding.switchDefaultSms.setBackgroundResource(R.drawable.ic_switch_on)
                    }
                }
            }
            .setNegativeButton(getString(com.simplemobiletools.commons.R.string.later)) { _, _ ->
//                binding.btnDone.alpha = 1F
//                binding.btnDone.isEnabled = true
                updateView()
            }
            .setCancelable(false)
            .show()
    }


//    private fun loadNativePermission() {
//        try {
//            if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this)
//                    .canRequestAds() && AdsConfig.is_load_native_permission && Admob.getInstance().isLoadFullAds
//            ) {
//
//                val idNativePermission = Admob.getInstance().getAdItem("native_permission")?.ids?.firstOrNull() ?: ""
//                Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
//                    this,
//                    idNativePermission,
//                    object : NativeCallback() {
//                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
//                            val adView = LayoutInflater.from(this@DefaultAppPermissionActivity)
//                                .inflate(R.layout.native_home_full_ads, null) as NativeAdView
//                            binding.frAds.removeAllViews()
//                            binding.frAds.addView(adView)
//
//                            Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
//
//                        }
//
//                        override fun onAdFailedToLoad() {
//                            binding.frAds.removeAllViews()
//                        }
//
//                    }
//                )
//            } else {
//                binding.frAds.removeAllViews()
//            }
//
//        } catch (e: Exception) {
//            binding.frAds.removeAllViews()
//        }
//
//    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("vtn", "onDestroy: isNoti ${checkNotification()}")
    }

    companion object {
        const val FROM_SPLASH = "from_splash"
        fun newIntent(context: Context, fromSplash: Boolean = false): Intent {
            val intent = Intent(context, DefaultAppPermissionActivity::class.java)
            intent.putExtra(FROM_SPLASH, fromSplash)
            if (fromSplash) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            return intent
        }
    }

}