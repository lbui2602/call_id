package com.callerid.call.blocker.security.helpers

import android.content.ComponentName
import android.content.Context
import android.telecom.PhoneAccountHandle
import com.callerid.call.blocker.security.extensions.getDefaultKeyboardHeight
import com.callerid.call.blocker.security.extensions.getPhoneAccountHandleModel
import com.callerid.call.blocker.security.models.SpeedDial
import com.callerid.call.blocker.security.models.message.Conversation
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simplemobiletools.commons.helpers.BaseConfig
import androidx.core.content.edit

class Config(context: Context) : BaseConfig(context) {
    companion object {
        fun newInstance(context: Context) = Config(context)
    }

    fun getSpeedDialValues(): ArrayList<SpeedDial> {
        val speedDialType = object : TypeToken<List<SpeedDial>>() {}.type
        val speedDialValues = Gson().fromJson<ArrayList<SpeedDial>>(speedDial, speedDialType) ?: ArrayList(1)

        for (i in 1..9) {
            val speedDial = SpeedDial(i, "", "")
            if (speedDialValues.firstOrNull { it.id == i } == null) {
                speedDialValues.add(speedDial)
            }
        }

        return speedDialValues
    }

    fun getCustomSIM(number: String): PhoneAccountHandle? {
        val myPhoneAccountHandle = prefs.getPhoneAccountHandleModel(REMEMBER_SIM_PREFIX + number, null)
        return if (myPhoneAccountHandle != null) {
            val packageName = myPhoneAccountHandle.packageName
            val className = myPhoneAccountHandle.className
            val componentName = ComponentName(packageName, className)
            val id = myPhoneAccountHandle.id
            PhoneAccountHandle(componentName, id)
        } else {
            null
        }
    }

    fun addPinnedConversations(conversations: List<Conversation>) {
        pinnedConversations = pinnedConversations.plus(conversations.map { it.threadId.toString() })
    }

    fun removePinnedConversationByThreadId(threadId: Long) {
        pinnedConversations = pinnedConversations.minus(threadId.toString())
    }

    fun removePinnedConversations(conversations: List<Conversation>) {
        pinnedConversations = pinnedConversations.minus(conversations.map { it.threadId.toString() }.toSet())
    }

    var dialpadBeeps: Boolean
        get() = prefs.getBoolean(DIALPAD_BEEPS, true)
        set(dialpadBeeps) = prefs.edit().putBoolean(DIALPAD_BEEPS, dialpadBeeps).apply()
    var dialpadVibration: Boolean
        get() = prefs.getBoolean(DIALPAD_VIBRATION, true)
        set(dialpadVibration) = prefs.edit().putBoolean(DIALPAD_VIBRATION, dialpadVibration).apply()
    var pinnedConversations: Set<String>
        get() = prefs.getStringSet(PINNED_CONVERSATIONS, HashSet<String>())!!
        set(pinnedConversations) = prefs.edit().putStringSet(PINNED_CONVERSATIONS, pinnedConversations).apply()
    var isArchiveAvailable: Boolean
        get() = prefs.getBoolean(IS_ARCHIVE_AVAILABLE, true)
        set(isArchiveAvailable) = prefs.edit().putBoolean(IS_ARCHIVE_AVAILABLE, isArchiveAvailable).apply()
    var enableDeliveryReports: Boolean
        get() = prefs.getBoolean(ENABLE_DELIVERY_REPORTS, false)
        set(enableDeliveryReports) = prefs.edit().putBoolean(ENABLE_DELIVERY_REPORTS, enableDeliveryReports).apply()

    var sendLongMessageMMS: Boolean
        get() = prefs.getBoolean(SEND_LONG_MESSAGE_MMS, false)
        set(sendLongMessageMMS) = prefs.edit().putBoolean(SEND_LONG_MESSAGE_MMS, sendLongMessageMMS).apply()

    var sendGroupMessageMMS: Boolean
        get() = prefs.getBoolean(SEND_GROUP_MESSAGE_MMS, false)
        set(sendGroupMessageMMS) = prefs.edit().putBoolean(SEND_GROUP_MESSAGE_MMS, sendGroupMessageMMS).apply()
    var useRecycleBin: Boolean
        get() = prefs.getBoolean(USE_RECYCLE_BIN, false)
        set(useRecycleBin) = prefs.edit().putBoolean(USE_RECYCLE_BIN, useRecycleBin).apply()
    var useSimpleCharacters: Boolean
        get() = prefs.getBoolean(USE_SIMPLE_CHARACTERS, false)
        set(useSimpleCharacters) = prefs.edit().putBoolean(USE_SIMPLE_CHARACTERS, useSimpleCharacters).apply()
    var sendOnEnter: Boolean
        get() = prefs.getBoolean(SEND_ON_ENTER, false)
        set(sendOnEnter) = prefs.edit().putBoolean(SEND_ON_ENTER, sendOnEnter).apply()
    var keyboardHeight: Int
        get() = prefs.getInt(SOFT_KEYBOARD_HEIGHT, context.getDefaultKeyboardHeight())
        set(keyboardHeight) = prefs.edit().putInt(SOFT_KEYBOARD_HEIGHT, keyboardHeight).apply()
    var mmsFileSizeLimit: Long
        get() = prefs.getLong(MMS_FILE_SIZE_LIMIT, FILE_SIZE_600_KB)
        set(mmsFileSizeLimit) = prefs.edit().putLong(MMS_FILE_SIZE_LIMIT, mmsFileSizeLimit).apply()
    var disableSwipeToAnswer: Boolean
        get() = prefs.getBoolean(DISABLE_SWIPE_TO_ANSWER, false)
        set(disableSwipeToAnswer) = prefs.edit().putBoolean(DISABLE_SWIPE_TO_ANSWER, disableSwipeToAnswer).apply()

    var disableProximitySensor: Boolean
        get() = prefs.getBoolean(DISABLE_PROXIMITY_SENSOR, false)
        set(disableProximitySensor) = prefs.edit().putBoolean(DISABLE_PROXIMITY_SENSOR, disableProximitySensor).apply()
    var alwaysShowFullscreen: Boolean
        get() = prefs.getBoolean(ALWAYS_SHOW_FULLSCREEN, false)
        set(alwaysShowFullscreen) = prefs.edit().putBoolean(ALWAYS_SHOW_FULLSCREEN, alwaysShowFullscreen).apply()
    var groupSubsequentCalls: Boolean
        get() = prefs.getBoolean(GROUP_SUBSEQUENT_CALLS, true)
        set(groupSubsequentCalls) = prefs.edit().putBoolean(GROUP_SUBSEQUENT_CALLS, groupSubsequentCalls).apply()

    fun getUseSIMIdAtNumber(number: String) = prefs.getInt(USE_SIM_ID_PREFIX + number, 0)
    var lockScreenVisibilitySetting: Int
        get() = prefs.getInt(LOCK_SCREEN_VISIBILITY, LOCK_SCREEN_SENDER_MESSAGE)
        set(lockScreenVisibilitySetting) = prefs.edit().putInt(LOCK_SCREEN_VISIBILITY, lockScreenVisibilitySetting)
            .apply()
    var blockedKeywords: Set<String>
        get() = prefs.getStringSet(BLOCKED_KEYWORDS, HashSet<String>())!!
        set(blockedKeywords) = prefs.edit().putStringSet(BLOCKED_KEYWORDS, blockedKeywords).apply()

    var isTypeAutoRejectCall: Boolean
        get() = prefs.getBoolean(BLOCK_CALL_TYPE, true)
        set(isTypeAutoReject) = prefs.edit { putBoolean(BLOCK_CALL_TYPE, isTypeAutoReject) }

    var enableCommonSpammer: Boolean
        get() = prefs.getBoolean(ENABLE_COMMON_SPAMMER, false)
        set(enableCommonSpammer) = prefs.edit { putBoolean(ENABLE_COMMON_SPAMMER, enableCommonSpammer) }

    var enablePrivateHiddenNumber: Boolean
        get() = prefs.getBoolean(ENABLE_PRIVATE_HIDDEN_NUMBER, false)
        set(enablePrivateHiddenNumber) = prefs.edit {
            putBoolean(ENABLE_PRIVATE_HIDDEN_NUMBER, enablePrivateHiddenNumber)
        }
    var enableInternationalNumber: Boolean
        get() = prefs.getBoolean(ENABLE_INTERNATIONAL_NUMBER, false)
        set(enableInternationalNumber) = prefs.edit {
            putBoolean(ENABLE_INTERNATIONAL_NUMBER, enableInternationalNumber)
        }
    var enableNotInContact: Boolean
        get() = prefs.getBoolean(ENABLE_NOT_IN_CONTACT, false)
        set(enableNotInContact) = prefs.edit { putBoolean(ENABLE_NOT_IN_CONTACT, enableNotInContact) }

    var enableCallNotification: Boolean
        get() = prefs.getBoolean(ENABLE_CALL_NOTIFICATION, true)
        set(enableCallNotification) = prefs.edit { putBoolean(ENABLE_CALL_NOTIFICATION, enableCallNotification) }

    var enableMessageNotification: Boolean
        get() = prefs.getBoolean(ENABLE_MESSAGE_NOTIFICATION, true)
        set(enableMessageNotification) = prefs.edit {
            putBoolean(ENABLE_MESSAGE_NOTIFICATION, enableMessageNotification)
        }

    var enableVibrate: Boolean
        get() = prefs.getBoolean(ENABLE_VIBRATE, true)
        set(enableVibrate) = prefs.edit { putBoolean(ENABLE_VIBRATE, enableVibrate) }

    var enableLoadData: Boolean
        get() = prefs.getBoolean(ENABLE_LOAD_DATA, false)
        set(enableLoadData) = prefs.edit { putBoolean(ENABLE_LOAD_DATA, enableLoadData) }

    var isLoadDataSecondTime: Boolean
        get() = prefs.getBoolean(ENABLE_LOAD_DATA_SECOND, false)
        set(enableLoadData) = prefs.edit { putBoolean(ENABLE_LOAD_DATA_SECOND, enableLoadData) }


}
