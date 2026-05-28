package com.callerid.call.blocker.security.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteException
import android.provider.Telephony.Mms
import android.provider.Telephony.Sms
import android.provider.Telephony.Threads
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.extensions.config
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class MessageRepositoryImpl @Inject constructor(
    @ApplicationContext val context: Context,
    private val messageDao: MessagesDao,
    private val conversationsDao: ConversationsDao
) : MessageRepository {
    override fun deleteConversation(threadId: Long) {
        var uri = Sms.CONTENT_URI
        val selection = "${Sms.THREAD_ID} = ?"
        val selectionArgs = arrayOf(threadId.toString())
        try {
            context.contentResolver.delete(uri, selection, selectionArgs)
        } catch (e: Exception) {

        }

        uri = Mms.CONTENT_URI
        try {
            context.contentResolver.delete(uri, selection, selectionArgs)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        conversationsDao.deleteThreadId(threadId)
        messageDao.deleteThreadMessages(threadId)
    }

    override fun updateConversationArchivedStatus(threadId: Long, archived: Boolean) {
        val uri = Threads.CONTENT_URI
        val values = ContentValues().apply {
            put(Threads.ARCHIVED, archived)
        }
        val selection = "${Threads._ID} = ?"
        val selectionArgs = arrayOf(threadId.toString())
        try {
            context.contentResolver.update(uri, values, selection, selectionArgs)
        } catch (sqliteException: SQLiteException) {
            if (sqliteException.message?.contains("no such column: archived") == true && context.config.isArchiveAvailable) {
                context.config.isArchiveAvailable = false
                return
            } else {
                throw sqliteException
            }
        }
        if (archived) {
            conversationsDao.moveToArchive(threadId)
        } else {
            conversationsDao.unarchive(threadId)
        }
    }

    override fun markThreadMessagesUnread(threadId: Long) {
        arrayOf(Sms.CONTENT_URI, Mms.CONTENT_URI).forEach { uri ->
            val contentValues = ContentValues().apply {
                put(Sms.READ, 0)
                put(Sms.SEEN, 0)
            }
            val selection = "${Sms.THREAD_ID} = ?"
            val selectionArgs = arrayOf(threadId.toString())
            context.contentResolver.update(uri, contentValues, selection, selectionArgs)
        }
    }

    override fun markThreadMessagesRead(threadId: Long) {
        arrayOf(Sms.CONTENT_URI, Mms.CONTENT_URI).forEach { uri ->
            val contentValues = ContentValues().apply {
                put(Sms.READ, 1)
                put(Sms.SEEN, 1)
            }
            val selection = "${Sms.THREAD_ID} = ?"
            val selectionArgs = arrayOf(threadId.toString())
            context.contentResolver.update(uri, contentValues, selection, selectionArgs)
        }
        messageDao.markThreadRead(threadId)
    }
}