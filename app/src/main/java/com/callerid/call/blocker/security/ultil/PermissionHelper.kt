package com.callerid.call.blocker.security.ultil

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object PermissionHelper {

    // Danh sách quyền
    private val CONTACTS_PERMISSIONS = arrayOf(
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.WRITE_CONTACTS
    )

    private val CALL_LOG_PERMISSION = Manifest.permission.READ_CALL_LOG
    private val PHONE_STATE_PERMISSION = Manifest.permission.READ_PHONE_STATE
    private val CALL_PHONE_PERMISSION = Manifest.permission.CALL_PHONE

    // Kiểm tra quyền
    fun hasReadCallLogPermission(context: Context) =
        ContextCompat.checkSelfPermission(context, CALL_LOG_PERMISSION) == PackageManager.PERMISSION_GRANTED

    fun hasContactsPermission(context: Context) =
        CONTACTS_PERMISSIONS.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    fun hasReadPhoneStatePermission(context: Context) =
        ContextCompat.checkSelfPermission(context, PHONE_STATE_PERMISSION) == PackageManager.PERMISSION_GRANTED

    fun hasCallPhonePermission(context: Context) =
        ContextCompat.checkSelfPermission(context, CALL_PHONE_PERMISSION) == PackageManager.PERMISSION_GRANTED


    // Hàm yêu cầu quyền
    fun requestReadCallLogPermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, arrayOf(CALL_LOG_PERMISSION), requestCode)
    }

    fun requestContactsPermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, CONTACTS_PERMISSIONS, requestCode)
    }

    fun requestReadPhoneStatePermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, arrayOf(PHONE_STATE_PERMISSION), requestCode)
    }

    fun requestCallPhonePermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, arrayOf(CALL_PHONE_PERMISSION), requestCode)
    }

    // Mở cài đặt ứng dụng để cấp quyền
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }
}