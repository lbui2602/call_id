package com.callerid.call.blocker.security.database

import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class DatabaseRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPhoneNumberRepository(phoneNumberRepositoryImpl: PhoneNumberRepositoryImpl): PhoneNumberRepository
}