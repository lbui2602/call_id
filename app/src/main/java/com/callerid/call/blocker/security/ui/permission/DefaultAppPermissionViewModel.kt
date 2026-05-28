package com.callerid.call.blocker.security.ui.permission

import android.content.Context
import com.callerid.call.blocker.security.base.BaseViewModel
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class DefaultAppPermissionViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val phoneNumberRepository: PhoneNumberRepository
) : BaseViewModel() {


}