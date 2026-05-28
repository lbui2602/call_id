package com.callerid.call.blocker.security.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.callerid.call.blocker.security.database.data.BlockedNumberEntity
import com.callerid.call.blocker.security.database.data.PhoneNumberEntity
import com.callerid.call.blocker.security.database.data.SpamNumberEntity
import com.callerid.call.blocker.security.database.data.VerifiedNumberEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhoneNumberDao {
    @Query("SELECT * FROM PhoneNumberEntity")
    suspend fun getAllPhoneNumber(): List<PhoneNumberEntity>

//    @Query("SELECT * FROM PhoneNumberEntity WHERE phoneNumber = :phoneNumber")
//    suspend fun findPhoneNumber(phoneNumber: String): PhoneNumberEntity?


    @Query("DELETE FROM BlockedNumberEntity WHERE phoneNumber = :phoneNumber")
    suspend fun deleteBlockPhoneNumber(phoneNumber: String) : Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoneNumber(phoneNumber: PhoneNumberEntity)

    @Delete
    suspend fun deleteTask(phoneNumber: PhoneNumberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedNumber(phoneNumber: BlockedNumberEntity)

//    @Query("SELECT * FROM PhoneNumberEntity WHERE phoneNumber = :phoneNumber")
//    suspend fun findBlockPhoneNumber(phoneNumber: String) :PhoneNumberEntity

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpamNumber(phoneNumber: SpamNumberEntity)

//    @Query("SELECT * FROM PhoneNumberEntity WHERE phoneNumber = :phoneNumber")
//    suspend fun findSpamPhoneNumber(phoneNumber: String)

    @Delete
    suspend fun deleteBlockedNumber(phoneNumber: BlockedNumberEntity)

    @Delete
    suspend fun deleteSpamNumber(phoneNumber: SpamNumberEntity)

    @Query("DELETE FROM SpamNumberEntity WHERE phoneNumber = :phoneNumber") 
    suspend fun deleteSpamPhoneNumber(phoneNumber: String) : Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerifiedNumber(phoneNumber: VerifiedNumberEntity)

    @Query("SELECT * FROM VerifiedNumberEntity")
    suspend fun getVerifiedNumbers(): List<VerifiedNumberEntity>

    @Query("SELECT * FROM BlockedNumberEntity")
    suspend fun getBlockedNumbers(): List<BlockedNumberEntity>

    @Query("SELECT * FROM SpamNumberEntity")
    suspend fun getSpamNumbers(): List<SpamNumberEntity>

}