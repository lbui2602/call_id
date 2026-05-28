package com.callerid.call.blocker.security.ui.home.search

import android.provider.CallLog.Calls.INCOMING_TYPE
import android.provider.CallLog.Calls.MISSED_TYPE
import android.provider.CallLog.Calls.OUTGOING_TYPE
import android.provider.CallLog.Calls.REJECTED_TYPE
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.ItemRecentlySearchBinding
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.ui.home.search.RecentSearchAdapter.RecentSearchViewHolder
import com.simplemobiletools.commons.extensions.formatDateOrTime2

class RecentSearchAdapter(val itemClick: (RecentCall) -> Unit) : Adapter<RecentSearchViewHolder>() {
    val recents = mutableListOf<RecentCall>()

    fun setData(data: List<RecentCall>) {
        recents.clear()
        recents.addAll(data)
        notifyItemRangeChanged(0, recents.size)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecentSearchViewHolder {
        val binding = ItemRecentlySearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecentSearchViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: RecentSearchViewHolder,
        position: Int
    ) {
        holder.bindData(recents[position])
    }

    override fun getItemCount(): Int = recents.size

    inner class RecentSearchViewHolder(val binding: ItemRecentlySearchBinding) : ViewHolder(binding.root) {
        fun bindData(recentCall: RecentCall) {
            val textNumber = when (recentCall.type) {
                INCOMING_TYPE -> "Incoming • ${recentCall.phoneNumber}"
                MISSED_TYPE -> "Missed • ${recentCall.phoneNumber}"
                OUTGOING_TYPE -> "Outgoing • ${recentCall.phoneNumber}"
                REJECTED_TYPE -> "Rejected • ${recentCall.phoneNumber}"
                else -> ""
            }
            binding.tvPhoneNumber.text = recentCall.phoneNumber
            val recentTypeDrawable = when (recentCall.type) {
                INCOMING_TYPE -> R.drawable.ic_incoming_call_vector
                MISSED_TYPE -> R.drawable.ic_missed_call_vector
                OUTGOING_TYPE -> R.drawable.ic_outgoing_call_vector
                else -> R.drawable.ic_missed_call_vector
            }
            binding.ivRecentType.setImageDrawable(ContextCompat.getDrawable(binding.root.context, recentTypeDrawable))
            binding.root.setOnClickListener {
                itemClick.invoke(recentCall)
            }
            binding.tvDateTime.apply {
                text = recentCall.startTS.formatDateOrTime2(
                    context,
                    showYearEvenIfCurrent = false
                )
            }
        }
    }
}