package com.callerid.call.blocker.security.database.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class PhoneNumberEntity(
    var countryCode: String? = null,
    var dialingCode: Int? = null,
    @PrimaryKey
    var phoneNumber: String = "",
    var isBlocked: Boolean? = null,
    var isFavorite: Boolean? = null,
    var isSpam: Boolean? = null,
    var isVerified: Boolean? = null,
    var firstName: String? = null,
    var lastName: String? = null,
    var email: String? = null,
    var dateOfBirth: String? = null,
    var createAt: String? = null,
    var updateAt: String? = null
)