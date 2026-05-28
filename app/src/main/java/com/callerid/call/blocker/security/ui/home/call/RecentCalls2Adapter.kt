package com.callerid.call.blocker.security.ui.home.call

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.CallLog.Calls
import android.text.SpannableString
import android.text.TextUtils
import android.text.format.DateUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.databinding.ItemAdsSmallHomeBinding
import com.callerid.call.blocker.security.databinding.ItemRecentCallBinding
import com.callerid.call.blocker.security.dialog.ConfirmDialog
import com.callerid.call.blocker.security.dialog.ShowGroupedCallsDialog
import com.callerid.call.blocker.security.enums.PhoneNumberVerifiedStatusEnum
import com.callerid.call.blocker.security.extensions.areMultipleSIMsAvailable
import com.callerid.call.blocker.security.extensions.startContactDetailsIntent
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.interfaces.RefreshItemsListener
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.repository.ContactRepository
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.isInternetAvailable
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.adapters.MyRecyclerViewAdapter
import com.simplemobiletools.commons.extensions.addBlockedNumber
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.copyToClipboard
import com.simplemobiletools.commons.extensions.formatDate
import com.simplemobiletools.commons.extensions.getColoredDrawableWithColor
import com.simplemobiletools.commons.extensions.getTextSize
import com.simplemobiletools.commons.extensions.highlightTextPart
import com.simplemobiletools.commons.extensions.launchActivityIntent
import com.simplemobiletools.commons.extensions.launchCallIntent
import com.simplemobiletools.commons.extensions.launchSendSMSIntent
import com.simplemobiletools.commons.extensions.toFormattedTime
import com.simplemobiletools.commons.helpers.KEY_PHONE
import com.simplemobiletools.commons.helpers.PERMISSION_WRITE_CALL_LOG
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import com.simplemobiletools.commons.helpers.isNougatPlus
import com.simplemobiletools.commons.models.contacts.Contact
import com.simplemobiletools.commons.views.MyRecyclerView
import com.timehop.stickyheadersrecyclerview.StickyRecyclerHeadersAdapter
import dagger.hilt.android.scopes.FragmentScoped
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@FragmentScoped
class RecentCalls2Adapter @Inject constructor(
    activity: BaseSimpleActivity,
    private val showAds: Boolean = false,
    recyclerView: MyRecyclerView,
    private val refreshItemsListener: RefreshItemsListener?,
    val onClick: ((contact: Contact) -> Unit)? = null,
    val onClickCall: ((recentCall: RecentCall) -> Unit)? = null,
    val onVerifyPhoneNumber: ((Int, String) -> Unit)? = null,
    itemClick: (Any, Int) -> Unit,
) : StickyRecyclerHeadersAdapter<RecyclerView.ViewHolder>,
    MyRecyclerViewAdapter(activity, recyclerView, itemClick) {
    private var recentCalls: MutableList<RecentCall> = mutableListOf()

    var isAdLoaded = false
    var showLoading = true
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

    var isShowAds = true
        set(value) {
            field = value
            notifyItemChanged(0)
        }


    init {
        initDrawables()
        setupDragListener(true)
    }

    override fun getItemViewType(position: Int): Int {
        return if (showAds && position == 0 && if (recentCalls.isNotEmpty()) recentCalls[position].id == -1 else false)
            VIEW_TYPE_ADS else VIEW_TYPE_CALL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return if (viewType == VIEW_TYPE_ADS) {
            val adView = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_ads_small_home, parent, false)
            AdsViewHolder(ItemAdsSmallHomeBinding.bind(adView))
        } else {
            val binding =
                ItemRecentCallBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            RecentCallViewHolder(binding)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getHeaderId(position: Int): Long {
        return 0L
//        if (showAds && position == 0 && recentCalls.isNotEmpty() && recentCalls[0].id == -1) {
//            return -1L
//        }
//        val timestamp = recentCalls[position].startTS
//        val cal = Calendar.getInstance()
//        cal.timeInMillis = timestamp * 1000L
//
//
//        return (cal.get(Calendar.YEAR) * 10000 +
//                cal.get(Calendar.MONTH) * 100 +
//                cal.get(Calendar.DAY_OF_MONTH)).toLong()
    }

    override fun onCreateHeaderViewHolder(parent: ViewGroup): HeaderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_test, parent, false)
        return HeaderViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindHeaderViewHolder(
        holder: RecyclerView.ViewHolder?,
        position: Int
    ) {
        val dateText = getHeaderDate(recentCalls[position].startTS)
        val textView = holder?.itemView?.findViewById<TextView>(R.id.tvHeaderTitle)
//        textView?.text = dateText
        textView?.gone()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDateHeader(date: LocalDate): String {
        val today = LocalDate.now()
        return when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
        }
    }

    inner class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val tvHeaderTitle: TextView = itemView.findViewById(R.id.tvHeaderTitle)
    }

    inner class AdsViewHolder(val binding: ItemAdsSmallHomeBinding) : ViewHolder(binding.root) {
        fun bindData() {
            try {
                if (!isShowAds) {
                    binding.frAds.gone()
                    binding.frAds.removeAllViews()
                    return
                }

                if (hasNetworkAvailable(activity) && ConsentHelper.getInstance(activity)
                        .canRequestAds()
                    && AdsConfig.is_load_native_home && Admob.getInstance().isLoadFullAds
                ) {

//                    val idNativeHome = Admob.getInstance().getAdItem("native_home").ids[0]
                    binding.frAds.visible()
                    Admob.getInstance().loadNativeAdFromConfig(
                        activity,
                        "native_home",
                        object : NativeCallback() {
                            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                                Log.e("SONTT", "Recent CAll Adapter")
                                val adView = AdsConfig.viewAdsMediaSmallHome(activity)
                                binding.frAds.removeAllViews()
                                binding.frAds.addView(adView)
                                Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
                            }

                            override fun onAdFailedToLoad() {
                                binding.frAds.removeAllViews()
                            }
                        }
                    )
                } else {
                    binding.frAds.removeAllViews()
                }
            } catch (e: Exception) {
                binding.frAds.removeAllViews()
            }
        }
    }

    inner class RecentCallViewHolder(val binding: ItemRecentCallBinding) :
        ViewHolder(binding.root) {
        private var delayedRunnable: Runnable? = null
        fun bind(call: RecentCall) {
            // Cancel runnable cũ nếu có
            itemView.removeCallbacks(delayedRunnable)

            // Show progress bar ban đầu (nếu cần)
            binding.progressBar.isVisible =
                call.verifyStatus != PhoneNumberVerifiedStatusEnum.VERIFIED
            binding.tvDateCall.text = call.startTS.formatDate()

            // Delay để ẩn progress sau 2s
            delayedRunnable = Runnable {
                binding.progressBar.isVisible = false
            }

            itemView.postDelayed(delayedRunnable, 2000)

            // Setup các thành phần còn lại
            setupView(binding, adapterPosition, call)
        }
    }

    companion object {
        private const val VIEW_TYPE_ADS = 0
        internal const val VIEW_TYPE_CALL = 1
    }


    override fun getActionMenuId() = R.menu.cab_recent_calls

    override fun prepareActionMode(menu: Menu) {
        val selectedItems = getSelectedItems()
        val isOneItemSelected = selectedItems.size == 1
        val selectedNumber = "tel:${getSelectedPhoneNumber()}"
        menu.apply {
//            findItem(R.id.cab_block_number).title = activity.addLockedLabelIfNeeded(R.string.block_number)
            findItem(R.id.cab_block_number).isVisible = isNougatPlus()
            findItem(R.id.cab_add_number).isVisible = isOneItemSelected
            findItem(R.id.cab_copy_number).isVisible = isOneItemSelected
            findItem(R.id.cab_show_call_details).isVisible = isOneItemSelected
            findItem(R.id.cab_view_details).isVisible =
                isOneItemSelected && findContactByCall(selectedItems.first()) != null
        }
    }

    override fun actionItemPressed(id: Int) {
        if (selectedKeys.isEmpty()) {
            return
        }

        when (id) {
            R.id.cab_block_number -> tryBlocking()
            R.id.cab_add_number -> addNumberToContact()
            R.id.cab_send_sms -> sendSMS()
            R.id.cab_show_call_details -> showCallDetails()
            R.id.cab_copy_number -> copyNumber()
            R.id.cab_remove -> askConfirmRemove()
            R.id.cab_select_all -> selectAll()
            R.id.cab_view_details -> launchContactDetailsIntent(findContactByCall(getSelectedItems().first()))
        }
    }

    override fun getSelectableItemCount() = recentCalls.size

    override fun getIsItemSelectable(position: Int) = true

    override fun getItemSelectionKey(position: Int) = recentCalls.getOrNull(position)?.id

    override fun getItemKeyPosition(key: Int) = recentCalls.indexOfFirst { it.id == key }

    override fun onActionModeCreated() {}

    override fun onActionModeDestroyed() {}


    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        when (holder) {
            is AdsViewHolder -> {
                bindViewHolder(holder)
                if (showAds && position == 0) {
                    holder.bindData()
                    isAdLoaded = true
//                    holder.itemView.postDelayed({
//                        if (holder.binding.frAds.childCount == 0) {
//                            notifyItemChanged(0)
//                        }
//                    }, 1000)
                }
            }

            is RecentCallViewHolder -> {
                val recentCall = recentCalls[position]

                holder.bindView(
                    any = recentCall,
                    allowSingleClick = refreshItemsListener != null && !recentCall.isUnknownNumber,
                    allowLongClick = refreshItemsListener != null && !recentCall.isUnknownNumber
                ) { itemView, _ ->
//                    val binding = ItemRecentCallBinding.bind(itemView)
//                    setupView(binding, position, recentCall)
                }
                bindViewHolder(holder)
                holder.bind(recentCall)
            }

            else -> {

            }
        }
    }


    override fun getItemCount() = recentCalls.size

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        if (!activity.isDestroyed && !activity.isFinishing) {
            if (holder.itemViewType == VIEW_TYPE_CALL) {
                ItemRecentCallBinding.bind(holder.itemView).apply {
                    Glide.with(activity).clear(ivRecentImage)
                }
            }
        }
        if (holder is AdsViewHolder) {
            holder.binding.frAds.removeAllViews()
        }
    }

    fun loadAdsIfNeeded() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isAdLoaded && showAds) {
                notifyItemChanged(0)
                isAdLoaded = true
            }
        }, 1500)
    }

    fun resetAdState() {
        isAdLoaded = false
    }

    fun initDrawables() {
        outgoingCallIcon = ContextCompat.getDrawable(activity, R.drawable.ic_outgoing_call_vector)!!
        incomingCallIcon = ContextCompat.getDrawable(activity, R.drawable.ic_incoming_call_vector)!!

        incomingMissedCallIcon =
            activity.resources.getColoredDrawableWithColor(
                R.drawable.ic_miss_call_small,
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
            recentCalls.clear()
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

    fun setUpData(newItems: List<RecentCall>) {
        recentCalls.clear()
        recentCalls = newItems.toMutableList()
        recyclerView.resetItemCount()
        notifyDataSetChanged()

    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun getCallDate(call: RecentCall): LocalDate {
        return Instant.ofEpochMilli(call.startTS.toLong())
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }

    private fun getHeaderDate(timestampSeconds: Int): String {
        val cal = Calendar.getInstance(Locale.ENGLISH)
        cal.timeInMillis = timestampSeconds * 1000L

        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        return when {
            DateUtils.isToday(timestampSeconds * 1000L) -> "Today"
            DateUtils.isToday(yesterday.timeInMillis) && cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(
                Calendar.DAY_OF_YEAR
            ) -> "Yesterday"

            else -> {
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                val format = if (cal.get(Calendar.YEAR) == currentYear) {
                    SimpleDateFormat("d MMMM", Locale.ENGLISH)
                } else {
                    SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH)
                }
                format.format(cal.time)
            }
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


            if (textToHighlight.isNotEmpty() && nameToShow.contains(textToHighlight, true)) {
                nameToShow =
                    SpannableString(
                        nameToShow.toString().highlightTextPart(textToHighlight, properPrimaryColor)
                    )
            }

            tvDisplayName.apply {
                text = nameToShow
//                setTextColor(textColor)
//                setTextSize(TypedValue.COMPLEX_UNIT_PX, currentFontSize)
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
                text = call.startTS.toFormattedTime()
//                setTextColor(activity.getProperTextColor())
                beVisibleIf(call.type != Calls.MISSED_TYPE && call.type != Calls.REJECTED_TYPE && call.duration > 0)
//                setTextSize(TypedValue.COMPLEX_UNIT_PX, currentFontSize * 0.8f)
            }

            lineDurationCall.apply {
                beVisibleIf(call.type != Calls.MISSED_TYPE && call.type != Calls.REJECTED_TYPE && call.duration > 0)
            }
            progressBar.isVisible = call.verifyStatus != PhoneNumberVerifiedStatusEnum.VERIFIED
            ivChecked.isVisible = call.isVerified
            tvDisplayStatus.isVisible = call.isIdentified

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
                onClickCall?.invoke(call)
            }
            if (call.verifyStatus != PhoneNumberVerifiedStatusEnum.VERIFIED && activity.isInternetAvailable()) {
                onVerifyPhoneNumber?.invoke(position, call.phoneNumber)
            }

        }
    }


    private fun tryBlocking() {
        ConfirmDialog(activity, onDismiss = {}, onConfirm = { blockNumbers() }).show()
    }

    private fun blockNumbers() {
        if (selectedKeys.isEmpty()) {
            return
        }

        val callsToBlock = getSelectedItems()
        val positions = getSelectedItemPositions()
        recentCalls.removeAll(callsToBlock)

        ensureBackgroundThread {
            callsToBlock.map { it.phoneNumber }.forEach { number ->
                activity.addBlockedNumber(number)
            }

            activity.runOnUiThread {
                removeSelectedItems(positions)
                finishActMode()
            }
        }
    }

    fun updateItemAt(position: Int, updatedContact: RecentCall) {
        if (position in recentCalls.indices) {
            recentCalls[position] = updatedContact
            notifyItemChanged(position)
        }
    }

    fun updateItemFromContact(position: Int, contact: Contact) {
        if (position in recentCalls.indices) {
            val oldItem = recentCalls[position]


            // Tạo item mới với các trường được update từ Contact
            val numberItem = contact.phoneNumbers.firstOrNull()
            val number = numberItem?.value ?: oldItem.phoneNumber

            val updatedItem = oldItem.copy(
                name = contact.name,
                photoUri = contact.photoUri,
                phoneNumber = number
            )

            recentCalls[position] = updatedItem
            notifyItemChanged(position)
        }
    }

    private fun addNumberToContact() {
        val phoneNumber = getSelectedPhoneNumber() ?: return
        Intent().apply {
            action = Intent.ACTION_INSERT_OR_EDIT
            type = "vnd.android.cursor.item/contact"
            putExtra(KEY_PHONE, phoneNumber)
            activity.launchActivityIntent(this)
        }
    }

    private fun sendSMS() {
        val numbers = getSelectedItems().map { it.phoneNumber }
        val recipient = TextUtils.join(";", numbers)
        activity.launchSendSMSIntent(recipient)
    }

    private fun showCallDetails() {
        val recentCall = getSelectedItems().firstOrNull() ?: return
        val callIds = recentCall.neighbourIDs.map { it }.toMutableList() as ArrayList<Int>
        callIds.add(recentCall.id)
        ShowGroupedCallsDialog(activity, callIds)
    }

    private fun copyNumber() {
        val recentCall = getSelectedItems().firstOrNull() ?: return
        activity.copyToClipboard(recentCall.phoneNumber)
        finishActMode()
    }

    private fun askConfirmRemove() {
        ConfirmDialog(activity, activity.getString(R.string.remove_confirmation), onDismiss = {}) {
            activity.handlePermission(PERMISSION_WRITE_CALL_LOG) {
                removeRecents()
            }
        }.show()
    }
}
