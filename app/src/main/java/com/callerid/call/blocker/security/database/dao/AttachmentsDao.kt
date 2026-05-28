package com.callerid.call.blocker.security.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.callerid.call.blocker.security.models.message.Attachment

@Dao
interface AttachmentsDao {
    @Query("SELECT * FROM attachments")
    fun getAll(): List<Attachment>
}
