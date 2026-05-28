package com.callerid.call.blocker.security.repository

interface MessageRepository {
    fun deleteConversation(threadId: Long)
    fun updateConversationArchivedStatus(threadId: Long, archived: Boolean)
    fun markThreadMessagesUnread(threadId: Long)
    fun markThreadMessagesRead(threadId: Long)

}