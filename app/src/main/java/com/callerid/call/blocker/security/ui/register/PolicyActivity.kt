package com.callerid.call.blocker.security.ui.register

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityPolicyBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.ads.AdsConfig.Companion.loadBanner
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PolicyActivity : BaseActivity<ActivityPolicyBinding>() {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    override fun setBinding(layoutInflater: LayoutInflater): ActivityPolicyBinding {
        return ActivityPolicyBinding.inflate(layoutInflater)
    }

    var count = 0
    var countOverlay = 0
    private val PERMISSIONS_REQUEST_CODE: Int = 4556


    private val REQUIRED_PERMISSIONS: Array<String> = arrayOf(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.CALL_PHONE
    )

    override fun initView() {


        binding.apply {
            Log.d("vtn", "policy: ${AdsConfig.is_load_banner_all}")
            loadBanner(this@PolicyActivity, binding.banner, binding.shimmer as ViewGroup)
            agreeButton.setOnClickListener {
                startActivity(Intent(this@PolicyActivity, DefaultAppPermissionActivity::class.java))

            }
        }

    }


    private val requestOverlayLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (areAllPermissionsGranted()) {
                preferenceHelper.hidePermission()
                preferenceHelper.isFirstTimeInApp = false
            }
            val intent = Intent(this@PolicyActivity, HomeActivity::class.java)
            startActivity(
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }


    private fun checkPermissionAndNavigateScreen() {
        Log.d("vtn", "areAllPermissionsGranted(): ${areAllPermissionsGranted()} ")
        if (!areAllPermissionsGranted()) {
            ActivityCompat.requestPermissions(
                this, REQUIRED_PERMISSIONS, PERMISSIONS_REQUEST_CODE
            )
        } else if (isOverlayPermissionGrated().not()) {
            checkOverlayPermission()
        } else {
            preferenceHelper.hidePermission()
            preferenceHelper.isFirstTimeInApp = false

            val intent = Intent(this@PolicyActivity, HomeActivity::class.java)
            startActivity(
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()

        }
    }

    private fun checkOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            requestOverlayLauncher.launch(intent)
        } else {
            if (areAllPermissionsGranted()) {
                preferenceHelper.hidePermission()
                preferenceHelper.isFirstTimeInApp = false
            }
            val intent = Intent(this@PolicyActivity, HomeActivity::class.java)
            startActivity(
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }
    }

    private fun isOverlayPermissionGrated(): Boolean {
        return (!Settings.canDrawOverlays(this))
    }


    private fun areAllPermissionsGranted(): Boolean {
        for (permission in REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            Log.d("vtn", " request areAllPermissionsGranted(): ${areAllPermissionsGranted()} ")
            if (!areAllPermissionsGranted()) {
                Toast.makeText(this, getString(R.string.permissions_not_granted), Toast.LENGTH_SHORT).show()
                ActivityCompat.requestPermissions(
                    this, REQUIRED_PERMISSIONS, PERMISSIONS_REQUEST_CODE
                )
            } else {
                checkOverlayPermission()
            }
        }
    }


    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, PolicyActivity::class.java)
        }
    }


}