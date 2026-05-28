package com.callerid.call.blocker.security.models

import com.google.gson.annotations.SerializedName

data class PhoneNumberData(var countryCode: String, var dialingCode: Int)
data class InstallationDetails(
    @SerializedName("app")
    val appInfo: AppInfo,
    val device: Device?,
    val language: String?
)

data class AppInfo(
    val buildVersion: Int?,
    val majorVersion: Int?,
    val minorVersion: Int?,
    val store: String?
)

data class Device(
    val deviceId: String?,
    val language: String?,
    val manufacturer: String?,
    val mobileServices: List<String?>?,
    val model: String?,
    val osName: String?,
    val osVersion: String?
)

data class OtpRequest(
    val countryCode: String?,
    val dialingCode: Int?,
    val installationDetails: InstallationDetails?,
    val phoneNumber: String?,
    val region: String?,
    val sequenceNo: Int?
)

data class SearchNumberInfoRequest(
    @SerializedName("iso2")
    val iso2: String,
    @SerializedName("mobile_number")
    val mobileNumber: String,
//    @SerializedName("is_search")
//    val isSearch: Boolean = false,
//    @SerializedName("user_id")
//    val userId: Long = -1
)

data class AdUnit(val interstitialId: String, val nativeId: String)