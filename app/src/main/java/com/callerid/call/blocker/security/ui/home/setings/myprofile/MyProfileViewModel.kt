package com.callerid.call.blocker.security.ui.home.setings.myprofile

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.callerid.call.blocker.security.base.BaseViewModel
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val phoneNumberRepository: PhoneNumberRepository
) : BaseViewModel() {

    val isEdit = MutableLiveData(false)

}