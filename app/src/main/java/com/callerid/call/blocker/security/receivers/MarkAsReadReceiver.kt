package com.callerid.call.blocker.security.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.extensions.markThreadMessagesRead
import com.callerid.call.blocker.security.helpers.MARK_AS_READ
import com.callerid.call.blocker.security.helpers.THREAD_ID
import com.callerid.call.blocker.security.helpers.refreshMessages
import com.simplemobiletools.commons.extensions.notificationManager
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MarkAsReadReceiver : BroadcastReceiver() {
    @Inject
    lateinit var messagesDao: MessagesDao

    @Inject
    lateinit var conversationsDao: ConversationsDao
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            MARK_AS_READ -> {
                val threadId = intent.getLongExtra(THREAD_ID, 0L)
                context.notificationManager.cancel(threadId.hashCode())
                ensureBackgroundThread {
                    context.markThreadMessagesRead(threadId, messagesDao)
                    conversationsDao.markRead(threadId)
//                    context.updateUnreadCountBadge(context.conversationsDB.getUnreadConversations())
                    refreshMessages()
                }
            }
        }
    }
}
