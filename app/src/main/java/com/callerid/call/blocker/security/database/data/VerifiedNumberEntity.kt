package com.callerid.call.blocker.security.database.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
class VerifiedNumberEntity(
    @PrimaryKey
    var phoneNumber: String,
    var firstName: String,
    var lastName: String,
    var photoUri: String
)