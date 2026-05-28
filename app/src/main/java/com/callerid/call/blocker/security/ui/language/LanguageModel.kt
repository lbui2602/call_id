package com.callerid.call.blocker.security.ui.language

data class LanguageModel(
    var name: String,
    var des: String,
    var code: String,
    var active: Boolean = false
)