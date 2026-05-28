package com.callerid.call.blocker.security.database.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class FavouriteNumberEntity(
    @PrimaryKey
    var phoneNumber: String = "",
    var isFavorite: Boolean = false,
    var name: String = "",
    var phonePhotoUri: String = "",
)
