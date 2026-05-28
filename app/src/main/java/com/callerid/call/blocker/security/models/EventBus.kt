package com.callerid.call.blocker.security.models

import com.callerid.call.blocker.security.network.response.AppUserResults

data class NumberInfoEvent(
    val userResults: AppUserResults?,
    val phoneNumber: String?,
    val type: String?
)

class GetRecentCallEvent()
class GetSpamCallEvent()
class GetBlockCallEvent()
class GetProfileEvent()

class ClearAllRecent()

class RefreshMessages

data class GrantedSMSPermissionEvent(
    val position: Int
)

class NextIntroEvent()