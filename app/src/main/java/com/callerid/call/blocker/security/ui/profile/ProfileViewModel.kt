package com.callerid.call.blocker.security.ui.profile

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.callerid.call.blocker.security.base.BaseViewModel
import com.callerid.call.blocker.security.database.data.PhoneNumberEntity
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.extensions.toArrayList
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.models.SearchNumberInfoRequest
import com.callerid.call.blocker.security.network.handle.Resource
import com.callerid.call.blocker.security.network.response.NumberInfoResponse
import com.callerid.call.blocker.security.repository.ContactRepository
import com.callerid.call.blocker.security.ui.home.contact.ContactsViewModel
import com.callerid.call.blocker.security.ultil.StatusBlockSpam
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.SMT_PRIVATE
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject


@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val phoneNumberRepository: PhoneNumberRepository,
    val contactRepository: ContactRepository
) : BaseViewModel() {
    val recentCalls: MutableLiveData<List<RecentCall>> = MutableLiveData()
    val listFullRecentCalls: MutableLiveData<List<RecentCall>> = MutableLiveData()
    val isInSpamList = MutableLiveData(false)

    private var allRecentCalls = mutableListOf<RecentCall>()
    var listRecentCalls = listOf<RecentCall>()

    val contacts = MutableLiveData<List<Contact>>()

    fun getContact() {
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
            this@ProfileViewModel.contacts.postValue(contactsList.sortedBy { it.getNameToDisplay() }.toArrayList())
        }
    }

    fun getRecentCall(name: String) {
        viewModelScope.launch {
            val privateCursor = context.getMyContactsCursor(false, true)
            RecentsHelper(context).getRecentCallsByName(name, true, 100) { recents ->
                ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                    val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)


                    listRecentCalls = recents
                        .setNamesIfEmpty(contacts, privateContacts)
                        .hidePrivateContacts(privateContacts, true)
                        .filter { it.name == name }

                    val groupRecentCall = listRecentCalls.groupBy { it.phoneNumber }
                    groupRecentCall.forEach { (s, recentCalls) ->
                        allRecentCalls.add(recentCalls.first())
                    }

                    recentCalls.postValue(allRecentCalls)
                    listFullRecentCalls.postValue(listRecentCalls)
                }
            }
        }
    }

    fun editProfile(context: Context,contact: Contact, photoUpdateStatus: Int, callback: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            ContactsHelper(context).updateContact(
                context,contact, photoUpdateStatus,
                callback = { isUpdate ->
                    if (isUpdate) {
                        callback()
                    }
                }

            )
        }
    }

    fun addToContact(contact: Contact, callback: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            ContactsHelper(context).insertContact(
                contact,
                callback = { isUpdate ->
                    if (isUpdate) {
                        callback()
                    }
                }
            )
        }
    }

    fun deleteContact(contact: Contact, callback: (suscess: Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            ContactsHelper(context).deleteContact(
                contact,
                callback = { isSuscess ->
                    callback(isSuscess)
                }
            )
        }
    }


    fun addToBlockList(contact: Contact?, callback: (StatusBlockSpam) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (contact == null) {
                callback(StatusBlockSpam.ERROR)
                return@launch
            } else {

                val phoneData = contact.phoneNumbers.firstOrNull()
                val name = contact.getNameToDisplay()
                val phonePhoto = contact.photoUri

                if (phoneData != null && phoneData.value.isNotEmpty()) {
                    if (phoneNumberRepository.checkNumberBlockExist(phoneData.value)){
                        callback(StatusBlockSpam.EXIST)
                        return@launch
                    }else{
                        phoneNumberRepository.addBlockedNumber(phoneData.value, name, phonePhoto)
                        callback(StatusBlockSpam.SUCCESS)
                    }
                } else {
                    callback(StatusBlockSpam.ERROR)
                }
            }
        }
    }



    fun addToSpamList(contact: Contact?, callback: (StatusBlockSpam) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (contact == null) {
                callback(StatusBlockSpam.ERROR)
                return@launch
            } else {

                val phoneData = contact.phoneNumbers.firstOrNull()
                val name = contact.getNameToDisplay()
                val phonePhoto = contact.photoUri
                if (phoneData != null && phoneData.value.isNotEmpty()) {
                    if (phoneNumberRepository.checkNumberSpamExist(phoneData.value)){
                        callback(StatusBlockSpam.EXIST)
                        return@launch
                    }else{
                        phoneNumberRepository.addSpamNumber(phoneData.value, name, phonePhoto)
                        callback(StatusBlockSpam.SUCCESS)
                    }
                } else {
                    callback(StatusBlockSpam.ERROR)
                }
            }
        }
    }

    fun addToBlockListWithRecentCall(contact: RecentCall?, callback: (StatusBlockSpam) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (contact == null) {
                callback(StatusBlockSpam.ERROR)
                return@launch
            } else {
                val phoneData = contact.phoneNumber
                val name = contact.name
                val phonePhoto = contact.photoUri
                if (phoneData.isNotEmpty()) {
                    if (phoneNumberRepository.checkNumberBlockExist(phoneData)){
                        callback(StatusBlockSpam.EXIST)
                        return@launch
                    }else{
                        phoneNumberRepository.addBlockedNumber(phoneData, name, phonePhoto)
                        callback(StatusBlockSpam.SUCCESS)
                    }
                } else {
                    callback(StatusBlockSpam.ERROR)
                }
            }


        }
    }

    fun addToSpamListWithRecentCall(contact: RecentCall?, callback: (StatusBlockSpam) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (contact == null) {
                callback(StatusBlockSpam.ERROR)
                return@launch
            } else {
                val phoneData = contact.phoneNumber
                val name = contact.name
                val phonePhoto = contact.photoUri
                if (phoneNumberRepository.checkNumberSpamExist(phoneData)){
                    callback(StatusBlockSpam.EXIST)
                    return@launch
                }else{
                    phoneNumberRepository.addSpamNumber(phoneData, name, phonePhoto)
                    callback(StatusBlockSpam.SUCCESS)
                }
            }
        }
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


    fun verifyPhoneNumber(phoneNumber: String): MutableLiveData<Resource<NumberInfoResponse>> {
        val numberInfoResponse = MutableLiveData<Resource<NumberInfoResponse>>()
        numberInfoResponse.postValue(Resource.loading())
        viewModelScope.launch {
            val phoneNumberUtil = PhoneNumberUtil.getInstance()
            val number = phoneNumberUtil.parse(phoneNumber, Locale.getDefault().country)
            val request = SearchNumberInfoRequest(phoneNumberUtil.getRegionCodeForNumber(number), phoneNumber)
            numberInfoResponse.postValue(contactRepository.getContactNameByPhoneNumber(request))
        }
        return numberInfoResponse
    }


    fun saveVerifiedNumber(phoneNumber: String, firstName: String, lastName: String) {
        val phoneNumberEntity = PhoneNumberEntity().apply {
            this.phoneNumber = phoneNumber
            this.firstName = firstName
            this.lastName = lastName
            this.isVerified = true
        }


    }
    fun checkNumberSpamExist(phoneNumber: String) {
        scope.launch {
            isInSpamList.postValue(phoneNumberRepository.checkNumberSpamExist(phoneNumber))
        }
    }
}