package com.callerid.call.blocker.security.services

import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.lifecycle.MutableLiveData
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager
import com.callerid.call.blocker.security.models.SearchNumberInfoRequest
import com.callerid.call.blocker.security.network.handle.Resource
import com.callerid.call.blocker.security.network.response.NumberInfoResponse
import com.callerid.call.blocker.security.repository.ContactRepository
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.extensions.isNumberBlocked
import com.simplemobiletools.commons.extensions.normalizePhoneNumber
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CallScreeningService : CallScreeningService() {
    @Inject
    lateinit var contactRepository: ContactRepository

    @Inject
    lateinit var phoneNumberRepository: PhoneNumberRepository

    val numberInfoResponse: MutableLiveData<Resource<NumberInfoResponse>> = MutableLiveData()

    @Inject
    lateinit var verifiedCallViewManager: VerifiedCallViewManager

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)
    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart
        when {
            number != null && isNumberBlocked(number.normalizePhoneNumber()) -> {
                respondToCall(callDetails, isBlocked = true)
            }

            number != null && config.enableNotInContact -> {
                val simpleContactsHelper = SimpleContactsHelper(this)
                val privateCursor = getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
                simpleContactsHelper.exists(number, privateCursor) { exists ->
                    respondToCall(callDetails, isBlocked = !exists)
                }
            }

            number != null && config.enableCommonSpammer -> {
                scope.launch {
                    val isNumberBlocked = phoneNumberRepository.checkNumberSpamExist(number)
                    respondToCall(callDetails, isBlocked = isNumberBlocked)
                }
            }

            number == null && config.enablePrivateHiddenNumber -> {
                respondToCall(callDetails, isBlocked = true)
            }

            else -> {
                respondToCall(callDetails, isBlocked = false)
                verifiedCallViewManager.showInComingCallPopup(number ?: "")
            }
        }
    }

    private fun respondToCall(callDetails: Call.Details, isBlocked: Boolean) {
        val response = CallResponse.Builder()
            .setDisallowCall(isBlocked)
            .setRejectCall(isBlocked)
            .setSkipCallLog(isBlocked)
            .setSkipNotification(isBlocked)
            .build()

        respondToCall(callDetails, response)
    }

    private fun getNumberInfo(phoneNumber: String) {
        numberInfoResponse.postValue(Resource.loading())
        CoroutineScope(Dispatchers.IO).launch {
            val request = SearchNumberInfoRequest("VN", phoneNumber)
            numberInfoResponse.postValue(contactRepository.getContactNameByPhoneNumber(request))
        }
    }


}
