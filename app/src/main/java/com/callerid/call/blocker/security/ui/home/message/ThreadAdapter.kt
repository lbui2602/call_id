package com.callerid.call.blocker.security.ui.home.message

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.util.Size
import android.util.TypedValue
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.DiffUtil
import androidx.viewbinding.ViewBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.ItemAttachmentDocumentBinding
import com.callerid.call.blocker.security.databinding.ItemAttachmentImageBinding
import com.callerid.call.blocker.security.databinding.ItemAttachmentVcardBinding
import com.callerid.call.blocker.security.databinding.ItemMessageBinding
import com.callerid.call.blocker.security.databinding.ItemThreadDateTimeBinding
import com.callerid.call.blocker.security.databinding.ItemThreadErrorBinding
import com.callerid.call.blocker.security.databinding.ItemThreadLoadingBinding
import com.callerid.call.blocker.security.databinding.ItemThreadSendingBinding
import com.callerid.call.blocker.security.databinding.ItemThreadSuccessBinding
import com.callerid.call.blocker.security.dialog.ConfirmDialog
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.getContactFromAddress
import com.callerid.call.blocker.security.extensions.isImageMimeType
import com.callerid.call.blocker.security.extensions.isVCardMimeType
import com.callerid.call.blocker.security.extensions.isVideoMimeType
import com.callerid.call.blocker.security.extensions.launchViewIntent
import com.callerid.call.blocker.security.extensions.startContactDetailsIntent
import com.callerid.call.blocker.security.extensions.subscriptionManagerCompat
import com.callerid.call.blocker.security.helpers.THREAD_DATE_TIME
import com.callerid.call.blocker.security.helpers.THREAD_LOADING
import com.callerid.call.blocker.security.helpers.THREAD_RECEIVED_MESSAGE
import com.callerid.call.blocker.security.helpers.THREAD_SENT_MESSAGE
import com.callerid.call.blocker.security.helpers.THREAD_SENT_MESSAGE_ERROR
import com.callerid.call.blocker.security.helpers.THREAD_SENT_MESSAGE_SENDING
import com.callerid.call.blocker.security.helpers.THREAD_SENT_MESSAGE_SENT
import com.callerid.call.blocker.security.helpers.setupDocumentPreview
import com.callerid.call.blocker.security.helpers.setupVCardPreview
import com.callerid.call.blocker.security.models.message.Attachment
import com.callerid.call.blocker.security.models.message.Message
import com.callerid.call.blocker.security.models.message.ThreadItem
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.adapters.MyRecyclerViewListAdapter
import com.simplemobiletools.commons.extensions.applyColorFilter
import com.simplemobiletools.commons.extensions.beGone
import com.simplemobiletools.commons.extensions.beVisible
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.copyToClipboard
import com.simplemobiletools.commons.extensions.formatDateOrTime
import com.simplemobiletools.commons.extensions.formatDateOrTime2
import com.simplemobiletools.commons.extensions.getContrastColor
import com.simplemobiletools.commons.extensions.getProperPrimaryColor
import com.simplemobiletools.commons.extensions.getTextSize
import com.simplemobiletools.commons.extensions.shareTextIntent
import com.simplemobiletools.commons.extensions.showErrorToast
import com.simplemobiletools.commons.extensions.usableScreenSize
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import com.simplemobiletools.commons.views.MyRecyclerView

class ThreadAdapter(
    activity: BaseSimpleActivity,
    recyclerView: MyRecyclerView,
    itemClick: (Any) -> Unit,
    val isRecycleBin: Boolean,
    val deleteMessages: (messages: List<Message>, toRecycleBin: Boolean, fromRecycleBin: Boolean) -> Unit
) : MyRecyclerViewListAdapter<ThreadItem>(
    activity, recyclerView,
    ThreadItemDiffCallback(), itemClick
) {
    private var fontSize = activity.getTextSize()

    @SuppressLint("MissingPermission")
    private val hasMultipleSIMCards =
        (activity.subscriptionManagerCompat().activeSubscriptionInfoList?.size ?: 0) > 1
    private val maxChatBubbleWidth = activity.usableScreenSize.x * 0.8f

    init {
        setupDragListener(true)
        setHasStableIds(true)
    }

    override fun getActionMenuId() = R.menu.cab_thread

    override fun prepareActionMode(menu: Menu) {
        val isOneItemSelected = isOneItemSelected()
        val selectedItem = getSelectedItems().firstOrNull() as? Message
        val hasText = selectedItem?.body != null && selectedItem.body != ""
        menu.apply {
            findItem(R.id.cab_copy_to_clipboard).isVisible =
                isOneItemSelected && hasText
            findItem(R.id.cab_save_as).isVisible =
                isOneItemSelected && selectedItem?.attachment?.attachments?.size == 1
            findItem(R.id.cab_share).isVisible = isOneItemSelected && hasText
            findItem(R.id.cab_forward_message).isVisible = isOneItemSelected
            findItem(R.id.cab_select_text).isVisible = isOneItemSelected && hasText
            findItem(R.id.cab_properties).isVisible = isOneItemSelected
            findItem(R.id.cab_restore).isVisible = isRecycleBin
        }
    }

    override fun actionItemPressed(id: Int) {
        if (selectedKeys.isEmpty()) {
            return
        }

        when (id) {
            R.id.cab_copy_to_clipboard -> copyToClipboard()
            R.id.cab_save_as -> saveAs()
            R.id.cab_share -> shareText()
            R.id.cab_forward_message -> forwardMessage()
            R.id.cab_select_text -> selectText()
            R.id.cab_delete -> askConfirmDelete()
            R.id.cab_restore -> askConfirmRestore()
            R.id.cab_select_all -> selectAll()
            R.id.cab_properties -> showMessageDetails()
        }
    }

    override fun getSelectableItemCount() =
        currentList.filterIsInstance<Message>().size

    override fun getIsItemSelectable(position: Int) = !isThreadDateTime(position)

    override fun getItemSelectionKey(position: Int) =
        (currentList.getOrNull(position) as? Message)?.hashCode()

    override fun getItemKeyPosition(key: Int) =
        currentList.indexOfFirst { (it as? Message)?.hashCode() == key }

    override fun onActionModeCreated() {}

    override fun onActionModeDestroyed() {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = when (viewType) {
            THREAD_LOADING -> ItemThreadLoadingBinding.inflate(
                layoutInflater,
                parent,
                false
            )

            THREAD_DATE_TIME -> ItemThreadDateTimeBinding.inflate(
                layoutInflater,
                parent,
                false
            )

            THREAD_SENT_MESSAGE_ERROR -> ItemThreadErrorBinding.inflate(
                layoutInflater,
                parent,
                false
            )

            THREAD_SENT_MESSAGE_SENT -> ItemThreadSuccessBinding.inflate(
                layoutInflater,
                parent,
                false
            )

            THREAD_SENT_MESSAGE_SENDING -> ItemThreadSendingBinding.inflate(
                layoutInflater,
                parent,
                false
            )

            else -> ItemMessageBinding.inflate(
                layoutInflater,
                parent,
                false
            )
        }

        return ThreadViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val isClickable =
            item is ThreadItem.ThreadError || item is Message
        val isLongClickable = item is Message
        holder.bindView(item, isClickable, isLongClickable) { itemView, _ ->
            when (item) {
                is ThreadItem.ThreadLoading -> setupThreadLoading(itemView)
                is ThreadItem.ThreadDateTime -> setupDateTime(itemView, item)
                is ThreadItem.ThreadError -> setupThreadError(itemView)
                is ThreadItem.ThreadSent -> setupThreadSuccess(
                    itemView,
                    item.delivered
                )

                is ThreadItem.ThreadSending -> setupThreadSending(itemView)
                is Message -> setupView(holder, itemView, item)
            }
        }
        bindViewHolder(holder)
    }

    override fun getItemId(position: Int): Long {
        return when (val item = getItem(position)) {
            is Message -> Message.Companion.getStableId(
                item
            )

            else -> item.hashCode().toLong()
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (val item = getItem(position)) {
            is ThreadItem.ThreadLoading -> THREAD_LOADING
            is ThreadItem.ThreadDateTime -> THREAD_DATE_TIME
            is ThreadItem.ThreadError -> THREAD_SENT_MESSAGE_ERROR
            is ThreadItem.ThreadSent -> THREAD_SENT_MESSAGE_SENT
            is ThreadItem.ThreadSending -> THREAD_SENT_MESSAGE_SENDING
            is Message -> if (item.isReceivedMessage()) THREAD_RECEIVED_MESSAGE else THREAD_SENT_MESSAGE
        }
    }

    fun copyToClipboard() {
        val firstItem = getSelectedItems().firstOrNull() as? Message ?: return
        activity.copyToClipboard(firstItem.body)
    }

    fun finishActModeAdt() {
        finishActMode()
    }

    fun selectTextNumMessage() {
        if (getSelectableItemCount() == selectedKeys.size) {
            finishActMode()
        } else {
            selectAll()
        }
    }

    private fun saveAs() {
        val firstItem = getSelectedItems().firstOrNull() as? Message ?: return
        val attachment = firstItem.attachment?.attachments?.first() ?: return
        (activity as ThreadActivity).saveMMS(
            attachment.mimetype,
            attachment.uriString
        )
    }

    fun shareText() {
        val firstItem = getSelectedItems().firstOrNull() as? Message ?: return
        activity.shareTextIntent(firstItem.body)
    }

    private fun selectText() {
        val firstItem = getSelectedItems().firstOrNull() as? Message ?: return
        if (firstItem.body.trim().isNotEmpty()) {
//            SelectTextDialog(activity, firstItem.body)
        }
    }

    private fun showMessageDetails() {
        val message = getSelectedItems().firstOrNull() as? Message ?: return
//        MessageDetailsDialog(activity, message)
    }

    fun askConfirmDelete() {
        val itemsCnt = selectedKeys.size

        // not sure how we can get UnknownFormatConversionException here, so show the error and hope that someone reports it
        val items = try {
            resources.getQuantityString(
                R.plurals.delete_messages,
                itemsCnt,
                itemsCnt
            )
        } catch (e: Exception) {
            activity.showErrorToast(e)
            return
        }

        val baseString = if (activity.config.useRecycleBin && !isRecycleBin) {
            com.simplemobiletools.commons.R.string.move_to_recycle_bin_confirmation
        } else {
            com.simplemobiletools.commons.R.string.deletion_confirmation
        }
        val question = String.format(resources.getString(baseString), items)

        ConfirmDialog(
            activity,
            question, onDismiss = {}
        ) {
            ensureBackgroundThread {
                val messagesToRemove = getSelectedItems()
                if (messagesToRemove.isNotEmpty()) {
                    val toRecycleBin = activity.config.useRecycleBin && !isRecycleBin
                    deleteMessages(
                        messagesToRemove.filterIsInstance<Message>(),
                        toRecycleBin,
                        false
                    )
                }
            }
        }.show()
    }

    private fun askConfirmRestore() {
//        val itemsCnt = selectedKeys.size
//
//        // not sure how we can get UnknownFormatConversionException here, so show the error and hope that someone reports it
//        val items = try {
//            resources.getQuantityString(
//                R.plurals.delete_messages,
//                itemsCnt,
//                itemsCnt
//            )
//        } catch (e: Exception) {
//            activity.showErrorToast(e)
//            return
//        }
//
//        val baseString = R.string.restore_confirmation
//        val question = String.format(resources.getString(baseString), items)
//
//        com.simplemobiletools.commons.ConfirmationDialog(activity, question) {
//            ensureBackgroundThread {
//                val messagesToRestore = getSelectedItems()
//                if (messagesToRestore.isNotEmpty()) {
//                    deleteMessages(
//                        messagesToRestore.filterIsInstance<Message>(),
//                        false,
//                        true
//                    )
//                }
//            }
//        }
    }

    private fun forwardMessage() {
        val message = getSelectedItems().firstOrNull() as? Message ?: return
        val attachment = message.attachment?.attachments?.firstOrNull()
        Intent(activity, NewConversationActivity::class.java).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, message.body)

            if (attachment != null) {
                putExtra(Intent.EXTRA_STREAM, attachment.getUri())
            }

            activity.startActivity(this)
        }
    }

    private fun getSelectedItems() = currentList.filter {
        selectedKeys.contains(
            (it as? Message)?.hashCode() ?: 0
        )
    } as ArrayList<ThreadItem>

    private fun isThreadDateTime(position: Int) =
        currentList.getOrNull(position) is ThreadItem.ThreadDateTime

    fun updateMessages(
        newMessages: ArrayList<ThreadItem>,
        scrollPosition: Int = -1
    ) {
        val latestMessages = newMessages.toMutableList()
        submitList(latestMessages) {
            if (scrollPosition != -1) {
                recyclerView.scrollToPosition(scrollPosition)
            }
        }
    }

    private fun setupView(holder: ViewHolder, view: View, message: Message) {
        ItemMessageBinding.bind(view).apply {
            threadMessageHolder.isSelected = selectedKeys.contains(message.hashCode())

            if (selectedKeys.contains(message.hashCode())) {
                imgSelected.setImageResource(R.drawable.ic_dot_selected)
            } else {
                imgSelected.setImageResource(R.drawable.ic_dot_normal)
            }

            threadMessageBody.apply {
                text = message.body
                setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
                beVisibleIf(message.body.isNotEmpty())
                setOnLongClickListener {
                    holder.viewLongClicked()
                    true
                }

                setOnClickListener {
                    holder.viewClicked(message)
                }
            }

            tvDateTime.apply {
                text =
                    message.date.formatDateOrTime(
                        context,
                        hideTimeAtOtherDays = false,
                        showYearEvenIfCurrent = false,
                        showDate = false
                    )
            }

            if (message.isReceivedMessage()) {
                setupReceivedMessageView(messageBinding = this, message = message)
            } else {
                setupSentMessageView(messageBinding = this, message = message)
            }

            if (message.attachment?.attachments?.isNotEmpty() == true) {
                threadMessageAttachmentsHolder.beVisible()
                threadMessageAttachmentsHolder.removeAllViews()
                for (attachment in message.attachment.attachments) {
                    val mimetype = attachment.mimetype
                    when {
                        mimetype.isImageMimeType() || mimetype.isVideoMimeType() -> setupImageView(
                            holder,
                            binding = this,
                            message,
                            attachment
                        )

                        mimetype.isVCardMimeType() -> setupVCardView(
                            holder,
                            threadMessageAttachmentsHolder,
                            message,
                            attachment
                        )

                        else -> setupFileView(
                            holder,
                            threadMessageAttachmentsHolder,
                            message,
                            attachment
                        )
                    }

                    threadMessagePlayOutline.beVisibleIf(mimetype.startsWith("video/"))
                }
            } else {
                threadMessageAttachmentsHolder.beGone()
                threadMessagePlayOutline.beGone()
            }
        }
    }

    private fun setupReceivedMessageView(
        messageBinding: ItemMessageBinding,
        message: Message
    ) {
        messageBinding.apply {
            with(ConstraintSet()) {
                clone(threadMessageHolder)
                clear(threadMessageWrapper.id, ConstraintSet.END)
                connect(
                    threadMessageWrapper.id,
                    ConstraintSet.START,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.START
                )
                applyTo(threadMessageHolder)
            }

            if (actModeCallback.isSelectable) {
                imgSelected.visibility = View.VISIBLE
            } else {
                imgSelected.visibility = View.GONE
            }

//            threadMessageSenderPhoto.beVisible()
            threadMessageSenderPhoto.setOnClickListener {
                val contact = message.getSender()!!
                activity.getContactFromAddress(contact.phoneNumbers.first().normalizedNumber) {
                    if (it != null) {
                        activity.startContactDetailsIntent(it)
                    }
                }
            }

            threadMessageBody.apply {
                background = AppCompatResources.getDrawable(
                    activity,
                    R.drawable.item_received_background
                )
                setTextColor(textColor)
                setLinkTextColor(activity.getProperPrimaryColor())
            }

            if (!activity.isFinishing && !activity.isDestroyed) {
                val contactLetterIcon =
                    SimpleContactsHelper(activity).getContactLetterIcon(message.senderName)
                val placeholder = BitmapDrawable(activity.resources, contactLetterIcon)

                val options = RequestOptions()
                    .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                    .error(placeholder)
                    .centerCrop()

                Glide.with(activity)
                    .load(message.senderPhotoUri)
                    .placeholder(placeholder)
                    .apply(options)
                    .apply(RequestOptions.circleCropTransform())
                    .into(threadMessageSenderPhoto)
            }
        }
    }

    private fun setupSentMessageView(
        messageBinding: ItemMessageBinding,
        message: Message
    ) {
        messageBinding.apply {
            with(ConstraintSet()) {
                clone(threadMessageHolder)
                clear(threadMessageWrapper.id, ConstraintSet.START)
                connect(
                    threadMessageWrapper.id,
                    ConstraintSet.END,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.END
                )
                applyTo(threadMessageHolder)

                clear(imgSelected.id, ConstraintSet.END)
                connect(
                    imgSelected.id,
                    ConstraintSet.START,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.START
                )

                applyTo(threadMessageHolder)

                clear(tvDateTime.id, ConstraintSet.END)
                connect(
                    tvDateTime.id,
                    ConstraintSet.START,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.START
                )

                applyTo(threadMessageHolder)
            }

            if (actModeCallback.isSelectable) {
                imgSelected.visibility = View.VISIBLE
            } else {
                imgSelected.visibility = View.GONE
            }

            val primaryColor = activity.getProperPrimaryColor()
            val contrastColor = primaryColor.getContrastColor()

            threadMessageBody.apply {
                updateLayoutParams<RelativeLayout.LayoutParams> {
                    removeRule(RelativeLayout.END_OF)
                    addRule(RelativeLayout.ALIGN_PARENT_END)
                }

                background = AppCompatResources.getDrawable(
                    activity,
                    R.drawable.item_sent_background
                )
//                background.applyColorFilter(primaryColor)
                setTextColor(contrastColor)
                setLinkTextColor(contrastColor)

                if (message.isScheduled) {
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                    val scheduledDrawable =
                        AppCompatResources.getDrawable(
                            activity,
                            com.simplemobiletools.commons.R.drawable.ic_clock_vector
                        )?.apply {
                            applyColorFilter(contrastColor)
                            val size = lineHeight
                            setBounds(0, 0, size, size)
                        }

                    setCompoundDrawables(null, null, scheduledDrawable, null)
                } else {
                    typeface = Typeface.DEFAULT
                    setCompoundDrawables(null, null, null, null)
                }
            }
        }
    }

    private fun setupImageView(
        holder: ViewHolder,
        binding: ItemMessageBinding,
        message: Message,
        attachment: Attachment
    ) = binding.apply {
        val mimetype = attachment.mimetype
        val uri = attachment.getUri()

        val imageView =
            ItemAttachmentImageBinding.inflate(layoutInflater)
        threadMessageAttachmentsHolder.addView(imageView.root)

        val placeholderDrawable = ColorDrawable(Color.TRANSPARENT)
        val isTallImage = attachment.height > attachment.width
        val transformation = if (isTallImage) CenterCrop() else FitCenter()
        val options = RequestOptions()
            .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
            .placeholder(placeholderDrawable)
            .transform(transformation)

        var builder = Glide.with(root.context)
            .load(uri)
            .apply(options)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>,
                    isFirstResource: Boolean
                ): Boolean {
                    threadMessagePlayOutline.beGone()
                    threadMessageAttachmentsHolder.removeView(imageView.root)
                    return false
                }

                override fun onResourceReady(
                    dr: Drawable,
                    a: Any,
                    t: Target<Drawable>,
                    d: DataSource,
                    i: Boolean
                ) =
                    false
            })

        // limit attachment sizes to avoid causing OOM
        var wantedAttachmentSize = Size(attachment.width, attachment.height)
        if (wantedAttachmentSize.width > maxChatBubbleWidth) {
            val newHeight =
                wantedAttachmentSize.height / (wantedAttachmentSize.width / maxChatBubbleWidth)
            wantedAttachmentSize = Size(maxChatBubbleWidth.toInt(), newHeight.toInt())
        }

        builder = if (isTallImage) {
            builder.override(wantedAttachmentSize.width, wantedAttachmentSize.width)
        } else {
            builder.override(wantedAttachmentSize.width, wantedAttachmentSize.height)
        }

        try {
            builder.into(imageView.attachmentImage)
        } catch (ignore: Exception) {
        }

        imageView.attachmentImage.setOnClickListener {
            if (actModeCallback.isSelectable) {
                holder.viewClicked(message)
            } else {
                activity.launchViewIntent(uri, mimetype, attachment.filename)
            }
        }
        imageView.root.setOnLongClickListener {
            holder.viewLongClicked()
            true
        }
    }

    private fun setupVCardView(
        holder: ViewHolder,
        parent: LinearLayout,
        message: Message,
        attachment: Attachment
    ) {
        val uri = attachment.getUri()
        val vCardView =
            ItemAttachmentVcardBinding.inflate(layoutInflater)
                .apply {
                    setupVCardPreview(
                        activity = activity,
                        uri = uri,
                        onClick = {
                            if (actModeCallback.isSelectable) {
                                holder.viewClicked(message)
                            } else {
//                                val intent = Intent(
//                                    activity,
//                                    VCardViewerActivity::class.java
//                                ).also {
//                                    it.putExtra(EXTRA_VCARD_URI, uri)
//                                }
//                                activity.startActivity(intent)
                            }
                        },
                        onLongClick = { holder.viewLongClicked() }
                    )
                }.root

        parent.addView(vCardView)
    }

    private fun setupFileView(
        holder: ViewHolder,
        parent: LinearLayout,
        message: Message,
        attachment: Attachment
    ) {
        val mimetype = attachment.mimetype
        val uri = attachment.getUri()
        val attachmentView = ItemAttachmentDocumentBinding.inflate(
            layoutInflater
        ).apply {
            setupDocumentPreview(
                uri = uri,
                title = attachment.filename,
                mimeType = attachment.mimetype,
                onClick = {
                    if (actModeCallback.isSelectable) {
                        holder.viewClicked(message)
                    } else {
                        activity.launchViewIntent(uri, mimetype, attachment.filename)
                    }
                },
                onLongClick = { holder.viewLongClicked() }
            )
        }.root

        parent.addView(attachmentView)
    }

    private fun setupDateTime(
        view: View,
        dateTime: ThreadItem.ThreadDateTime
    ) {
        ItemThreadDateTimeBinding.bind(view).apply {
            threadDateTime.apply {
                text =
                    dateTime.date.formatDateOrTime2(
                        context,
                        showYearEvenIfCurrent = true
                    )
                setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize - 4)
            }
            threadDateTime.setTextColor(textColor)

            threadSimIcon.beVisibleIf(hasMultipleSIMCards)
            threadSimNumber.beVisibleIf(hasMultipleSIMCards)
            if (hasMultipleSIMCards) {
                threadSimNumber.text = dateTime.simID
                threadSimNumber.setTextColor(textColor.getContrastColor())
                threadSimIcon.applyColorFilter(textColor)
            }
        }
    }

    private fun setupThreadSuccess(view: View, isDelivered: Boolean) {
        ItemThreadSuccessBinding.bind(view).apply {
            threadSuccess.setImageResource(if (isDelivered) R.drawable.ic_check_double_vector else com.simplemobiletools.commons.R.drawable.ic_check_vector)
            threadSuccess.applyColorFilter(textColor)
        }
    }

    private fun setupThreadError(view: View) {
        val binding = ItemThreadErrorBinding.bind(view)
        binding.threadError.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize - 4)
    }

    private fun setupThreadSending(view: View) {
        ItemThreadSendingBinding.bind(view).threadSending.apply {
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
            setTextColor(textColor)
        }
    }

    private fun setupThreadLoading(view: View) {
        val binding = ItemThreadLoadingBinding.bind(view)
        binding.threadLoading.setIndicatorColor(properPrimaryColor)
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        if (!activity.isDestroyed && !activity.isFinishing) {
            val binding = (holder as ThreadViewHolder).binding
            if (binding is ItemMessageBinding) {
                Glide.with(activity).clear(binding.threadMessageSenderPhoto)
            }
        }
    }

    inner class ThreadViewHolder(val binding: ViewBinding) : ViewHolder(binding.root)
}

private class ThreadItemDiffCallback : DiffUtil.ItemCallback<ThreadItem>() {

    override fun areItemsTheSame(oldItem: ThreadItem, newItem: ThreadItem): Boolean {
        if (oldItem::class.java != newItem::class.java) return false
        return when (oldItem) {
            is ThreadItem.ThreadLoading -> oldItem.id == (newItem as ThreadItem.ThreadLoading).id
            is ThreadItem.ThreadDateTime -> oldItem.date == (newItem as ThreadItem.ThreadDateTime).date
            is ThreadItem.ThreadError -> oldItem.messageId == (newItem as ThreadItem.ThreadError).messageId
            is ThreadItem.ThreadSent -> oldItem.messageId == (newItem as ThreadItem.ThreadSent).messageId
            is ThreadItem.ThreadSending -> oldItem.messageId == (newItem as ThreadItem.ThreadSending).messageId
            is Message -> Message.areItemsTheSame(oldItem, newItem as Message)
        }
    }

    override fun areContentsTheSame(oldItem: ThreadItem, newItem: ThreadItem): Boolean {
        if (oldItem::class.java != newItem::class.java) return false
        return when (oldItem) {
            is ThreadItem.ThreadLoading, is ThreadItem.ThreadSending -> true
            is ThreadItem.ThreadDateTime -> oldItem.simID == (newItem as ThreadItem.ThreadDateTime).simID
            is ThreadItem.ThreadError -> oldItem.messageText == (newItem as ThreadItem.ThreadError).messageText
            is ThreadItem.ThreadSent -> oldItem.delivered == (newItem as ThreadItem.ThreadSent).delivered
            is Message -> Message.areContentsTheSame(oldItem, newItem as Message)
        }
    }
}
