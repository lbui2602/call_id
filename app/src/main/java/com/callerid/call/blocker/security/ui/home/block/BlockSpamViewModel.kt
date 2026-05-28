package com.callerid.call.blocker.security.ui.home.block

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.callerid.call.blocker.security.base.BaseViewModel
import com.callerid.call.blocker.security.database.data.BlockedNumberEntity
import com.callerid.call.blocker.security.database.data.SpamNumberEntity
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.repository.ContactRepository
import com.callerid.call.blocker.security.ultil.StatusBlockSpam
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class BlockSpamViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val phoneNumberRepository: PhoneNumberRepository,
    val contactRepository: ContactRepository
) : BaseViewModel() {
    val spamList: MutableLiveData<List<SpamNumberEntity>> = MutableLiveData()
    val blockList: MutableLiveData<List<BlockedNumberEntity>> = MutableLiveData()

    private var allSpamCalls = mutableListOf<SpamNumberEntity>()
    private var allBlockCalls = mutableListOf<BlockedNumberEntity>()


    fun getListSpam() {
        viewModelScope.launch {
            phoneNumberRepository.getSpamNumbers().apply {
                if (this.isNotEmpty()) {
                    allSpamCalls.clear()
                    allSpamCalls.addAll(this)
                    spamList.postValue(allSpamCalls)
                    Log.d("TAG", "getListSpam: ${this.size}")
                }
            }
        }
    }

    fun getListBlock() {
        viewModelScope.launch {
            phoneNumberRepository.getBlockedNumbers().apply {
                if (this.isNotEmpty()) {
                    allBlockCalls.clear()
                    allBlockCalls.addAll(this)
                    blockList.postValue(allBlockCalls)
                    Log.d("TAG", "getListBlock: ${this.size}")
                }
            }
        }
    }

    fun addToBlockList(phoneData: String, name: String, phonePhoto: String, callback: (StatusBlockSpam) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (phoneData.isNotEmpty()) {
                if ( phoneNumberRepository.checkNumberBlockExist(phoneData)){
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

    fun addToSpamList(phoneData: String, name: String, phonePhoto: String, callback: (StatusBlockSpam) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (phoneData.isNotEmpty()) {
                if (phoneNumberRepository.checkNumberSpamExist(phoneData)){
                    callback(StatusBlockSpam.EXIST)
                    return@launch
                }else{
                    phoneNumberRepository.addSpamNumber(phoneData, name, phonePhoto)
                    callback(StatusBlockSpam.SUCCESS)
                }
            } else {
                callback(StatusBlockSpam.ERROR)
            }
        }
    }

    fun checkNumberBlockExist(phoneNumber: String, callback: (Boolean?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val findingData = allBlockCalls.find { phoneNumber == it.phoneNumber }
            callback(findingData == null)
        }
    }

    fun findingDataBlockNumber(phoneNumber: String, callback: (BlockedNumberEntity?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val findingData = allBlockCalls.find { phoneNumber == it.phoneNumber }
            callback(findingData)
        }
    }

    fun findingDataSpamNumber(phoneNumber: String, callback: (SpamNumberEntity?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val findingData = allSpamCalls.find { phoneNumber == it.phoneNumber }
            callback(findingData)
        }
    }

    fun deleteBlockContact(phoneData: BlockedNumberEntity?, callback: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (phoneData != null && phoneData.phoneNumber.isNotEmpty()) {
                if (phoneNumberRepository.removeBlockedNumber(phoneData.phoneNumber)) {
                    allBlockCalls.remove(phoneData)
                    blockList.postValue(allBlockCalls)
                    callback(true)
                } else {
                    callback(false)
                }
            } else {
                callback(false)
            }
        }
    }

    fun deleteSpamContact(phoneData: SpamNumberEntity?, callback: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (phoneData != null && phoneData.phoneNumber.isNotEmpty()) {
                if (phoneNumberRepository.removeSpamNumber(phoneData.phoneNumber)) {
                    allSpamCalls.remove(phoneData)
                    spamList.postValue(allSpamCalls)
                    callback(true)
                } else {
                    callback(false)
                }
//                val newList = allSpamCalls.filter { it.phoneNumber != phoneData.phoneNumber }
//                val newList = allSpamCalls.remove(phoneData)
//                allSpamCalls.clear()
//                allSpamCalls.addAll(newList)

            } else {
                callback(false)
            }
        }
    }
}