package com.callerid.call.blocker.security.models

data class Profile(
    val firstName: String = "",
    val lastName: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val email: String = "", // Thêm trường email
    val photoUrl: String = ""
)