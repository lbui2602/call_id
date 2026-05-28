package com.callerid.call.blocker.security.helpers

import android.content.Context
import android.content.Context.MODE_PRIVATE
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit


interface SharedPreferenceHelper {
    fun setString(key: String, value: String)
    fun getString(key: String): String?

    fun setInt(key: String, value: Int)
    fun getInt(key: String): Int?

    fun setBoolean(key: String, value: Boolean)
    fun getBoolean(key: String): Boolean?

}

@Singleton
class PreferenceHelper @Inject constructor(
    @ApplicationContext context: Context
) : SharedPreferenceHelper {
    companion object {
        const val APP_PREFS = "app_prefs"
        const val LAST_RATE_PREFS = "last_rate_prefs"

        const val PREF_CURRENT_LANGUAGE = "pref_current_language"
        const val PREF_SHOWED_START_LANGUAGE = "pref_showed_start_language"
        const val PREF_FIRST_APP_OPENED = "pref_first_app_opened"
        const val PREF_FIRST_PER_OPENED = "PREF_FIRST_PER_OPENED"
        const val PREF_LAST_BASE = "pref_last_base"  // Last base selected
        const val PREF_BASE_RATE = "pref_base_rate"  // Base of last rate

        const val SWITCH_BUTTON_KEY = "switch"
        const val PREF_KEY = "pref"
        const val TICK_FORMAT_NUMBER = "tick_format_number"
        const val SELECT_FORMAT_NUMBER = "select_format_number"
        const val SELECT_TYPE_NUMBER = "select_type_number"

        const val PREF_LAST_DATE = "pref_last_date"  // Base of last rate
        const val COUNT_RATE_HOME = "COUNT_RATE_HOME"
        const val COUNT_RATE_CHAT = "COUNT_RATE_CHAT"
        const val COUNT_RATE = "COUNT_RATE"
        const val IS_LOGIN = "IS_LOGIN"
        const val IS_REGISTER = "IS_REGISTER"
        const val PROFILE_ID = "PROFILE_ID"
        const val PHONE_NUMBER = "PHONE_NUMBER"
        const val COUNT_EXIT_TIME = "COUNT_EXIT_TIME"
        const val COUNT_BACK_TIME = "COUNT_BACK_TIME"

        const val COUNT_NOTIFICATION = "count_notification"


    }

    private val sharedPreferences by lazy {
        context.getSharedPreferences(APP_PREFS, MODE_PRIVATE)
    }

    fun hidePermission() {
        sharedPreferences.edit().putBoolean("show_permission", false).commit()
    }

    fun showPermission(): Boolean {
        return sharedPreferences.getBoolean("show_permission", true)
    }

    fun setLogin(isLogin: Boolean) {
        sharedPreferences.edit().putBoolean(IS_LOGIN, isLogin).apply()
    }

    fun isLogin(): Boolean {
        return sharedPreferences.getBoolean(IS_LOGIN, false)
    }

    fun setRegister(isRegister: Boolean) {
        sharedPreferences.edit().putBoolean(IS_REGISTER, isRegister).apply()
    }


    fun isRegister(): Boolean {
        return sharedPreferences.getBoolean(IS_REGISTER, false)
    }

    fun setProfileId(profileId: String) {
        sharedPreferences.edit().putString(PROFILE_ID, profileId).apply()
    }

    fun getProfileId(): String? {
        return sharedPreferences.getString(PROFILE_ID, "")
    }

    fun setPhoneNumber(number: String) {
        sharedPreferences.edit().putString(PHONE_NUMBER, number).apply()
    }

    fun getPhoneNumber(): String? {
        return sharedPreferences.getString(PHONE_NUMBER, "")
    }


    fun hideFavourite() {
        sharedPreferences.edit().putBoolean("show_favourite", false).commit()
    }

    fun forceRated() {
        sharedPreferences.edit().putBoolean("rate", true).commit()
    }

    fun isRate(): Boolean {
        return sharedPreferences.getBoolean("rate", false)
    }

    fun increaseCountRate() {
        sharedPreferences.edit().putInt(COUNT_RATE, sharedPreferences.getInt(COUNT_RATE, 1) + 1).apply()
    }

    fun getCountRate(): Int {
        return sharedPreferences.getInt(COUNT_RATE, 1)
    }

    fun plusCountRateChat() {
        sharedPreferences.edit().putInt(COUNT_RATE_CHAT, sharedPreferences.getInt(COUNT_RATE_CHAT, 1) + 1).apply()
    }

    fun getCountRateChat(): Int {
        return sharedPreferences.getInt(COUNT_RATE_CHAT, 1)
    }

    fun increaseCountRateHome() {
        sharedPreferences.edit().putInt(COUNT_RATE_HOME, sharedPreferences.getInt(COUNT_RATE_HOME, 0) + 1).apply()
    }

    fun getCountRateHome(): Int {
        return sharedPreferences.getInt(COUNT_RATE_HOME, 0)
    }

    var countExitTime: Int
        get() = sharedPreferences.getInt(COUNT_EXIT_TIME, 1)
        set(count) = sharedPreferences.edit() { putInt(COUNT_EXIT_TIME, count) }

    var countBackDetailTime: Int
        get() = sharedPreferences.getInt(COUNT_BACK_TIME, 0)
        set(count) = sharedPreferences.edit() { putInt(COUNT_BACK_TIME, count) }

    var isFirstTimeInApp: Boolean
        get() = sharedPreferences.getBoolean(PREF_FIRST_APP_OPENED, true)
        set(boolean) = sharedPreferences.edit().putBoolean(PREF_FIRST_APP_OPENED, boolean).apply()

    var isFirstPermis: Boolean
        get() = sharedPreferences.getBoolean(PREF_FIRST_PER_OPENED, true)
        set(boolean) = sharedPreferences.edit().putBoolean(PREF_FIRST_PER_OPENED, boolean).apply()

    override fun setString(key: String, value: String) {
        sharedPreferences
            .edit()
            .putString(key, value)
            .apply()
    }

    override fun getString(key: String): String? {
        return sharedPreferences.getString(key, null)
    }

    override fun setInt(key: String, value: Int) {
        sharedPreferences
            .edit()
            .putInt(key, value)
            .apply()
    }

    override fun getInt(key: String): Int {
        return sharedPreferences.getInt(key, 0)
    }

    override fun setBoolean(key: String, value: Boolean) {
        sharedPreferences
            .edit()
            .putBoolean(key, value)
            .apply()
    }

    override fun getBoolean(key: String): Boolean? {
        return sharedPreferences.getBoolean(key, false)
    }

    fun getCountNotificationPer(): Int {
        return sharedPreferences.getInt(COUNT_NOTIFICATION, 1)
    }

    fun increaseCountNotificationPer() {
        sharedPreferences.edit().putInt(
            COUNT_NOTIFICATION,
            sharedPreferences.getInt(COUNT_NOTIFICATION, 1) + 1
        ).commit()
    }
}