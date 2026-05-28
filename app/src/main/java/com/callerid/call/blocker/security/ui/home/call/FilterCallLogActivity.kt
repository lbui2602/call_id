package com.callerid.call.blocker.security.ui.home.call

import android.content.Context
import android.content.Intent
import android.provider.CallLog
import android.view.LayoutInflater
import androidx.lifecycle.lifecycleScope
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.database.data.VerifiedNumberEntity
import com.callerid.call.blocker.security.databinding.ActivityFilterCallLogBinding
import com.callerid.call.blocker.security.enums.PhoneNumberVerifiedStatusEnum
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.helpers.MIN_RECENTS_FILTER_THRESHOLD
import com.callerid.call.blocker.security.helpers.MIN_RECENTS_THRESHOLD
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.interfaces.RefreshItemsListener
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.network.handle.Status
import com.callerid.call.blocker.security.ui.profile.ProfileActivity
import com.google.gson.Gson
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.extensions.areSystemAnimationsEnabled
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.extensions.beGone
import com.simplemobiletools.commons.extensions.beGoneIf
import com.simplemobiletools.commons.extensions.beVisible
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.extensions.hasPermission
import com.simplemobiletools.commons.extensions.launchCallIntent
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.PERMISSION_READ_CALL_LOG
import com.simplemobiletools.commons.helpers.SMT_PRIVATE
import com.simplemobiletools.commons.models.contacts.Contact
import com.simplemobiletools.commons.views.MyRecyclerView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FilterCallLogActivity : BaseActivity<ActivityFilterCallLogBinding>(), RefreshItemsListener {
    companion object {
        const val INCOMING_CALL = "INCOMING_CALL"
        const val MISSED_CALL = "MISSED_CALL"
        const val OUTGOING_CALL = "OUTGOING_CALL"
        const val BLOCKED_CALL = "BLOCKED_CALL"
        const val TYPE = "TYPE"
        fun newIntent(context: Context, type: String): Intent {
            return Intent(context, FilterCallLogActivity::class.java).apply {
                putExtra(TYPE, type)
            }
        }
    }

    private var recentsAdapter: FilterRecentCallsAdapter? = null

    private var allRecentCalls = listOf<RecentCall>()
    var filterType = CallLog.Calls.INCOMING_TYPE
    override fun setBinding(layoutInflater: LayoutInflater): ActivityFilterCallLogBinding {
        return ActivityFilterCallLogBinding.inflate(layoutInflater)
    }

    override fun initView() {
        val type = intent.getStringExtra(TYPE)

        filterType = when (type) {
            INCOMING_CALL -> {
                binding.tvTitle.text = getString(R.string.incoming_calls)
                CallLog.Calls.INCOMING_TYPE
            }

            MISSED_CALL -> {
                binding.tvTitle.text = getString(R.string.missed_calls)
                CallLog.Calls.MISSED_TYPE
            }

            OUTGOING_CALL -> {
                binding.tvTitle.text = getString(R.string.outgoing_calls)
                CallLog.Calls.OUTGOING_TYPE
            }

            BLOCKED_CALL -> {
                binding.tvTitle.text = getString(R.string.blocked_calls)
                CallLog.Calls.BLOCKED_TYPE
            }

            else -> {
                CallLog.Calls.INCOMING_TYPE
            }
        }
        initEvent()
        fetchRecentCalls(filterType)
    }

    private fun initEvent() {
        binding.btnClose.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun refreshItems(callback: (() -> Unit)?) {

    }

    private fun fetchRecentCalls(filterType: Int) {
        if (allRecentCalls.isNotEmpty()) return
        val privateCursor = getMyContactsCursor(false, true)
        val groupSubsequentCalls = config.groupSubsequentCalls ?: false
        val querySize = allRecentCalls.size.coerceAtLeast(MIN_RECENTS_FILTER_THRESHOLD)
        RecentsHelper(this@FilterCallLogActivity).getRecentCallsByCallType(filterType, false, querySize) { recents ->
            ContactsHelper(this@FilterCallLogActivity).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                val privateContacts = MyContactsContentProvider.getContacts(this@FilterCallLogActivity, privateCursor)

                allRecentCalls = recents
                    .setNamesIfEmpty(contacts, privateContacts)
                    .hidePrivateContacts(
                        privateContacts,
                        SMT_PRIVATE in baseConfig.ignoredContactSources
                    )
                runOnUiThread {
                    gotRecents(allRecentCalls)
                }
            }
        }
    }

    private fun gotRecents(recents: List<RecentCall>) {
        if (recents.isEmpty()) {
            binding.apply {
                rcvRecentCall.beGone()
            }
        } else {
            binding.apply {

                rcvRecentCall.beVisible()
            }

            if (binding.rcvRecentCall.adapter == null) {
                recentsAdapter = FilterRecentCallsAdapter(
                    this@FilterCallLogActivity,
                    recents.toMutableList(),
                    binding.rcvRecentCall,
                    this@FilterCallLogActivity,
                    itemClick = { data ,pos->
                        launchCallIntent((data as RecentCall).phoneNumber)
                    }
                )

                binding.rcvRecentCall.adapter = recentsAdapter

                if (areSystemAnimationsEnabled == true) {
                    binding.rcvRecentCall.scheduleLayoutAnimation()
                }

                binding.rcvRecentCall.endlessScrollListener = object : MyRecyclerView.EndlessScrollListener {
                    override fun updateTop() {}

                    override fun updateBottom() {
                        getMoreRecentCalls()
                    }
                }

            } else {
                recentsAdapter?.updateItems(recents)
            }
        }
    }

    private fun getMoreRecentCalls() {
        val privateCursor = getMyContactsCursor(false, true)
        val querySize = allRecentCalls.size.plus(MIN_RECENTS_FILTER_THRESHOLD)
        RecentsHelper(this).getRecentCallsByCallType(filterType, false, querySize) { recents ->
            ContactsHelper(this).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                val privateContacts = MyContactsContentProvider.getContacts(this, privateCursor)

                allRecentCalls = recents
                    .setNamesIfEmpty(contacts, privateContacts)
                    .hidePrivateContacts(
                        privateContacts,
                        SMT_PRIVATE in baseConfig.ignoredContactSources
                    )
                runOnUiThread {
                    gotRecents(allRecentCalls)
                }
            }
        }
    }

    private fun List<RecentCall>.setNamesIfEmpty(
        contacts: List<Contact>,
        privateContacts: List<Contact>
    ): ArrayList<RecentCall> {
        val contactsWithNumbers = contacts.filter { it.phoneNumbers.isNotEmpty() }
        return map { recent ->
            if (recent.phoneNumber == recent.name) {
                val privateContact = privateContacts.firstOrNull { it.doesContainPhoneNumber(recent.phoneNumber) }
                val contact =
                    contactsWithNumbers.firstOrNull { it.phoneNumbers.first().normalizedNumber == recent.phoneNumber }

                when {
                    privateContact != null -> recent.copy(name = privateContact.getNameToDisplay())
                    contact != null -> recent.copy(name = contact.getNameToDisplay())
                    else -> recent
                }
            } else {
                recent
            }
        } as ArrayList
    }

    private fun List<RecentCall>.hidePrivateContacts(
        privateContacts: List<Contact>,
        shouldHide: Boolean
    ): List<RecentCall> {
        return if (shouldHide) {
            filterNot { recent ->
                val privateNumbers = privateContacts.flatMap { it.phoneNumbers }.map { it.value }
                recent.phoneNumber in privateNumbers
            }
        } else {
            this
        }
    }
}