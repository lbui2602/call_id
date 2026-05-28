package com.callerid.call.blocker.security.ui.home.call

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.database.data.VerifiedNumberEntity
import com.callerid.call.blocker.security.databinding.FragmentRecentBinding
import com.callerid.call.blocker.security.dialog.ConfirmDialog
import com.callerid.call.blocker.security.enums.PhoneNumberVerifiedStatusEnum
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.launchCallIntent
import com.callerid.call.blocker.security.extensions.toArrayList
import com.callerid.call.blocker.security.helpers.MIN_RECENTS_THRESHOLD
import com.callerid.call.blocker.security.helpers.RecentsHelper
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager
import com.callerid.call.blocker.security.interfaces.RefreshItemsListener
import com.callerid.call.blocker.security.models.ClearAllRecent
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.network.handle.Status
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ui.home.DialpadActivity
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity.Companion.KEY_CONTACT
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.LoadAdError
import com.google.gson.Gson
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.extensions.areSystemAnimationsEnabled
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.extensions.beGone
import com.simplemobiletools.commons.extensions.beGoneIf
import com.simplemobiletools.commons.extensions.beVisible
import com.simplemobiletools.commons.extensions.getBlockedNumbers
import com.simplemobiletools.commons.extensions.getEmptyContact
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.extensions.hasPermission
import com.simplemobiletools.commons.extensions.isNumberBlocked
import com.simplemobiletools.commons.extensions.toast
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.PERMISSION_READ_CALL_LOG
import com.simplemobiletools.commons.helpers.SMT_PRIVATE
import com.simplemobiletools.commons.models.contacts.Contact
import com.timehop.stickyheadersrecyclerview.StickyRecyclerHeadersDecoration
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
class RecentFragment : BaseFragment<FragmentRecentBinding>(), RefreshItemsListener {
    val viewModel: CallViewModel by activityViewModels()
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()

    private var recentsAdapter: RecentCalls2Adapter? = null

    private var allRecentCalls = arrayListOf<RecentCall>()
    private var recentCallsResult = mutableListOf<RecentCall>()
    var isFetch = false

    @Inject
    lateinit var verifiedCallViewManager: VerifiedCallViewManager
    override fun getViewBinding(): FragmentRecentBinding {
        return FragmentRecentBinding.inflate(layoutInflater)
    }

    override fun onStart() {
        super.onStart()
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this)


        if (recentsAdapter != null) {
            recentsAdapter?.loadAdsIfNeeded()
        }

    }

    override fun onResume() {
        super.onResume()
        AdsConfig.postLoadData()
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    override fun initView() {
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            binding.notAccepLoadingData.gone()
            binding.mainView.visible()
        }
        //hide ads when show dialog
//        HomeActivity.isShowingDialog = { isShowing ->
//            isShowAds(!isShowing)
//            Log.d("dncAdsHome", "isShowingDialog: Recent $isShowing")
//        }
        dialogStateViewModel.isShowingDialog.observe(viewLifecycleOwner) {
            isShowAds(!it)
            Log.d("dncAdsHome", "isShowingDialog: Recent $it")
        }
        viewModel.refreshRecent.observe(viewLifecycleOwner) {
            Log.d("dncRefresh", "initView: refresh data --->")
            refreshItems()
        }
        binding.enableLoadData.setOnSafeClick {
            context?.let {
                DialogUtils.showPermissionDialog(
                    parentFragmentManager,
                    done = {
                        it.config.enableLoadData = true
                        it.config.isLoadDataSecondTime = true
                        AdsConfig.postLoadDataTrue()
                        forceRefresh()
                    },
                    cancel = {
                        binding.notAccepLoadingData.visible()
                        binding.mainView.gone()
                    }
                )
            }

        }
        binding.floatingBtnCall.setOnSafeClick {
            Intent(context, DialpadActivity::class.java).apply {
                activityResultLauncher.launch(this)
            }
        }
//        refreshItems()
    }

    override fun getObservable() {
        AdsConfig.isLoadData.observe(viewLifecycleOwner) {
//            if (it == false) {
//                binding.notAccepLoadingData.visible()
//                binding.mainView.gone()
//            } else {
//                if (context?.config?.isLoadDataSecondTime == true) {
//                    Log.d("vtn", "getObservable: =:")
//                    context?.let { it.config.isLoadDataSecondTime = false }
//                    binding.notAccepLoadingData.gone()
//                    binding.mainView.visible()
//                    refreshItems()
//                }
//
//            }
        }
    }


    fun isLoadData() = context?.let { it.config.enableLoadData == true }

    override fun onStop() {
        super.onStop()
        if (recentsAdapter != null) {
            recentsAdapter?.resetAdState()
        }
    }

    fun forceRefresh() {
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            if (context?.config?.isLoadDataSecondTime == true || binding.notAccepLoadingData.isVisible) {
                Log.d("vtn", "getObservable: =:")
                context?.let { it.config.isLoadDataSecondTime = false }
                binding.notAccepLoadingData.gone()
                binding.mainView.visible()
                refreshItems()
            }
        }
    }

    override fun refreshItems(callback: (() -> Unit)?) {
//        recentCallsResult.clear()
        Log.d("dncRefresh", "initView: refresh data 1--->")
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
            return
        }
//        if (allRecentCalls.isNotEmpty()) return
        allRecentCalls.clear()
        recentCallsResult.clear()
        val privateCursor = context?.getMyContactsCursor(false, true)
        val groupSubsequentCalls = context?.config?.groupSubsequentCalls ?: false
        val querySize = allRecentCalls.size.coerceAtLeast(MIN_RECENTS_THRESHOLD)
        context?.let {
            RecentsHelper(it).getRecentCalls(groupSubsequentCalls, querySize) { recents ->
                ContactsHelper(it).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                    val privateContacts = MyContactsContentProvider.getContacts(it, privateCursor)

                    allRecentCalls = recents
                        .setNamesIfEmpty(contacts, privateContacts)
                        .hidePrivateContacts(
                            privateContacts,
                            SMT_PRIVATE in it.baseConfig.ignoredContactSources
                        ).toArrayList()
                    val groupRecentCall = allRecentCalls.groupBy { it.phoneNumber }
                    groupRecentCall.forEach { (s, recentCalls) ->
                        recentCallsResult.add(recentCalls.first())
                    }
                    Log.d("recent", "refreshItems RecentsHelper")
                    Log.d("dncRefresh", "initView: refresh data 2--->")

                    lifecycleScope.launch {
                        val verifiedNumbers = viewModel.getVerifiedNumbers()
                        recentCallsResult.forEach {
                            val verifiedNumber =
                                verifiedNumbers.firstOrNull { verifiedNumber -> verifiedNumber.phoneNumber == it.phoneNumber }
                            if (verifiedNumber != null) {
                                it.verifyStatus = PhoneNumberVerifiedStatusEnum.VERIFIED
                                it.photoUri = verifiedNumber.photoUri
                                it.name = verifiedNumber.firstName
                                it.isVerified = true
                            }
                        }
                        activity?.runOnUiThread {
                            gotRecents(recentCallsResult)
                        }
                    }
                }
            }

        }
    }

    val activityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK || result.data == null) return@registerForActivityResult
            val data: Intent? = result.data
            val contactJson = data?.getStringExtra(KEY_CONTACT)
            val pos = data?.getIntExtra(ProfileActivity.DATA_POSITION, -1) ?: -1

            contactJson?.let {
                verifiedCallViewManager.getContact()
                val contactUpdated = Gson().fromJson(it, Contact::class.java)

                if (contactUpdated != null && pos != -1) {
                    recentsAdapter?.updateItemFromContact(pos, contactUpdated)
                }
            }

//        (activity as? HomeActivity)?.getContact({
//
//        })
        }

    private fun findContactByCall(recentCall: RecentCall): Contact? {
//        return (activity as HomeActivity).cachedContacts.find {
//            it.name == recentCall.name && it.doesHavePhoneNumber(
//                recentCall.phoneNumber
//            )
//        }
        return (activity as HomeActivity).cachedContacts.find {
            it.doesHavePhoneNumber(
                recentCall.phoneNumber
            )
        }
    }

    fun shouldShowAds(list: MutableList<RecentCall>) =
        context?.let { hasNetworkAvailable(it) } == true && context?.let {
            ConsentHelper.getInstance(
                it
            )
        }
            ?.canRequestAds() == true
                && AdsConfig.is_load_native_home && Admob.getInstance().isLoadFullAds && list.isEmpty()
            .not()

    private fun isShowAds(isShow: Boolean) {
        val isCheck = context?.let {
            hasNetworkAvailable(it)
                    && AdsConfig.is_load_native_home
                    && Admob.getInstance().isLoadFullAds
        } ?: false
        recentsAdapter?.isShowAds = isShow && isCheck
    }

    private fun gotRecents(recents: List<RecentCall>) {
        if (recents.isEmpty()) {
            binding.apply {
                recentsPlaceholder.beVisible()
                recentsPlaceholder2.beGoneIf(context?.hasPermission(PERMISSION_READ_CALL_LOG) == true)
                rcvRecentCall.beGone()
//                frAds.gone()
            }
        } else {
//            loadNativeHome()
            binding.apply {
                recentsPlaceholder.beGone()
                recentsPlaceholder2.beGone()
                rcvRecentCall.beVisible()
            }
            var newList = recents.sortedByDescending { it.startTS }.toMutableList()

            val showAds = shouldShowAds(newList)
            if (showAds) {
                val recentCall = RecentCall(
                    id = -1,
                    phoneNumber = "",
                    name = "",
                    photoUri = "",
                    startTS = 0,
                    duration = 0,
                    type = 0,
                    neighbourIDs = mutableListOf(),
                    simID = 0,
                    specificNumber = "",
                    specificType = "",
                    isUnknownNumber = false
                )
                newList.add(0, recentCall)
            }

            if (binding.rcvRecentCall.adapter == null) {
                context?.let { context ->
                    recentsAdapter = RecentCalls2Adapter(
                        activity as BaseSimpleActivity,
                        showAds,
                        binding.rcvRecentCall,
                        this,
                        itemClick = { recentCall, pos ->
                            loadAdsInterHome({
                                val contact = findContactByCall(recentCall as RecentCall)
                                Log.e("dncProfile", "currentContact: ${contact?.name}")
                                if (contact != null) {
                                    val gson = Gson()
                                    val contactJson = gson.toJson(contact)
                                    activityResultLauncher.launch(
                                        ProfileActivity.newIntent(
                                            context,
                                            contactJson,
                                            false,
                                            pos = pos
                                        )
                                    )
                                } else {
                                    val gson = Gson()
                                    val contactJson =
                                        gson.toJson(convertRecentCallToContact(recentCall as RecentCall))
                                    activityResultLauncher.launch(
                                        ProfileActivity.newIntent(
                                            context,
                                            contactJson,
                                            true,
                                            pos = pos
                                        )
                                    )
                                }
                            })
                        },

                        onVerifyPhoneNumber = { position, phone ->
                            viewModel.verifyPhoneNumber(phone).observe(this) {
                                when (it.status) {
                                    Status.LOADING -> {
                                    }

                                    Status.SUCCESS -> {
                                        if (it.data?.appuserresults != null || it.data?.results != null) {
                                            recentsAdapter?.notifyItemChanged(position)
                                            val data = it.data.appuserresults
                                            val result = it.data.results
                                            val recent =
                                                recentsAdapter?.getRecentCalls()?.get(position)
                                            recent?.name =
                                                data?.firstName ?: result?.filteredContactName
                                                        ?: getString(R.string.unknown_caller)
                                            recent?.photoUri = data?.profileUrl ?: ""
                                            recent?.verifyStatus =
                                                PhoneNumberVerifiedStatusEnum.VERIFIED
                                            recent?.isVerified = it.data.appuserresults != null
                                            recent?.isIdentified = true
                                            recentsAdapter?.notifyItemChanged(position)
                                            lifecycleScope.launch {
                                                viewModel.addVerifiedNumber(
                                                    VerifiedNumberEntity(
                                                        phoneNumber = phone,
                                                        firstName = data?.firstName
                                                            ?: result?.filteredContactName
                                                            ?: "",
                                                        lastName = data?.lastName
                                                            ?: result?.filteredContactName
                                                            ?: "",
                                                        photoUri = data?.profileUrl ?: ""
                                                    )
                                                )
                                            }


                                        } else {
                                            recentsAdapter?.getRecentCalls()
                                                ?.get(position)?.verifyStatus =
                                                PhoneNumberVerifiedStatusEnum.VERIFIED
                                            recentsAdapter?.notifyItemChanged(position)
                                        }
                                    }

                                    Status.ERROR -> {

                                    }
                                }

                            }
                        },
                        onClickCall = { recentCall ->
                            val isCheckBlock = context.isNumberBlocked(
                                recentCall.phoneNumber.replace("tel:", ""),
                                context.getBlockedNumbers()
                            )
                            Log.d(
                                "dncBlock",
                                "clickCall: isCheckBlock: $isCheckBlock"
                            )
                            if (isCheckBlock) {
                                context.toast(context.getString(R.string.calling_blocked_number))
                                return@RecentCalls2Adapter
                            }

                            context.launchCallIntent(recentCall.phoneNumber)
                        }
                    )

                    binding.rcvRecentCall.setItemViewCacheSize(50)


                    val decoration = StickyRecyclerHeadersDecoration(recentsAdapter)
                    binding.rcvRecentCall.addItemDecoration(decoration)

                    recentsAdapter!!.registerAdapterDataObserver(object :
                        RecyclerView.AdapterDataObserver() {
                        override fun onChanged() {
                            decoration.invalidateHeaders()
                        }
                    })
                    binding.rcvRecentCall.adapter = recentsAdapter

                    recentsAdapter?.setUpData(newList)
                }


                if (context?.areSystemAnimationsEnabled == true) {
                    binding.rcvRecentCall.scheduleLayoutAnimation()
                }


            } else {
                recentsAdapter?.resetAdState()
                recentsAdapter?.updateItems(recents)
            }
        }
        (activity as? HomeActivity)?.hideLoading()

    }

    fun loadAdsInterHome(nextScreen: () -> Unit) {
        context?.let {
            if (hasNetworkAvailable(it) && ConsentHelper.getInstance(it).canRequestAds()
                && AdsConfig.is_load_inter_home && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(
                    it
                )
            ) {
                val idInterHome = Admob.getInstance().getAdItem("inter_home").ids
                val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
                if (AdsConfig.is_load_native_full_all && Admob.getInstance().isLoadFullAds) {
                    Admob.getInstance()
                        .loadAndShowInterWithNativeFullScreenFromConfig(
                            requireActivity(), "inter_home",
                            "native_full_all", true,
                            object : AdCallback() {
                                override fun onNextAction() {
                                    nextScreen()
                                }

                                override fun onAdFailedToLoad(p0: LoadAdError?) {
                                    nextScreen()

                                }

                                override fun onAdClosed() {
                                    super.onAdClosed()
                                    AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                                }
                            })
                } else {
                    Admob.getInstance()
                        .loadAndShowInterFromConfig(
                            requireActivity(), "inter_home", true,
                            object : AdCallback() {
                                override fun onNextAction() {
                                    nextScreen()
                                }

                                override fun onAdFailedToLoad(p0: LoadAdError?) {
                                    nextScreen()

                                }

                                override fun onAdClosed() {
                                    super.onAdClosed()
                                    AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                                }
                            })
                }

            } else {
                nextScreen()
            }
        }

    }


    fun convertRecentCallToContact(recentCall: RecentCall): Contact? {

        val contactUpdated = context?.getEmptyContact()

        contactUpdated?.name = recentCall.name
        contactUpdated?.photoUri = recentCall.photoUri

        val phoneNumberNew = recentCall.phoneNumber

        contactUpdated?.phoneNumbers?.add(
            com.simplemobiletools.commons.models.PhoneNumber(
                phoneNumberNew,
                2,
                phoneNumberNew,
                phoneNumberNew,
                false
            )
        )

        return contactUpdated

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


    private fun List<RecentCall>.setNamesIfEmpty(
        contacts: List<Contact>,
        privateContacts: List<Contact>
    ): ArrayList<RecentCall> {
        val contactsWithNumbers = contacts.filter { it.phoneNumbers.isNotEmpty() }
        return map { recent ->
            if (recent.phoneNumber == recent.name) {
                val privateContact =
                    privateContacts.firstOrNull { it.doesContainPhoneNumber(recent.phoneNumber) }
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

    fun clearAllRecents() {
        getContextActivity()?.let { context ->
            isShowAds(false)
            ConfirmDialog(
                context,
                context.getString(R.string.txt_confirm_clear_all_recent),
                { isShowAds(true) },
                {
                    context.contentResolver?.delete(
                        android.provider.CallLog.Calls.CONTENT_URI,
                        null,
                        null
                    )

                    allRecentCalls.clear()
                    recentCallsResult.clear()

                    recentsAdapter?.updateItems(emptyList())

                    binding.recentsPlaceholder.beVisible()
                    binding.rcvRecentCall.beGone()
                }
            ).show()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onClearAllRecent(event: ClearAllRecent) {
        clearAllRecents()
    }
}