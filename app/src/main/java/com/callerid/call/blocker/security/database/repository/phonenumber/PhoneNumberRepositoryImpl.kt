package com.callerid.call.blocker.security.database.repository.phonenumber

import com.callerid.call.blocker.security.database.dao.PhoneNumberDao
import com.callerid.call.blocker.security.database.data.BlockedNumberEntity
import com.callerid.call.blocker.security.database.data.SpamNumberEntity
import com.callerid.call.blocker.security.database.data.VerifiedNumberEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PhoneNumberRepositoryImpl @Inject constructor(
    private val phoneNumberDao: PhoneNumberDao
) : PhoneNumberRepository {
    override suspend fun addBlockedNumber(phoneNumber: String, name: String, photoUri: String) {
        phoneNumberDao.insertBlockedNumber(BlockedNumberEntity(phoneNumber = phoneNumber, name = name, phonePhotoUri = photoUri))
    }

    override suspend fun addSpamNumber(phoneNumber: String, name: String, photoUri: String) {
        phoneNumberDao.insertSpamNumber(SpamNumberEntity(phoneNumber = phoneNumber, name = name, phonePhotoUri = photoUri))
    }

    override suspend fun removeBlockedNumber(phoneNumber: String) : Boolean {
        return  phoneNumberDao.deleteBlockPhoneNumber(phoneNumber) > 0
    }

    override suspend fun removeSpamNumber(phoneNumber: String) :Boolean {
        return  phoneNumberDao.deleteSpamPhoneNumber(phoneNumber) > 0
    }

    override suspend fun getBlockedNumbers(): List<BlockedNumberEntity> {
        return phoneNumberDao.getBlockedNumbers()
    }

    override suspend fun getSpamNumbers(): List<SpamNumberEntity> {
        return phoneNumberDao.getSpamNumbers()
    }

    override suspend fun addVerifiedNumber(verifiedNumber: VerifiedNumberEntity) {
        phoneNumberDao.insertVerifiedNumber(verifiedNumber)
    }

    override suspend fun getVerifiedNumbers(): List<VerifiedNumberEntity> {
        return phoneNumberDao.getVerifiedNumbers()
    }

    override suspend fun checkNumberBlockExist(phoneNumber: String): Boolean {
        val blockedNumbers = phoneNumberDao.getBlockedNumbers()
        return blockedNumbers.any { it.phoneNumber == phoneNumber }
    }

    override suspend fun checkNumberSpamExist(phoneNumber: String): Boolean {
        val blockedNumbers = phoneNumberDao.getSpamNumbers()
        return blockedNumbers.any { it.phoneNumber == phoneNumber }

    }

}