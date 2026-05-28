package com.callerid.call.blocker.security.di

import android.content.Context
import androidx.room.Room
import com.callerid.call.blocker.security.database.AppDatabase
import com.callerid.call.blocker.security.database.dao.AttachmentsDao
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessageAttachmentsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.database.dao.PhoneNumberDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "CallerID"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun providePhoneNumberDao(appDatabase: AppDatabase): PhoneNumberDao {
        return appDatabase.phoneNumberDao()
    }

    @Provides
    @Singleton
    fun provideAttachmentsDao(appDatabase: AppDatabase): AttachmentsDao {
        return appDatabase.attachmentsDao()
    }

    @Provides
    @Singleton
    fun provideConversationDao(appDatabase: AppDatabase): ConversationsDao {
        return appDatabase.conversationsDao()
    }

    @Provides
    @Singleton
    fun provideMessageAttachmentsDao(appDatabase: AppDatabase): MessageAttachmentsDao {
        return appDatabase.messageAttachmentsDao()
    }

    @Provides
    @Singleton
    fun provideMessagesDao(appDatabase: AppDatabase): MessagesDao {
        return appDatabase.messagesDao()
    }
}