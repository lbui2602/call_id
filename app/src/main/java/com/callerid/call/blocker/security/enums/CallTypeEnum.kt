package com.callerid.call.blocker.security.enums

import android.content.Context
import com.callerid.call.blocker.security.R

enum class CallTypeEnum {
    INCOMING_TYPE, OUTGOING_TYPE, MISSED_TYPE, REJECTED_TYPE, BLOCKED_TYPE, ANSWERED_EXTERNALLY_TYPE, UNKNOWN_TYPE;

    fun getText(context: Context): String {
        return when (this) {
            INCOMING_TYPE -> context.getString(R.string.incoming_calls)
            OUTGOING_TYPE -> context.getString(R.string.outgoing_calls)
            MISSED_TYPE ->  context.getString(R.string.missed_calls)
            REJECTED_TYPE ->  context.getString(R.string.reject_call)
            BLOCKED_TYPE -> context.getString(R.string.block_calls)
            ANSWERED_EXTERNALLY_TYPE -> context.getString(R.string.txt_answered_externally)
            else -> context.getString(R.string.txt_unknown)
        }
    }

    fun getDrawable(): Int {
        return when (this) {
            INCOMING_TYPE -> R.drawable.ic_incoming_call_vector
            OUTGOING_TYPE -> R.drawable.ic_outgoing_call_vector
            MISSED_TYPE -> R.drawable.ic_missed_call_vector
            else -> R.drawable.ic_incoming_call_vector
        }
    }
}