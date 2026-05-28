package com.callerid.call.blocker.security.network.response

data class SendOtpResponse(
    val domain: String,
    val installationId: String,
    val message: String,
    val parsedCountryCode: String,
    val parsedPhoneNumber: Long,
    val phones: List<Phone>,
    val status: Int,
    val suspended: Boolean,
    val ttl: Int,
    val userId: Long,
    val requestId: String,
    val method: String,
    val tokenTtl: Int,
)

data class Phone(
    val countryCode: String,
    val phoneNumber: Long,
    val priority: Int
)