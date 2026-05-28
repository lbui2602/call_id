package com.callerid.call.blocker.security.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.callerid.call.blocker.security.database.dao.AttachmentsDao
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessageAttachmentsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.database.dao.PhoneNumberDao
import com.callerid.call.blocker.security.database.data.BlockedNumberEntity
import com.callerid.call.blocker.security.database.data.PhoneNumberEntity
import com.callerid.call.blocker.security.database.data.SpamNumberEntity
import com.callerid.call.blocker.security.database.data.VerifiedNumberEntity
import com.callerid.call.blocker.security.helpers.Converters
import com.callerid.call.blocker.security.models.message.Attachment
import com.callerid.call.blocker.security.models.message.Conversation
import com.callerid.call.blocker.security.models.message.Message
import com.callerid.call.blocker.security.models.message.MessageAttachment
import com.callerid.call.blocker.security.models.message.RecycleBinMessage

@Database(
    entities = [
        PhoneNumberEntity::class,
        Conversation::class,
        Attachment::class,
        MessageAttachment::class,
        Message::class,
        RecycleBinMessage::class,
        BlockedNumberEntity::class,
        SpamNumberEntity::class,
        VerifiedNumberEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun phoneNumberDao(): PhoneNumberDao
    abstract fun conversationsDao(): ConversationsDao

    abstract fun attachmentsDao(): AttachmentsDao

    abstract fun messageAttachmentsDao(): MessageAttachmentsDao

    abstract fun messagesDao(): MessagesDao
}