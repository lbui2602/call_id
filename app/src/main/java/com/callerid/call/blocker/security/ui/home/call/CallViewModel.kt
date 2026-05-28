package com.callerid.call.blocker.security.ui.home.call

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.callerid.call.blocker.security.base.BaseViewModel
import com.callerid.call.blocker.security.database.data.VerifiedNumberEntity
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.extensions.getIsoCodeFromPhoneNumber
import com.callerid.call.blocker.security.extensions.toArrayList
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.models.SearchNumberInfoRequest
import com.callerid.call.blocker.security.network.handle.Resource
import com.callerid.call.blocker.security.network.response.NumberInfoResponse
import com.callerid.call.blocker.security.repository.ContactRepository
import com.callerid.call.blocker.security.ui.home.contact.ContactsViewModel
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.SMT_PRIVATE
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class CallViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val phoneNumberRepository: PhoneNumberRepository,
    val contactRepository: ContactRepository
) : BaseViewModel() {
    val recentCalls: MutableLiveData<List<RecentCall>> = MutableLiveData()
    val numberInfoResponse = MutableLiveData<Resource<NumberInfoResponse>>()
    val isInSpamList = MutableLiveData<Boolean>(false)
    val contacts = MutableLiveData<List<Contact>>()
    val refreshRecent = MutableLiveData<Boolean>()

    private var allRecentCalls = listOf<RecentCall>()
    fun getRecentCall(groupCall: Boolean = true, limit: Int) {
        scope.launch {
            val privateCursor = context.getMyContactsCursor(false, true)
            RecentsHelper(context).getRecentCalls(groupCall, limit) { recents ->
                ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                    val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)

                    allRecentCalls = recents
                        .setNamesIfEmpty(contacts, privateContacts)
                        .hidePrivateContacts(privateContacts, true)

                    recentCalls.postValue(allRecentCalls)
                }
            }
        }
    }
    fun getContact() {
        CoroutineScope(Dispatchers.IO).launch {
            val contactsList = ArrayList<Contact>()

            val privateCursor = context.getMyContactsCursor(false, true)
            ContactsHelper(context).getContacts(getAll = true, showOnlyContactsWithNumbers = true) { contacts ->
                contactsList.addAll(contacts)

                if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                    val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                    if (privateContacts.isNotEmpty()) {
                        contactsList.addAll(privateContacts)
                        contactsList.sort()
                    }
                }
            }
            contacts.postValue(contactsList.sortedBy { it.getNameToDisplay() }.toArrayList())
        }

    }

    fun findContactByCall(list: MutableList<Contact>, phoneNumber : String): Contact? {
        var contactFound : Contact ?= null
        CoroutineScope(Dispatchers.IO).launch {
            contactFound = list.find { it.doesHavePhoneNumber(phoneNumber) }
        }
        return contactFound
    }

    private fun List<RecentCall>.setNamesIfEmpty(
        contacts: List<Contact>,
        privateContacts: List<Contact>
    ): ArrayList<RecentCall> {
        val contactsWithNumbers = contacts.filter { it.phoneNumbers.isNotEmpty() }
        return map { recent ->
            if (recent.phoneNumber == recent.name) {
                val privateContact = privateContacts.firstOrNull { it.doesContainPhoneNumber(recent.phoneNumber) }
                val contact =
                    contactsWithNumbers.firstOrNull { it.phoneNumbers.first().normalizedNumber == recent.phoneNumber }

                when {
                    privateContact != null -> recent.copy(name = privateContact.getNameToDisplay())
                    contact != null -> recent.copy(name = contact.getNameToDisplay())
                    else -> recent
                }
            } else {
                recent
            }
        } as ArrayList
    }

    private fun List<RecentCall>.hidePrivateContacts(
        privateContacts: List<Contact>,
        shouldHide: Boolean
    ): List<RecentCall> {
        return if (shouldHide) {
            filterNot { recent ->
                val privateNumbers = privateContacts.flatMap { it.phoneNumbers }.map { it.value }
                recent.phoneNumber in privateNumbers
            }
        } else {
            this
        }
    }


    fun searchPhoneNumber(iso: String, phoneNumber: String): MutableLiveData<Resource<NumberInfoResponse>> {
        numberInfoResponse.postValue(Resource.loading())
        scope.launch {
            val request = SearchNumberInfoRequest(iso, phoneNumber)
            numberInfoResponse.postValue(contactRepository.getContactNameByPhoneNumber(request))
        }
        return numberInfoResponse
    }

    suspend fun getVerifiedNumbers(): List<VerifiedNumberEntity> {
        return phoneNumberRepository.getVerifiedNumbers()
    }

    fun verifyPhoneNumber(phoneNumber: String): MutableLiveData<Resource<NumberInfoResponse>> {
        val numberInfoResponse = MutableLiveData<Resource<NumberInfoResponse>>()
        numberInfoResponse.postValue(Resource.loading())
        scope.launch {
            val request = SearchNumberInfoRequest(phoneNumber.getIsoCodeFromPhoneNumber(context) ?: "", phoneNumber)
            numberInfoResponse.postValue(contactRepository.getContactNameByPhoneNumber(request))
        }
        return numberInfoResponse
    }

    fun addVerifiedNumber(verifiedNumberEntity: VerifiedNumberEntity) {
        scope.launch {
            phoneNumberRepository.addVerifiedNumber(verifiedNumberEntity)
        }
    }


    fun checkNumberSpamExist(phoneNumber: String) {
        scope.launch {
            isInSpamList.postValue(phoneNumberRepository.checkNumberSpamExist(phoneNumber))
        }
    }
}