package com.callerid.call.blocker.security.models

import android.os.Parcelable
import android.telephony.PhoneNumberUtils
import com.callerid.call.blocker.security.enums.PhoneNumberVerifiedStatusEnum
import com.simplemobiletools.commons.extensions.normalizePhoneNumber
import kotlinx.parcelize.Parcelize

/**
 * Used at displaying recent calls.
 * For contacts with multiple numbers specify the number and type
 */
@Parcelize
data class RecentCall(
    val id: Int,
    val phoneNumber: String,
    var name: String,
    var photoUri: String,
    val startTS: Int,
    val duration: Int,
    val type: Int,
    val neighbourIDs: MutableList<Int>,
    val simID: Int,
    val specificNumber: String,
    val specificType: String,
    val isUnknownNumber: Boolean,
    var verifyStatus: PhoneNumberVerifiedStatusEnum = PhoneNumberVerifiedStatusEnum.NONE,
    var isVerified: Boolean = false,
    var isIdentified: Boolean = false,
) : Parcelable {
    fun doesContainPhoneNumber(text: String): Boolean {
        val normalizedText = text.normalizePhoneNumber()
        return PhoneNumberUtils.compare(phoneNumber.normalizePhoneNumber(), normalizedText) ||
                phoneNumber.contains(text) ||
                phoneNumber.normalizePhoneNumber().contains(normalizedText) ||
                phoneNumber.contains(normalizedText)
    }
}
