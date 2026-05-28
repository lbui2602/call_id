package com.callerid.call.blocker.security.extensions

import android.content.Context
import android.telephony.TelephonyManager
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.Phonenumber
import java.text.SimpleDateFormat
import java.util.Locale

fun String.getExtensionFromMimeType(): String {
    return when (lowercase()) {
        "image/png" -> ".png"
        "image/apng" -> ".apng"
        "image/webp" -> ".webp"
        "image/svg+xml" -> ".svg"
        "image/gif" -> ".gif"
        else -> ".jpg"
    }
}

fun String.isImageMimeType(): Boolean {
    return lowercase().startsWith("image")
}

fun String.isGifMimeType(): Boolean {
    return lowercase().endsWith("gif")
}

fun String.isVideoMimeType(): Boolean {
    return lowercase().startsWith("video")
}

fun String.isVCardMimeType(): Boolean {
    val lowercase = lowercase()
    return lowercase.endsWith("x-vcard") || lowercase.endsWith("vcard")
}

fun String.isAudioMimeType(): Boolean {
    return lowercase().startsWith("audio")
}

fun String.isCalendarMimeType(): Boolean {
    return lowercase().endsWith("calendar")
}

fun String.isPdfMimeType(): Boolean {
    return lowercase().endsWith("pdf")
}

fun String.isZipMimeType(): Boolean {
    return lowercase().endsWith("zip")
}

fun String.isPlainTextMimeType(): Boolean {
    return lowercase() == "text/plain"
}


fun String.getIsoCodeFromPhoneNumber(context: Context): String? {
    val phoneUtil = PhoneNumberUtil.getInstance()
    return try {
        val number: Phonenumber.PhoneNumber = phoneUtil.parse(this, getSimCountryIso(context))
        phoneUtil.getRegionCodeForNumber(number)
    } catch (e: Exception) {
        e.printStackTrace()
        null // Handle invalid number case
    }
}

fun String.formatPhoneNumber(context: Context): String? {
    val phoneUtil = PhoneNumberUtil.getInstance()
    return try {
        val number: Phonenumber.PhoneNumber = phoneUtil.parse(this, getSimCountryIso(context))
        phoneUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.NATIONAL) // Formats the number
    } catch (e: Exception) {
        e.printStackTrace()
        null // Handle error
    }
}

fun getSimCountryIso(context: Context): String? {
    val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    return telephonyManager?.simCountryIso?.uppercase()
}
