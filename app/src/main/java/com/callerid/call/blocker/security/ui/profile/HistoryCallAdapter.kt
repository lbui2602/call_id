package com.callerid.call.blocker.security.ui.profile

import android.app.Activity
import android.graphics.drawable.Drawable
import android.provider.CallLog.Calls
import android.text.SpannableString
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.ItemHistoryCallBinding
import com.callerid.call.blocker.security.models.RecentCall
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.formatDateOrTime
import com.simplemobiletools.commons.extensions.getColoredDrawableWithColor
import com.simplemobiletools.commons.extensions.getFormattedDuration
import com.simplemobiletools.commons.extensions.getProperPrimaryColor
import com.simplemobiletools.commons.extensions.getProperTextColor
import com.simplemobiletools.commons.extensions.getTextSize
import com.simplemobiletools.commons.extensions.highlightTextPart
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import dagger.hilt.android.scopes.ActivityScoped

@ActivityScoped
class HistoryCallAdapter(
    val activity: Activity,
) : Adapter<HistoryCallAdapter.HistoryCallViewHolder>() {

    val recentCalls: MutableList<RecentCall> = mutableListOf()

    private var textToHighlight = ""
    private lateinit var outgoingCallIcon: Drawable
    private lateinit var incomingCallIcon: Drawable
    private lateinit var incomingMissedCallIcon: Drawable

    init {
        initDrawables()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryCallViewHolder {
        return HistoryCallViewHolder(ItemHistoryCallBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = recentCalls.size

    override fun onBindViewHolder(holder: HistoryCallViewHolder, position: Int) {
        holder.bindData(recentCalls[position])
    }

    fun setData(data: List<RecentCall>) {
        recentCalls.clear()
        recentCalls.addAll(data)
        notifyDataSetChanged()
    }


    fun initDrawables() {
        outgoingCallIcon = ContextCompat.getDrawable(activity, R.drawable.ic_outgoing_call_vector)!!
        incomingCallIcon = ContextCompat.getDrawable(activity, R.drawable.ic_incoming_call_vector)!!

        incomingMissedCallIcon =
            activity.resources.getColoredDrawableWithColor(
                R.drawable.ic_missed_call_vector,
                activity.resources.getColor(com.simplemobiletools.commons.R.color.md_red)
            )
    }

    inner class HistoryCallViewHolder(val binding: ItemHistoryCallBinding) : ViewHolder(binding.root) {

        fun bindData(call: RecentCall) {
            binding.apply {
                val currentFontSize = activity.getTextSize()
                val name = call.name
                var nameToShow = SpannableString(name)
                if (call.specificType.isNotEmpty()) {
                    nameToShow = SpannableString("${name} - ${call.specificType}")


                }

                if (call.neighbourIDs.isNotEmpty()) {
                    nameToShow = SpannableString("$nameToShow (${call.neighbourIDs.size + 1})")
                }

                if (textToHighlight.isNotEmpty() && nameToShow.contains(textToHighlight, true)) {
                    nameToShow =
                        SpannableString(
                            nameToShow.toString().highlightTextPart(textToHighlight, activity.getProperPrimaryColor())
                        )
                }

                tvDisplayName.apply {
                    text = nameToShow
                    setTextColor(activity.getProperTextColor())
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, activity.getTextSize())
                }
                val drawable = when (call.type) {
                    Calls.OUTGOING_TYPE -> outgoingCallIcon
                    Calls.MISSED_TYPE -> incomingMissedCallIcon
                    else -> incomingCallIcon
                }
                tvTime.apply {
                    text = call.startTS.formatDateOrTime(
                        context,
                        hideTimeAtOtherDays = false,
                        showYearEvenIfCurrent = false
                    )
//                    setTextColor(if (call.type == Calls.MISSED_TYPE) resources.getColor(com.simplemobiletools.commons.R.color.md_red) else activity.getProperTextColor())
////                    setTextSize(TypedValue.COMPLEX_UNIT_PX, currentFontSize * 0.8f)
                }
                ivRecentCall.setImageDrawable(drawable)
                tvDurationCall.apply {
                    text = call.duration.getFormattedDuration()
//                    setTextColor(activity.getProperTextColor())
                    beVisibleIf(call.type != Calls.MISSED_TYPE && call.type != Calls.REJECTED_TYPE && call.duration > 0)
//                    setTextSize(TypedValue.COMPLEX_UNIT_PX, currentFontSize * 0.8f)
                }
                lineDurationCall.apply {
                    beVisibleIf(call.type != Calls.MISSED_TYPE && call.type != Calls.REJECTED_TYPE && call.duration > 0)
                }
                SimpleContactsHelper(root.context).loadContactImage(call.photoUri, ivRecentImage, call.name)
            }

        }


    }


}