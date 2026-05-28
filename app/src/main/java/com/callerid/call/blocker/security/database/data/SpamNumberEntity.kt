package com.callerid.call.blocker.security.database.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SpamNumberEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    var name: String = "",
    var phonePhotoUri: String = "",
    var phoneNumber: String,
)