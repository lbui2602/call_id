package com.callerid.call.blocker.security.di

import com.callerid.call.blocker.security.repository.ContactRepository
import com.callerid.call.blocker.security.repository.ContactRepositoryImpl
import com.callerid.call.blocker.security.repository.MessageRepository
import com.callerid.call.blocker.security.repository.MessageRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindContactRepository(contactRepositoryImpl: ContactRepositoryImpl): ContactRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(messageRepositoryImpl: MessageRepositoryImpl): MessageRepository

}