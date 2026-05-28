package com.callerid.call.blocker.security.ui.home.message

import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityNewConversationBinding
import com.callerid.call.blocker.security.databinding.ItemSuggestedContactBinding
import com.callerid.call.blocker.security.extensions.getSuggestedContacts
import com.callerid.call.blocker.security.extensions.getThreadId
import com.callerid.call.blocker.security.helpers.THREAD_ATTACHMENT_URI
import com.callerid.call.blocker.security.helpers.THREAD_ATTACHMENT_URIS
import com.callerid.call.blocker.security.helpers.THREAD_ID
import com.callerid.call.blocker.security.helpers.THREAD_NUMBER
import com.callerid.call.blocker.security.helpers.THREAD_TEXT
import com.callerid.call.blocker.security.helpers.THREAD_TITLE
import com.callerid.call.blocker.security.messaging.isShortCodeWithLetters
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.isNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.LoadAdError
import com.google.gson.Gson
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.reddit.indicatorfastscroll.FastScrollItemIndicator
import com.simplemobiletools.commons.extensions.applyColorFilter
import com.simplemobiletools.commons.extensions.areSystemAnimationsEnabled
import com.simplemobiletools.commons.extensions.beGone
import com.simplemobiletools.commons.extensions.beVisible
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.getColorStateList
import com.simplemobiletools.commons.extensions.getContrastColor
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.extensions.getPhoneNumberTypeText
import com.simplemobiletools.commons.extensions.getProperPrimaryColor
import com.simplemobiletools.commons.extensions.getProperTextColor
import com.simplemobiletools.commons.extensions.hasPermission
import com.simplemobiletools.commons.extensions.hideKeyboard
import com.simplemobiletools.commons.extensions.normalizeString
import com.simplemobiletools.commons.extensions.onTextChangeListener
import com.simplemobiletools.commons.extensions.value
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.PERMISSION_READ_CONTACTS
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import com.simplemobiletools.commons.models.RadioItem
import com.simplemobiletools.commons.models.SimpleContact
import java.net.URLDecoder
import java.util.Locale

class NewConversationActivity : BaseActivity<ActivityNewConversationBinding>() {
    private var allContacts = ArrayList<SimpleContact>()
    private var privateContacts = ArrayList<SimpleContact>()
    override fun setBinding(layoutInflater: LayoutInflater): ActivityNewConversationBinding {
        return ActivityNewConversationBinding.inflate(layoutInflater)
    }

    override fun initView() {
        AdsConfig.loadBanner(
            this@NewConversationActivity,
            binding.banner,
            binding.shimmer as ViewGroup
        )

        handlePermission(PERMISSION_READ_CONTACTS) {
            initContacts()
        }
    }

    private fun initContacts() {
        if (isThirdPartyIntent()) {
            return
        }
        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            binding.root.getWindowVisibleDisplayFrame(rect)

            val screenHeight = binding.root.rootView.height
            val keypadHeight = screenHeight - rect.height()

            if (keypadHeight > screenHeight * 0.15) {
                binding.banner.gone()
            } else {
                if (isNetworkAvailable(this) && ConsentHelper.getInstance(this)
                        .canRequestAds() && AdsConfig.is_load_banner_all
                ) {
                    binding.banner.visible()
                } else {
                    binding.banner.gone()
                }
            }
        }
        binding.imgBack.setOnSafeClick {
            onBackPressed()
        }
        fetchContacts()
        binding.newConversationAddress.onTextChangeListener { searchString ->
            val filteredContacts = ArrayList<SimpleContact>()
            allContacts.forEach { contact ->
                if (contact.phoneNumbers.any { it.normalizedNumber.contains(searchString, true) } ||
                    contact.name.contains(searchString, true) ||
                    contact.name.contains(searchString.normalizeString(), true) ||
                    contact.name.normalizeString().contains(searchString, true)) {
                    filteredContacts.add(contact)
                }
            }

            filteredContacts.sortWith(compareBy { !it.name.startsWith(searchString, true) })
            setupAdapter(filteredContacts)

            binding.newConversationConfirm.beVisibleIf(searchString.length > 2)
        }

        binding.newConversationConfirm.applyColorFilter(getProperTextColor())
        binding.newConversationConfirm.setOnClickListener {
            val number = binding.newConversationAddress.value
            if (isShortCodeWithLetters(number)) {
                binding.newConversationAddress.setText("")
//                toast(R.string.invalid_short_code, length = Toast.LENGTH_LONG)
                return@setOnClickListener
            }
            launchThreadActivity(number, number)
        }

        binding.noContactsPlaceholder2.setOnClickListener {
            handlePermission(PERMISSION_READ_CONTACTS) {
                if (it) {
                    fetchContacts()
                }
            }
        }

        val properPrimaryColor = getProperPrimaryColor()
        binding.contactsLetterFastscroller.textColor = getProperTextColor().getColorStateList()
        binding.contactsLetterFastscroller.pressedTextColor = properPrimaryColor
        binding.contactsLetterFastscrollerThumb.setupWithFastScroller(binding.contactsLetterFastscroller)
        binding.contactsLetterFastscrollerThumb.textColor = properPrimaryColor.getContrastColor()
        binding.contactsLetterFastscrollerThumb.thumbColor = properPrimaryColor.getColorStateList()
    }

    private fun isThirdPartyIntent(): Boolean {
        if ((intent.action == Intent.ACTION_SENDTO || intent.action == Intent.ACTION_SEND || intent.action == Intent.ACTION_VIEW) && intent.dataString != null) {
            val number =
                intent.dataString!!.removePrefix("sms:").removePrefix("smsto:").removePrefix("mms")
                    .removePrefix("mmsto:")
                    .replace("+", "%2b").trim()
            launchThreadActivity(URLDecoder.decode(number), "")
            finish()
            return true
        }
        return false
    }

    private fun launchThreadActivity(phoneNumber: String, name: String) {
        hideKeyboard()
        val text =
            intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra("sms_body") ?: ""
        val numbers = phoneNumber.split(";").toSet()
        val number = if (numbers.size == 1) phoneNumber else Gson().toJson(numbers)
        Intent(this, ThreadActivity::class.java).apply {
            putExtra(THREAD_ID, getThreadId(numbers))
            putExtra(THREAD_TITLE, name)
            putExtra(THREAD_TEXT, text)
            putExtra(THREAD_NUMBER, number)

            if (intent.action == Intent.ACTION_SEND && intent.extras?.containsKey(Intent.EXTRA_STREAM) == true) {
                val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                putExtra(THREAD_ATTACHMENT_URI, uri?.toString())
            } else if (intent.action == Intent.ACTION_SEND_MULTIPLE && intent.extras?.containsKey(
                    Intent.EXTRA_STREAM
                ) == true
            ) {
                val uris = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                putExtra(THREAD_ATTACHMENT_URIS, uris)
            }

            startActivity(this)
        }
    }

    private fun fetchContacts() {
        fillSuggestedContacts {
            SimpleContactsHelper(this).getAvailableContacts(false) {
                allContacts = it

                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }

                runOnUiThread {
                    setupAdapter(allContacts)
                }
            }
        }
    }

    private fun fillSuggestedContacts(callback: () -> Unit) {
        val privateCursor = getMyContactsCursor(false, true)
        ensureBackgroundThread {
            privateContacts = MyContactsContentProvider.getSimpleContacts(this, privateCursor)
            val suggestions = getSuggestedContacts(privateContacts)
            runOnUiThread {
                binding.suggestionsHolder.removeAllViews()
                if (suggestions.isEmpty()) {
                    binding.suggestionsLabel.beGone()
                    binding.suggestionsScrollview.beGone()
                } else {
                    binding.suggestionsLabel.beVisible()
                    binding.suggestionsScrollview.beVisible()
                    suggestions.forEach {
                        val contact = it
                        ItemSuggestedContactBinding.inflate(layoutInflater).apply {
                            suggestedContactName.text = contact.name
                            suggestedContactName.setTextColor(getProperTextColor())

                            if (!isDestroyed) {
                                SimpleContactsHelper(this@NewConversationActivity).loadContactImage(
                                    contact.photoUri,
                                    suggestedContactImage,
                                    contact.name
                                )
                                binding.suggestionsHolder.addView(root)
                                root.setOnClickListener {
                                    launchThreadActivity(
                                        contact.phoneNumbers.first().normalizedNumber,
                                        contact.name
                                    )
                                }
                            }
                        }
                    }
                }
                callback()
            }
        }
    }

    private fun setupAdapter(contacts: ArrayList<SimpleContact>) {
        val hasContacts = contacts.isNotEmpty()
        binding.contactsList.beVisibleIf(hasContacts)
        binding.noContactsPlaceholder.beVisibleIf(!hasContacts)
        binding.noContactsPlaceholder2.beVisibleIf(
            !hasContacts && !hasPermission(
                PERMISSION_READ_CONTACTS
            )
        )

        if (!hasContacts) {
            val placeholderText = if (hasPermission(PERMISSION_READ_CONTACTS)) {
                com.simplemobiletools.commons.R.string.no_contacts_found
            } else {
                com.simplemobiletools.commons.R.string.no_access_to_contacts
            }

            binding.noContactsPlaceholder.text = getString(placeholderText)
        }

        val currAdapter = binding.contactsList.adapter
        if (currAdapter == null) {
            ContactsMessageAdapter(this, contacts, binding.contactsList) { data, pos ->
                hideKeyboard()
                val contact = data as SimpleContact
                val phoneNumbers = contact.phoneNumbers
                if (phoneNumbers.size > 1) {
                    val primaryNumber = contact.phoneNumbers.find { it.isPrimary }
                    if (primaryNumber != null) {
                        launchThreadActivity(primaryNumber.value, contact.name)
                    } else {
                        val items = ArrayList<RadioItem>()
                        phoneNumbers.forEachIndexed { index, phoneNumber ->
                            val type = getPhoneNumberTypeText(phoneNumber.type, phoneNumber.label)
                            items.add(
                                RadioItem(
                                    index,
                                    "${phoneNumber.normalizedNumber} ($type)",
                                    phoneNumber.normalizedNumber
                                )
                            )
                        }

//                        RadioGroupDialog(this, items) {
//                            launchThreadActivity(it as String, contact.name)
//                        }
                    }
                } else {
                    launchThreadActivity(phoneNumbers.first().normalizedNumber, contact.name)
                }
            }.apply {
                binding.contactsList.adapter = this
            }

            if (areSystemAnimationsEnabled) {
                binding.contactsList.scheduleLayoutAnimation()
            }
        } else {
            (currAdapter as ContactsMessageAdapter).updateContacts(contacts)
        }

        setupLetterFastscroller(contacts)
    }

    private fun setupLetterFastscroller(contacts: ArrayList<SimpleContact>) {
        binding.contactsLetterFastscroller.setupWithRecyclerView(binding.contactsList, { position ->
            try {
                val name = contacts[position].name
                val character = if (name.isNotEmpty()) name.substring(0, 1) else ""
                FastScrollItemIndicator.Text(
                    character.uppercase(Locale.getDefault()).normalizeString()
                )
            } catch (e: Exception) {
                FastScrollItemIndicator.Text("")
            }
        })
    }

    override fun onBackPressed() {
        loadAdsInterBack()
    }

    private fun loadAdsInterBack() {
        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this).canRequestAds()
            && Admob.getInstance().isLoadFullAds && AdsConfig.is_load_inter_back && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(
                this
            )
        ) {

            val idInterBack = Admob.getInstance().getAdItem("inter_back").ids
            val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
            if (AdsConfig.is_load_native_full_all) {
                Admob.getInstance()
                    .loadAndShowInterWithNativeFullScreenFromConfig(
                        this, "inter_back", "native_full_all", true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                onBackClicked()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                onBackClicked()

                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
            } else {
                Admob.getInstance()
                    .loadAndShowInterFromConfig(
                        this, "inter_back", true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                onBackClicked()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                onBackClicked()

                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
            }
        } else {
            onBackClicked()
        }
    }

    fun onBackClicked() {
        if (!isTaskRoot) {
            finish()
        } else {
            startActivity(
                Intent(
                    this@NewConversationActivity,
                    HomeActivity::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }
}