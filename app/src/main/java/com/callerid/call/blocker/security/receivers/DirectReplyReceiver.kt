package com.callerid.call.blocker.security.receivers

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.core.app.RemoteInput
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.getMessages
import com.callerid.call.blocker.security.extensions.getNotificationBitmap
import com.callerid.call.blocker.security.extensions.markThreadMessagesRead
import com.callerid.call.blocker.security.extensions.notificationHelper
import com.callerid.call.blocker.security.extensions.removeDiacriticsIfNeeded
import com.callerid.call.blocker.security.extensions.subscriptionManagerCompat
import com.callerid.call.blocker.security.extensions.updateLastConversationMessage
import com.callerid.call.blocker.security.helpers.REPLY
import com.callerid.call.blocker.security.helpers.THREAD_ID
import com.callerid.call.blocker.security.helpers.THREAD_NUMBER
import com.callerid.call.blocker.security.messaging.sendMessageCompat
import com.simplemobiletools.commons.extensions.showErrorToast
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DirectReplyReceiver : BroadcastReceiver() {

    @Inject
    lateinit var messagesDao: MessagesDao

    @Inject
    lateinit var conversationsDao: ConversationsDao

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val address = intent.getStringExtra(THREAD_NUMBER)
        val threadId = intent.getLongExtra(THREAD_ID, 0L)
        var body = RemoteInput.getResultsFromIntent(intent)?.getCharSequence(REPLY)?.toString() ?: return

        body = context.removeDiacriticsIfNeeded(body)

        if (address != null) {
            var subscriptionId: Int? = null
            val availableSIMs = context.subscriptionManagerCompat().activeSubscriptionInfoList
            if ((availableSIMs?.size ?: 0) > 1) {
                val currentSIMCardIndex = context.config.getUseSIMIdAtNumber(address)
                val wantedId = availableSIMs?.getOrNull(currentSIMCardIndex)
                if (wantedId != null) {
                    subscriptionId = wantedId.subscriptionId
                }
            }

            ensureBackgroundThread {
                var messageId = 0L
                try {
                    context.sendMessageCompat(body, listOf(address), subscriptionId, emptyList())
                    val message = context.getMessages(
                        threadId,
                        getImageResolutions = false,
                        includeScheduledMessages = false,
                        limit = 1,
                        messageDao = messagesDao
                    ).lastOrNull()
                    if (message != null) {
                        messagesDao.insertOrUpdate(message)
                        messageId = message.id

                        context.updateLastConversationMessage(threadId, conversationsDao)
                    }
                } catch (e: Exception) {
                    context.showErrorToast(e)
                }

                val photoUri = SimpleContactsHelper(context).getPhotoUriFromPhoneNumber(address)
                val bitmap = context.getNotificationBitmap(photoUri)
                Handler(Looper.getMainLooper()).post {
                    context.notificationHelper.showMessageNotification(
                        messageId,
                        address,
                        body,
                        threadId,
                        bitmap,
                        sender = null,
                        alertOnlyOnce = true
                    )
                }

                context.markThreadMessagesRead(threadId, messagesDao)
                conversationsDao.markRead(threadId)
            }
        }
    }
}
