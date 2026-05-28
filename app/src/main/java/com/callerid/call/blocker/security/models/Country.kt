package com.callerid.call.blocker.security.models

data class Country(
    val id: Int,
    val name: String,
    val phoneCode: String,
    val photoId: Int,
    val isSelect: Boolean = false
)
