package com.callerid.call.blocker.security.enums

import com.callerid.call.blocker.security.R

enum class PhoneNumberVerifiedStatusEnum {
    NONE, VERIFYING, VERIFIED, SPAM;

    fun getText(): Int {
        return when (this) {
            NONE -> com.simplemobiletools.commons.R.string.none
            VERIFIED -> R.string.verified
            VERIFYING -> R.string.verified
            SPAM -> R.string.spam
        }
    }

    fun getTextColor(): Int {
        return when (this) {
            NONE -> R.color.black
            VERIFIED -> R.color.white
            VERIFYING -> R.color.white
            SPAM -> R.color.white
        }
    }

    fun getDrawableText(): Int {
        return when (this) {
            NONE -> R.drawable.bg_text_mark_none_call
            SPAM -> R.drawable.bg_text_mark_spam_call
            VERIFYING -> R.drawable.bg_text_mark_verified_call
            VERIFIED -> R.drawable.bg_text_mark_verified_call
        }
    }

    fun getStrokeColor(): Int {
        return when (this) {
            NONE -> R.color.gray
            SPAM -> com.simplemobiletools.commons.R.color.md_red
            VERIFYING -> com.simplemobiletools.commons.R.color.md_yellow
            VERIFIED -> com.simplemobiletools.commons.R.color.md_blue
        }
    }
    fun getBgDrawable(): Int {
        return when (this) {
            NONE -> R.drawable.bg_gradient_blue
            SPAM -> R.drawable.bg_gradient_spam
            VERIFYING -> R.drawable.bg_gradient_blue
            VERIFIED -> R.drawable.bg_gradient_blue
        }
    }
}