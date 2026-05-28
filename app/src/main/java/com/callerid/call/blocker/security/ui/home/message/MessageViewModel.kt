package com.callerid.call.blocker.security.ui.home.message

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.callerid.call.blocker.security.base.BaseViewModel
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.getConversations
import com.callerid.call.blocker.security.extensions.getMessages
import com.callerid.call.blocker.security.models.message.Conversation
import com.callerid.call.blocker.security.models.message.Message
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val conversationsDao: ConversationsDao,
    val messagesDao: MessagesDao
) : BaseViewModel() {
    val conversations: MutableLiveData<ArrayList<Conversation>> = MutableLiveData()
    val unreadConversation: MutableLiveData<ArrayList<Conversation>> = MutableLiveData()
    fun getCachedConversations() {
        scope.launch {
            val conversations = try {
                conversationsDao.getNonArchived().toMutableList() as ArrayList<Conversation>
            } catch (e: Exception) {
                ArrayList()
            }

            val archived = try {
                conversationsDao.getAllArchived()
            } catch (e: Exception) {
                listOf()
            }

//            updateUnreadCountBadge(conversations)
            setupConversations(conversations, cached = true)
            getNewConversations((conversations + archived).toMutableList() as ArrayList<Conversation>)
            conversations.forEach {
                clearExpiredScheduledMessages(it.threadId)
            }
        }
    }

    private fun setupConversations(conversations: ArrayList<Conversation>, cached: Boolean = false) {
        val sortedConversations = conversations.sortedWith(
            compareByDescending<Conversation> { context.config.pinnedConversations.contains(it.threadId.toString()) }
                .thenByDescending { it.date }
        ).toMutableList() as ArrayList<Conversation>

        this.conversations.postValue(sortedConversations)
    }

    private fun getNewConversations(cachedConversations: ArrayList<Conversation>) {
        val privateCursor = context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ensureBackgroundThread {
            val privateContacts = MyContactsContentProvider.getSimpleContacts(context, privateCursor)
            val conversations = context.getConversations(privateContacts = privateContacts)

            conversations.forEach { clonedConversation ->
                val threadIds = cachedConversations.map { it.threadId }
                if (!threadIds.contains(clonedConversation.threadId)) {
                    conversationsDao.insertOrUpdate(clonedConversation)
                    cachedConversations.add(clonedConversation)
                }
            }

            cachedConversations.forEach { cachedConversation ->
                val threadId = cachedConversation.threadId

                val isTemporaryThread = cachedConversation.isScheduled
                val isConversationDeleted = !conversations.map { it.threadId }.contains(threadId)
                if (isConversationDeleted && !isTemporaryThread) {
                    conversationsDao.deleteThreadId(threadId)
                }

                val newConversation = conversations.find { it.phoneNumber == cachedConversation.phoneNumber }
                if (isTemporaryThread && newConversation != null) {
                    // delete the original temporary thread and move any scheduled messages to the new thread
                    conversationsDao.deleteThreadId(threadId)
                    messagesDao.getScheduledThreadMessages(threadId)
                        .forEach { message ->
                            messagesDao.insertOrUpdate(message.copy(threadId = newConversation.threadId))
                        }
                    insertOrUpdateConversation(newConversation, cachedConversation)
                }
            }

            cachedConversations.forEach { cachedConv ->
                val conv = conversations.find {
                    it.threadId == cachedConv.threadId && !Conversation.areContentsTheSame(cachedConv, it)
                }
                if (conv != null) {
                    val lastModified = maxOf(cachedConv.date, conv.date)
                    val conversation = conv.copy(date = lastModified)
                    insertOrUpdateConversation(conversation)
                }
            }

            val allConversations = conversationsDao.getNonArchived() as ArrayList<Conversation>
            setupConversations(allConversations)

            if (context.config.appRunCount == 1) {
                conversations.map { it.threadId }.forEach { threadId ->
                    val messages = context.getMessages(
                        threadId,
                        getImageResolutions = false,
                        includeScheduledMessages = false,
                        messageDao = messagesDao
                    )
                    messages.chunked(30).forEach { currentMessages ->
                        messagesDao.insertMessages(*currentMessages.toTypedArray())
                    }
                }
            }
        }
    }

    fun insertOrUpdateConversation(
        conversation: Conversation,
        cachedConv: Conversation? = conversationsDao.getConversationWithThreadId(conversation.threadId)
    ) {
        val updatedConv = if (cachedConv != null) {
            val usesCustomTitle = cachedConv.usesCustomTitle
            val title = if (usesCustomTitle) {
                cachedConv.title
            } else {
                conversation.title
            }
            conversation.copy(title = title, usesCustomTitle = usesCustomTitle)
        } else {
            conversation
        }
        conversationsDao.insertOrUpdate(updatedConv)
    }

    fun clearExpiredScheduledMessages(threadId: Long, messagesToDelete: List<Message>? = null) {
        val messages = messagesToDelete ?: messagesDao.getScheduledThreadMessages(threadId)
        val now = System.currentTimeMillis() + 500L

        try {
            messages.filter { it.isScheduled && it.millis() < now }.forEach { msg ->
                messagesDao.delete(msg.id)
            }
            if (messages.filterNot { it.isScheduled && it.millis() < now }.isEmpty()) {
                // delete empty temporary thread
                val conversation = conversationsDao.getConversationWithThreadId(threadId)
                if (conversation != null && conversation.isScheduled) {
                    conversationsDao.deleteThreadId(threadId)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return
        }
    }
}