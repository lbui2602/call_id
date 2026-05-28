package com.simplemobiletools.commons.helpers

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

object SystemUtilCommon {
    private var myLocale: Locale? = null

    // Lưu ngôn ngữ đã cài đặt
    fun saveLocale(context: Context, lang: String?) {
        setPreLanguage(context, lang)
    }

    // Load lại ngôn ngữ đã lưu và thay đổi chúng
    fun setLocale(context: Context) {
        val language = getPreLanguage(context)
        if (language == "") {
            val config = Configuration()
            val locale = Locale.getDefault()
            Locale.setDefault(locale)
            config.locale = locale
            context.resources
                .updateConfiguration(config, context.resources.displayMetrics)
        } else {
            changeLang(language, context)
        }
    }

    // method phục vụ cho việc thay đổi ngôn ngữ.
    fun changeLang(language: String?, context: Context) {
        var myLocale: Locale? = null
        language?.let {
            if (language.equals("", ignoreCase = true)) return
            myLocale = language?.let {
                if (it.equals("pt-rPT")) {
                    Locale("pt", "PT")
                } else if (it.equals("pt-rBR")) {
                    Locale("pt", "BR")
                } else if (it.equals("zh-rCN")) {
                    Locale("zh", "CN")
                } else if (it.equals("zh-rTW")) {
                    Locale("zh", "TW")
                } else {
                    Locale(it)
                }
            }

            myLocale?.let {
                Locale.setDefault(it)
            }
            val res = context.resources
            val config = Configuration(res.configuration)
            config.locale = myLocale
            config.setLayoutDirection(myLocale)
            res.updateConfiguration(config, res.displayMetrics)
            saveLocale(context, language)

        }
    }

    fun getPreLanguage(mContext: Context): String? {
        val preferences = mContext.getSharedPreferences("data", Context.MODE_PRIVATE)
        return preferences.getString("KEY_LANGUAGE", "en")
    }

    fun getPreLanguage2(mContext: Context): String? {
        val preferences = mContext.getSharedPreferences("data", Context.MODE_PRIVATE)
        return preferences.getString("KEY_LANGUAGE", null)
    }

    fun setPreLanguage(context: Context, language: String?) {
        if (language == null || language == "") {
            return
        } else {
            val preferences = context.getSharedPreferences("MY_PRE", Context.MODE_PRIVATE)
            preferences.edit().putString("KEY_LANGUAGE", language).apply()
        }
    }

    fun getLocalContext(c: Context): Context {
        val sharedPreferences = c.getSharedPreferences("MY_PRE", Context.MODE_PRIVATE)

        return updateResources(c, sharedPreferences.getString("KEY_LANGUAGE", "en") ?: "en")
    }

    private fun updateResources(contextMain: Context, language: String): Context {
        var context: Context = contextMain
        val locale: Locale = when (language) {
            "zh-rTW" -> Locale("zh", "TW")
            "zh-TW" -> Locale("zh", "TW")
            "zh-rCN" -> Locale("zh", "CN")
            "pt-rBR" -> Locale("pt", "BR")
            else -> Locale(language)
        }
        Locale.setDefault(locale)
        val res: Resources = context.resources
        val config = Configuration(res.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        context = context.createConfigurationContext(config)
        return context
    }


    fun getLanguageApp(): List<String> {
        val languages: MutableList<String> = ArrayList()
        languages.add("en")
        languages.add("zh")
        languages.add("zh-TW")
        languages.add("hi")
        languages.add("es")
        languages.add("pt-BR")
        languages.add("pt")
        languages.add("fr")
        languages.add("ar")
        languages.add("ru")
        languages.add("de")
        languages.add("ja")
        languages.add("tr")
        languages.add("ko")
        languages.add("in")
        languages.add("bn")
        return languages
    }



}