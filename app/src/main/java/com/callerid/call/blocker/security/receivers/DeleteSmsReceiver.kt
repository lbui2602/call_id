package com.callerid.call.blocker.security.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.extensions.deleteMessage
import com.callerid.call.blocker.security.extensions.updateLastConversationMessage
import com.callerid.call.blocker.security.helpers.IS_MMS
import com.callerid.call.blocker.security.helpers.MESSAGE_ID
import com.callerid.call.blocker.security.helpers.THREAD_ID
import com.callerid.call.blocker.security.helpers.refreshMessages
import com.simplemobiletools.commons.extensions.notificationManager
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DeleteSmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var messagesDao: MessagesDao

    @Inject
    lateinit var conversationsDao: ConversationsDao

    override fun onReceive(context: Context, intent: Intent) {
        val threadId = intent.getLongExtra(THREAD_ID, 0L)
        val messageId = intent.getLongExtra(MESSAGE_ID, 0L)
        val isMms = intent.getBooleanExtra(IS_MMS, false)
        context.notificationManager.cancel(threadId.hashCode())
        ensureBackgroundThread {
            context.deleteMessage(messageId, isMms, messagesDao)
//            context.updateUnreadCountBadge(context.conversationsDB.getUnreadConversations())
            context.updateLastConversationMessage(threadId, conversationsDao)
            refreshMessages()
        }
    }
}
