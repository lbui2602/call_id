package com.callerid.call.blocker.security.ui.permission

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.Window
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityPermissionBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ultil.PermissionHelper
import com.callerid.call.blocker.security.ultil.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PermissionActivity : BaseActivity<ActivityPermissionBinding>() {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper


    private val REQUIRED_PERMISSIONS: Array<String> = arrayOf(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.CALL_PHONE
    )

    private val REQUEST_CODE_SYSTEM_ALERT_WINDOW = 1
    private val REQUEST_CODE_NOTIFICATION = 2

    private var isPermissionDrawOverLay = false
    private var isPermissionNotification = false

    private var checkOpen = false

    private var canLoadPermissionCamera = false
    private var canLoadPermissionContact = false
    private var canLoadPermissionStorage = false
    private var canLoadPermissionNotify = false

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding.btnPhoneState.setOnClickListener {
            if (PermissionHelper.hasReadPhoneStatePermission(this).not()) {
//                PermissionHelper.requestReadPhoneStatePermission(this, REQUEST_READ_PHONE_STATE)
                requestReadPhoneState()
            } else {
                setCheckReadPhoneState(PermissionHelper.hasReadPhoneStatePermission(this))
            }

            canLoadPermissionStorage = true
        }

        binding.btnReadCallLog.setOnClickListener {
            canLoadPermissionCamera = true
            if (PermissionHelper.hasReadCallLogPermission(this).not()) {
//                PermissionHelper.requestReadCallLogPermission(this, REQUEST_READ_CALL_LOG)
                requestReadCallLog()
            } else {
                setCheckReadCallLog(PermissionHelper.hasReadCallLogPermission(this))
            }
//            if (hasAllFilePermission() || hasCameraPermission() || hasPermissionsLocationAll(this) || hasContactPermission()) {
//                binding.btnContinue.text = resources.getString(R.string.string_continue)
//            }
        }

        binding.btnContact.setOnClickListener {
            canLoadPermissionContact = true
            if (PermissionHelper.hasContactsPermission(this).not()) {
//                PermissionHelper.requestContactsPermission(this, REQUEST_CONTACTS)
                requestContacts()
            } else {
                setCheckContact(PermissionHelper.hasContactsPermission(this))
            }

//            if (hasAllFilePermission() || hasCameraPermission() || hasPermissionsLocationAll(this) || hasContactPermission()) {
//                binding.btnContinue.text = resources.getString(R.string.string_continue)
//            }
        }


        binding.btnCallPhone.setOnClickListener {
            if (PermissionHelper.hasCallPhonePermission(this).not()) {
//                PermissionHelper.requestCallPhonePermission(this, REQUEST_CALL_PHONE)
                requestCallPhone()
            } else {
                setCheckCallPhone(PermissionHelper.hasCallPhonePermission(this))
            }

//            if (hasAllFilePermission() || hasCameraPermission() || hasPermissionsLocationAll(this) || hasContactPermission()) {
//                binding.btnContinue.text = resources.getString(R.string.string_continue)
//            }
        }

        binding.btnNotification.setOnClickListener {
            canLoadPermissionNotify = true
            requestPermissionNotification()
        }

        binding.btnContinue.setOnClickListener {

            preferenceHelper.hidePermission()

//            if (preferenceHelper.isFirstGuide) {
//                preferenceHelper.isFirstGuide = false
////                startActivity(GuideActivity.newIntent(this))
//            } else {
            val intent3 =
                Intent(this@PermissionActivity, HomeActivity::class.java)
            intent3.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent3)
//            }

            finish()

        }

//        loadNative(getString(R.string.native_permission), AdsCommon.is_load_native_permission)

    }

    private fun hasDrawOverlayPermission(): Boolean {
        return Settings.canDrawOverlays(this)
    }

    private fun requestAllFilePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:${packageName}")
            )
            storagePermissionResultLauncher.launch(intent)
        } else {
//            ActivityCompat.requestPermissions(
//                this,
//                arrayOf(
//                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                    Manifest.permission.READ_EXTERNAL_STORAGE
//                ),
//                ALL_FILE_PERMISSION_REQUEST_CODE
//            )
        }
    }

    private fun requestReadCallLog() {
        requestCallLogPermission.launch(Manifest.permission.READ_CALL_LOG)
    }

    private fun requestContacts() {
        requestContactsPermission.launch(
            arrayOf(
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.WRITE_CONTACTS
            )
        )
    }

    private fun requestReadPhoneState() {
        requestPhoneStatePermission.launch(Manifest.permission.READ_PHONE_STATE)
    }

    private fun requestCallPhone() {
        requestCallPhonePermission.launch(Manifest.permission.CALL_PHONE)
    }


    private val requestCallLogPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            setCheckReadCallLog(isGranted)
//        if (isGranted) {
//            toast("Quyền READ_CALL_LOG đã được cấp", Gravity.CENTER)
//        } else {
//            toast("Bạn cần cấp quyền READ_CALL_LOG để sử dụng tính năng này", Gravity.CENTER)
//        }
        }

    private val requestContactsPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val allGranted = permissions.all { it.value }
            setCheckContact(allGranted)
//        if (allGranted) {
//            toast("Quyền READ và WRITE CONTACTS đã được cấp", Gravity.CENTER)
//        } else {
//            toast("Bạn cần cấp quyền READ và WRITE CONTACTS để sử dụng tính năng này", Gravity.CENTER)
//        }
        }

    private val requestPhoneStatePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            setCheckReadPhoneState(isGranted)
//        if (isGranted) {
//            toast("Quyền READ_PHONE_STATE đã được cấp", Gravity.CENTER)
//        } else {
//            toast("Bạn cần cấp quyền READ_PHONE_STATE để sử dụng tính năng này", Gravity.CENTER)
//        }
        }

    private val requestCallPhonePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            setCheckCallPhone(isGranted)
//        if (isGranted) {
//            toast("Quyền CALL_PHONE đã được cấp", Gravity.CENTER)
//        } else {
//            toast("Bạn cần cấp quyền CALL_PHONE để sử dụng tính năng này", Gravity.CENTER)
//        }
        }


    private fun handlePermissionResult(isGranted: Boolean, permissionName: String) {
        if (isGranted) {
            toast("$permissionName granted")
        } else {
            toast("$permissionName denied")
        }
    }

    private val storagePermissionResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            setCheckStorage(hasAllFilePermission())
//            if (hasAllFilePermission() && Admob.getInstance().isLoadFullAds){
//                loadNativePermissionStorage()
//            }
        }
    }

    private fun requestPermissionNotification() {

        if (Build.VERSION.SDK_INT > 32) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_CODE_NOTIFICATION
            )
        }
    }

    fun setCheckReadCallLog(isGrated: Boolean) {
        if (isGrated) {
            binding.btnReadCallLog.isEnabled = false
            binding.btnReadCallLog.setBackgroundResource(R.drawable.ic_switch_on)
        } else {
            binding.btnReadCallLog.setBackgroundResource(R.drawable.ic_switch_off)
        }
    }

    fun setCheckReadPhoneState(isGrated: Boolean) {
        if (isGrated) {
            binding.btnPhoneState.isEnabled = false
            binding.btnPhoneState.setBackgroundResource(R.drawable.ic_switch_on)
        } else {
            binding.btnPhoneState.setBackgroundResource(R.drawable.ic_switch_off)
        }
    }

    fun setCheckContact(isGrated: Boolean) {
        if (isGrated) {
            binding.btnContact.isEnabled = false
            binding.btnContact.setBackgroundResource(R.drawable.ic_switch_on)
        } else {
            binding.btnContact.setBackgroundResource(R.drawable.ic_switch_off)
        }
    }

    fun setCheckCallPhone(isGrated: Boolean) {
        if (isGrated) {
            binding.btnCallPhone.isEnabled = false
            binding.btnCallPhone.setBackgroundResource(R.drawable.ic_switch_on)
        } else {
            binding.btnCallPhone.setBackgroundResource(R.drawable.ic_switch_off)
        }
    }

    override fun onResume() {
        super.onResume()

        if (checkOpen) {
            checkOpen = false
        }

//        if (hasCameraPermission()) {
//            binding.apply {
//                binding.btnCamera.isEnabled = false
//                binding.btnCamera.setBackgroundResource(R.drawable.ic_switch_on)
//            }
//        }
//
//        if (hasAllFilePermission()) {
//            binding.apply {
//                binding.btnStorage.isEnabled = false
//                binding.btnStorage.setBackgroundResource(R.drawable.ic_switch_on)
//            }
//        }

        if (isPermissionNotification()) {
            binding.apply {
                binding.btnNotification.isEnabled = false
                binding.btnNotification.setBackgroundResource(R.drawable.ic_switch_on)
            }
        }
//        if (hasContactPermission()) {
//            binding.apply {
//                binding.btnContact.isEnabled = false
//                binding.btnContact.setBackgroundResource(R.drawable.ic_switch_on)
//            }
//        }
//        if (hasPermissionsLocationAll(this)) {
//            binding.apply {
//                binding.btnLocation.isEnabled = false
//                binding.btnLocation.setBackgroundResource(R.drawable.ic_switch_on)
//            }
//        }
//        setCheckUsageStats(hasUsageStatsPermission())

        checkPermissionNotification()

//        if (hasCameraPermission() || isPermissionNotifica tion() || hasContactPermission() ||
//            hasPermissionsLocationAll(this) || hasAllFilePermission()
//        ) {
//            binding.btnContinue.text = getString(R.string.string_continue)
//        } else {
//            binding.btnContinue.text = getString(R.string.string_continue_without_permission)
//        }
    }


    private fun checkPermissionNotification() {
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            isPermissionNotification = true
            binding.btnNotification.isEnabled = false
            binding.btnNotification.setBackgroundResource(R.drawable.ic_switch_on)
        } else {
            isPermissionNotification = false
            binding.btnNotification.isEnabled = true
            binding.btnNotification.setBackgroundResource(R.drawable.ic_switch_off)
        }
    }

    private fun isPermissionNotification(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }


    override fun setBinding(layoutInflater: LayoutInflater): ActivityPermissionBinding {
        return ActivityPermissionBinding.inflate(layoutInflater)
    }

    override fun initView() {

    }

    private fun showDialogGotoSetting() {
        val dialog = Dialog(this, R.style.CustomBottomSheetDialog)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_go_to_permission)
        dialog.setCanceledOnTouchOutside(true)
        val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
        val height = (resources.displayMetrics.heightPixels * 0.90).toInt()
        dialog.window?.setLayout(width, height)
        dialog.findViewById<TextView>(R.id.txtGoToSetting).setOnClickListener {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            val uri = Uri.fromParts("package", packageName, null)
            intent.data = uri
            startActivity(intent)
            dialog.dismiss()
        }
        dialog.show()
    }

//    private fun requestContactPermission() {
//        if (ActivityCompat.checkSelfPermission(
//                this,
//                Manifest.permission.READ_CONTACTS
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//            ActivityCompat.requestPermissions(
//                this,
//                arrayOf(Manifest.permission.READ_CONTACTS),
//                CONTACT_PERMISSION_CODE
//            )
//        }
//    }
//
//    private fun loadNative(ads: String, isLoad: Boolean) {
//        if (ConsentHelper.getInstance(this).canRequestAds() &&
//            hasNetworkConnection()
//            && isLoad &&
//            Admob.getInstance().isLoadFullAds
//        ) {
//            binding.frNativeAds.show()
//            Admob.getInstance()
//                .loadNativeAd(
//                    this,
//                    ads,
//                    object : NativeCallback() {
//                        override fun onNativeAdLoaded(nativeAd: NativeAd?) {
//                            val adView = LayoutInflater.from(this@PermissionActivity)
//                                .inflate(
//                                    R.layout.ads_native_small_media,
//                                    null
//                                ) as NativeAdView
//
//                            adView.findViewById<RelativeLayout>(R.id.ad_unit_content).background =
//                                null
//
//                            binding.frNativeAds.removeAllViews()
//                            binding.frNativeAds.addView(adView)
//                            Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
//                        }
//
//                        override fun onAdFailedToLoad() {
//                            binding.frNativeAds.removeAllViews()
//                            binding.frNativeAds.gone()
//                        }
//                    })
//        } else {
//            binding.frNativeAds.removeAllViews()
//            binding.frNativeAds.gone()
//        }
//    }


    companion object {
        private const val REQUEST_READ_CALL_LOG = 1001
        private const val REQUEST_CONTACTS = 1002
        private const val REQUEST_READ_PHONE_STATE = 1003
        private const val REQUEST_CALL_PHONE = 1004

        fun newIntent(context: Context): Intent {
            return Intent(context, PermissionActivity::class.java)
        }
    }
}
