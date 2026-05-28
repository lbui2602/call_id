package com.callerid.call.blocker.security.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.callerid.call.blocker.security.models.message.MessageAttachment

@Dao
interface MessageAttachmentsDao {
    @Query("SELECT * FROM message_attachments")
    fun getAll(): List<MessageAttachment>
}
