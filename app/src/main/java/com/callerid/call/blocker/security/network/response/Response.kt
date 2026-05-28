package com.callerid.call.blocker.security.network.response

data class Response(
    val message: String,
    val status: Int,
    val success: Boolean,
    val resultCode: String
)