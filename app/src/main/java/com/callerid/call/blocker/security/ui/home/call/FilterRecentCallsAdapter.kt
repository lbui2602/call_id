package com.callerid.call.blocker.security.ui.home.call

import android.graphics.drawable.Drawable
import android.provider.CallLog.Calls
import android.text.SpannableString
import android.util.TypedValue
import android.view.Menu
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.databinding.ItemRecentCallBinding
import com.callerid.call.blocker.security.enums.PhoneNumberVerifiedStatusEnum
import com.callerid.call.blocker.security.extensions.areMultipleSIMsAvailable
import com.callerid.call.blocker.security.extensions.startContactDetailsIntent
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.interfaces.RefreshItemsListener
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.repository.ContactRepository
import com.callerid.call.blocker.security.ultil.isInternetAvailable
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.adapters.MyRecyclerViewAdapter
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.getColoredDrawableWithColor
import com.simplemobiletools.commons.extensions.getFormattedDuration
import com.simplemobiletools.commons.extensions.getProperTextColor
import com.simplemobiletools.commons.extensions.getTextSize
import com.simplemobiletools.commons.extensions.highlightTextPart
import com.simplemobiletools.commons.extensions.launchCallIntent
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.models.contacts.Contact
import com.simplemobiletools.commons.views.MyRecyclerView
import dagger.hilt.android.scopes.FragmentScoped
import javax.inject.Inject

@FragmentScoped
class FilterRecentCallsAdapter @Inject constructor(
    activity: BaseSimpleActivity,
    private var recentCalls: MutableList<RecentCall>,
    recyclerView: MyRecyclerView,
    private val refreshItemsListener: RefreshItemsListener?,
    val onClick: ((contact: Contact) -> Unit)? = null,
    val onClickRecent: ((recentCall: RecentCall) -> Unit)? = null,
    val onVerifyPhoneNumber: ((Int, String) -> Unit)? = null,
    itemClick: (Any, Int) -> Unit,
) : MyRecyclerViewAdapter(activity, recyclerView, itemClick) {

    private lateinit var outgoingCallIcon: Drawable
    private lateinit var incomingCallIcon: Drawable
    private lateinit var incomingMissedCallIcon: Drawable
    var fontSize: Float = activity.getTextSize()
    private val areMultipleSIMsAvailable = activity.areMultipleSIMsAvailable()
    private val redColor = resources.getColor(com.simplemobiletools.commons.R.color.md_red_700)
    private var textToHighlight = ""
    private var durationPadding =
        resources.getDimension(com.simplemobiletools.commons.R.dimen.normal_margin).toInt()

    @Inject
    lateinit var contactRepository: ContactRepository

    @Inject
    lateinit var phoneNumberRepository: PhoneNumberRepository


    init {
        initDrawables()
        setupDragListener(true)
    }

    override fun getActionMenuId() = -1

    override fun prepareActionMode(menu: Menu) {

    }

    override fun actionItemPressed(id: Int) {

    }

    override fun getSelectableItemCount() = recentCalls.size

    override fun getIsItemSelectable(position: Int) = true

    override fun getItemSelectionKey(position: Int) = recentCalls.getOrNull(position)?.id

    override fun getItemKeyPosition(key: Int) = recentCalls.indexOfFirst { it.id == key }

    override fun onActionModeCreated() {}

    override fun onActionModeDestroyed() {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return createViewHolder(ItemRecentCallBinding.inflate(layoutInflater, parent, false).root)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val recentCall = recentCalls[position]
        holder.bindView(
            any = recentCall,
            allowSingleClick = refreshItemsListener != null && !recentCall.isUnknownNumber,
            allowLongClick = refreshItemsListener != null && !recentCall.isUnknownNumber
        ) { itemView, _ ->
            val binding = ItemRecentCallBinding.bind(itemView)
            setupView(binding, position, recentCall)
        }
        bindViewHolder(holder)
    }

    override fun getItemCount() = recentCalls.size

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        if (!activity.isDestroyed && !activity.isFinishing) {
            ItemRecentCallBinding.bind(holder.itemView).apply {
                Glide.with(activity).clear(ivRecentImage)
            }
        }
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

    private fun removeRecents() {
        if (selectedKeys.isEmpty()) {
            return
        }

        val callsToRemove = getSelectedItems()
        val positions = getSelectedItemPositions()
        val idsToRemove = ArrayList<Int>()
        callsToRemove.forEach {
            idsToRemove.add(it.id)
            it.neighbourIDs.mapTo(idsToRemove, { it })
        }

        RecentsHelper(activity).removeRecentCalls(idsToRemove) {
            recentCalls.removeAll(callsToRemove)
            activity.runOnUiThread {
                refreshItemsListener?.refreshItems()
                if (recentCalls.isEmpty()) {
                    finishActMode()
                } else {
                    removeSelectedItems(positions)
                }
            }
        }
    }

    private fun findContactByCall(recentCall: RecentCall): Contact? {
        return activity.cachedContacts.find {
            it.name == recentCall.name && it.doesHavePhoneNumber(
                recentCall.phoneNumber
            )
        }
    }

    private fun launchContactDetailsIntent(contact: Contact?) {
        if (contact != null) {
            activity.startContactDetailsIntent(contact)
        }
    }

    fun updateItems(newItems: List<RecentCall>, highlightText: String = "") {
        if (newItems.hashCode() != recentCalls.hashCode()) {
            recentCalls = newItems.toMutableList()
            textToHighlight = highlightText
            recyclerView.resetItemCount()
            notifyDataSetChanged()
            finishActMode()
        } else if (textToHighlight != highlightText) {
            textToHighlight = highlightText
            notifyDataSetChanged()
        }
    }


    fun getRecentCalls(): List<RecentCall> = recentCalls

    private fun getSelectedItems() =
        recentCalls.filter { selectedKeys.contains(it.id) } as ArrayList<RecentCall>

    private fun getSelectedPhoneNumber() = getSelectedItems().firstOrNull()?.phoneNumber

    private fun setupView(binding: ItemRecentCallBinding, position: Int, call: RecentCall) {
        binding.apply {
            val currentFontSize = fontSize
            itemRecentsHolder.isSelected = selectedKeys.contains(call.id)
            progressBar.isVisible = false
            val contact = findContactByCall(call)
            val name = contact?.getNameToDisplay() ?: call.name
            var nameToShow = SpannableString(name)
            if (call.specificType.isNotEmpty()) {
                nameToShow = SpannableString("${name} - ${call.specificType}")

                // show specific number at "Show call details" dialog too
                if (refreshItemsListener == null) {
                    nameToShow =
                        SpannableString("${name} - ${call.specificType}, ${call.specificNumber}")
                }
            }

            if (call.neighbourIDs.isNotEmpty()) {
                nameToShow = SpannableString("$nameToShow (${call.neighbourIDs.size + 1})")
            }

            if (textToHighlight.isNotEmpty() && nameToShow.contains(textToHighlight, true)) {
                nameToShow =
                    SpannableString(
                        nameToShow.toString().highlightTextPart(textToHighlight, properPrimaryColor)
                    )
            }

            tvDisplayName.apply {
                text = nameToShow
                setTextColor(textColor)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, currentFontSize)
            }

//            tvTime.apply {
//                text = call.startTS.formatDateOrTime2(
//                    context,
//                    showYearEvenIfCurrent = false,
//                    showDate = true
//                )
//                setTextColor(if (call.type == Calls.MISSED_TYPE) resources.getColor(com.simplemobiletools.commons.R.color.md_red) else activity.getProperTextColor())
//            }

            tvDurationCall.apply {
                text = call.duration.getFormattedDuration()
                setTextColor(activity.getProperTextColor())
                beVisibleIf(call.type != Calls.MISSED_TYPE && call.type != Calls.REJECTED_TYPE && call.duration > 0)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, currentFontSize * 0.8f)
            }

            lineDurationCall.apply {
                beVisibleIf(call.type != Calls.MISSED_TYPE && call.type != Calls.REJECTED_TYPE && call.duration > 0)
            }
//            progressBar.isVisible = call.verifyStatus != PhoneNumberVerifiedStatusEnum.VERIFIED
            ivChecked.isVisible = call.isVerified
            tvDisplayStatus.isVisible = call.isVerified

            if (call.name.startsWith("0")) {
                SimpleContactsHelper(root.context).loadContactImage(
                    call.photoUri, ivRecentImage, call.name,
                    ContextCompat.getDrawable(activity, R.drawable.ic_no_user_name_avatar)
                )
            } else {
                SimpleContactsHelper(root.context).loadContactImage(
                    call.photoUri,
                    ivRecentImage,
                    call.name
                )
            }


            val drawable = when (call.type) {
                Calls.OUTGOING_TYPE -> outgoingCallIcon
                Calls.MISSED_TYPE -> incomingMissedCallIcon
                else -> incomingCallIcon
            }

            ivRecentCall.setImageDrawable(drawable)
            btnCall.setOnClickListener {
                activity.launchCallIntent(call.phoneNumber)
            }
            if (call.verifyStatus != PhoneNumberVerifiedStatusEnum.VERIFIED && activity.isInternetAvailable()) {
                onVerifyPhoneNumber?.invoke(position, call.phoneNumber)
            }

//            itemRecentsHolder.setOnSafeClick {
//                if (contact != null) {
//                    onClick?.let { it1 -> it1(contact) }
//                } else {
//                    onClickRecent?.let { it1 -> it1(call) }
//                }
//            }
        }
    }


    private fun executeItemMenuOperation(callId: Int, callback: () -> Unit) {
        selectedKeys.add(callId)
        callback()
        selectedKeys.remove(callId)
    }
}
