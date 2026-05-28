package com.callerid.call.blocker.security.helpers

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.CallLog
import android.telecom.Call
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.enums.CallTypeEnum
import com.callerid.call.blocker.security.extensions.isConference
import com.callerid.call.blocker.security.models.CallContact
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.extensions.getPhoneNumberTypeText
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.ensureBackgroundThread

fun getCallContact(context: Context, call: Call?, callback: (CallContact) -> Unit) {
    if (call.isConference()) {
        callback(CallContact(context.getString(R.string.conference), "", "", ""))
        return
    }

    val privateCursor = context.getMyContactsCursor(false, true)
    ensureBackgroundThread {
        val callContact = CallContact("", "", "", "")
        val handle = try {
            call?.details?.handle?.toString()
        } catch (e: NullPointerException) {
            null
        }

        if (handle == null) {
            callback(callContact)
            return@ensureBackgroundThread
        }

        val uri = Uri.decode(handle)
        if (uri.startsWith("tel:")) {
            val number = uri.substringAfter("tel:")
            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    contacts.addAll(privateContacts)
                }

                val contactsWithMultipleNumbers = contacts.filter { it.phoneNumbers.size > 1 }
                val numbersToContactIDMap = HashMap<String, Int>()
                contactsWithMultipleNumbers.forEach { contact ->
                    contact.phoneNumbers.forEach { phoneNumber ->
                        numbersToContactIDMap[phoneNumber.value] = contact.contactId
                        numbersToContactIDMap[phoneNumber.normalizedNumber] = contact.contactId
                    }
                }

                callContact.number = number
                val contact = contacts.firstOrNull { it.doesHavePhoneNumber(number) }
                if (contact != null) {
                    callContact.name = contact.getNameToDisplay()
                    callContact.photoUri = contact.photoUri

                    if (contact.phoneNumbers.size > 1) {
                        val specificPhoneNumber = contact.phoneNumbers.firstOrNull { it.value == number }
                        if (specificPhoneNumber != null) {
                            callContact.numberLabel =
                                context.getPhoneNumberTypeText(specificPhoneNumber.type, specificPhoneNumber.label)
                        }
                    }
                } else {
                    callContact.name = number
                }
                callback(callContact)
            }
        }
    }
}

fun getLastCallType(context: Context): CallTypeEnum {
    var cursor: Cursor? = null
    return try {
        cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            arrayOf(CallLog.Calls.TYPE), // Fetch only the call type
            null,
            null,
            "${CallLog.Calls.DATE} DESC LIMIT 1" // Get the most recent call
        )

        if (cursor != null && cursor.moveToFirst()) {
            val callType = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE))
            when (callType) {
                CallLog.Calls.INCOMING_TYPE -> CallTypeEnum.INCOMING_TYPE
                CallLog.Calls.OUTGOING_TYPE -> CallTypeEnum.OUTGOING_TYPE
                CallLog.Calls.MISSED_TYPE -> CallTypeEnum.MISSED_TYPE
                CallLog.Calls.REJECTED_TYPE -> CallTypeEnum.REJECTED_TYPE
                CallLog.Calls.BLOCKED_TYPE -> CallTypeEnum.BLOCKED_TYPE
                CallLog.Calls.ANSWERED_EXTERNALLY_TYPE -> CallTypeEnum.ANSWERED_EXTERNALLY_TYPE
                else -> CallTypeEnum.UNKNOWN_TYPE
            }
        } else {
            CallTypeEnum.UNKNOWN_TYPE
        }
    } catch (e: Exception) {
        e.printStackTrace()
        CallTypeEnum.UNKNOWN_TYPE
    } finally {
        cursor?.close()
    }
}
