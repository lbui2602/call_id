package com.callerid.call.blocker.security.ultil.popup

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.core.view.isVisible
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import androidx.core.graphics.drawable.toDrawable


object PopupUtil {
    @SuppressLint("MissingInflatedId")
    fun popupMoreHome(
        context: Context,
        actionOutgoingCall: (() -> Unit)? = null,
        actionMissed: (() -> Unit)? = null,
        actionIncoming: (() -> Unit)? = null,
        actionSpam: (() -> Unit)? = null,
        actionBlock: (() -> Unit)? = null,
        actionClearAll: (() -> Unit)? = null,
        actionDismiss: (() -> Unit)? = null,
        popup: (PopupWindow) -> Unit,
    ) {
        val inflater =
            context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val popupView = inflater.inflate(R.layout.popup_action_file, null)

        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        popup.invoke(popupWindow)

        val llOutgoing = popupView.findViewById<ViewGroup>(R.id.llPopupActionOutgoing)
        val llMissed = popupView.findViewById<ViewGroup>(R.id.llPopupActionMissed)
        val llIncoming = popupView.findViewById<ViewGroup>(R.id.llPopupActionIncoming)
        val llSpam = popupView.findViewById<ViewGroup>(R.id.llPopupActionSpam)
        val llBlock = popupView.findViewById<ViewGroup>(R.id.llPopupActionBlock)
        val llClear = popupView.findViewById<ViewGroup>(R.id.llPopupActionClearAll)


        llOutgoing.setOnSafeClick {
            actionOutgoingCall?.invoke()
            popupWindow.dismiss()
        }

        llMissed.setOnSafeClick {
            actionMissed?.invoke()
            popupWindow.dismiss()
        }

        llIncoming.setOnSafeClick {
            actionIncoming?.invoke()
            popupWindow.dismiss()
        }

        llSpam.setOnSafeClick {
            actionSpam?.invoke()
            popupWindow.dismiss()
        }

        llBlock.setOnSafeClick {
            actionBlock?.invoke()
            popupWindow.dismiss()
        }

        llClear.setOnSafeClick {
            actionClearAll?.invoke()
            popupWindow.dismiss()
        }


        popupWindow.setOnDismissListener {
            actionDismiss?.invoke()
        }
    }


    @SuppressLint("MissingInflatedId")
    fun popupMoreProfile(
        context: Context,
        isNewContact: Boolean,
        actionCopyNumber: (() -> Unit)? = null,
        actionShare: (() -> Unit)? = null,
        actionAddToContact: (() -> Unit)? = null,
        popup: (PopupWindow) -> Unit,
    ) {
        val inflater =
            context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val popupView = inflater.inflate(R.layout.popup_action_profile, null)

        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        popup.invoke(popupWindow)

        val llCopyNumber = popupView.findViewById<ViewGroup>(R.id.llPopupActionCopyNumber)
        val llShare = popupView.findViewById<ViewGroup>(R.id.llPopupActionShare)
        val llAddToContact = popupView.findViewById<ViewGroup>(R.id.llPopupActionAddToContact)

        llAddToContact.isVisible = isNewContact


        llCopyNumber.setOnSafeClick {
            actionCopyNumber?.invoke()
            popupWindow.dismiss()
        }

        llShare.setOnSafeClick {
            actionShare?.invoke()
            popupWindow.dismiss()
        }

        llAddToContact.setOnSafeClick {
            actionAddToContact?.invoke()
            popupWindow.dismiss()
        }

        popupWindow.setOnDismissListener {
        }
    }


    @SuppressLint("MissingInflatedId")
    fun popupMoreHistory(
        context: Context,
        actionOutgoingCall: (() -> Unit)? = null,
        actionMissed: (() -> Unit)? = null,
        actionIncoming: (() -> Unit)? = null,
        actionClearAll: (() -> Unit)? = null,
        popup: (PopupWindow) -> Unit,
    ) {
        val inflater =
            context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val popupView = inflater.inflate(R.layout.popup_action_history, null)

        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        popup.invoke(popupWindow)

        val llOutgoing = popupView.findViewById<ViewGroup>(R.id.llPopupActionOutgoing)
        val llMissed = popupView.findViewById<ViewGroup>(R.id.llPopupActionMissed)
        val llIncoming = popupView.findViewById<ViewGroup>(R.id.llPopupActionIncoming)
        val llClear = popupView.findViewById<ViewGroup>(R.id.llPopupActionClearAll)


        llOutgoing.setOnSafeClick {
            actionOutgoingCall?.invoke()
            popupWindow.dismiss()
        }

        llMissed.setOnSafeClick {
            actionMissed?.invoke()
            popupWindow.dismiss()
        }

        llIncoming.setOnSafeClick {
            actionIncoming?.invoke()
            popupWindow.dismiss()
        }


        llClear.setOnSafeClick {
            actionClearAll?.invoke()
            popupWindow.dismiss()
        }


        popupWindow.setOnDismissListener {
        }
    }


}