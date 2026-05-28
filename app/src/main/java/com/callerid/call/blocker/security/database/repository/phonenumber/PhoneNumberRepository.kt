package com.callerid.call.blocker.security.database.repository.phonenumber

import com.callerid.call.blocker.security.database.data.BlockedNumberEntity
import com.callerid.call.blocker.security.database.data.SpamNumberEntity
import com.callerid.call.blocker.security.database.data.VerifiedNumberEntity

interface PhoneNumberRepository {
    suspend fun addBlockedNumber(phoneNumber: String, name: String, photoUri: String)
    suspend fun addSpamNumber(phoneNumber: String, name: String, photoUri: String)
    suspend fun removeBlockedNumber(phoneNumber: String):Boolean
    suspend fun removeSpamNumber(phoneNumber: String) :Boolean
    suspend fun getBlockedNumbers(): List<BlockedNumberEntity>
    suspend fun getSpamNumbers(): List<SpamNumberEntity>
    suspend fun addVerifiedNumber(verifiedNumber: VerifiedNumberEntity)
    suspend fun getVerifiedNumbers(): List<VerifiedNumberEntity>
    suspend fun checkNumberBlockExist(phoneNumber: String): Boolean
    suspend fun checkNumberSpamExist(phoneNumber: String): Boolean


}