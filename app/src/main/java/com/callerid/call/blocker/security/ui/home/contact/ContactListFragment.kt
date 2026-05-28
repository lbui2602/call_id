package com.callerid.call.blocker.security.ui.home.contact

import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentContactListBinding
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.launchCallIntent
import com.callerid.call.blocker.security.extensions.toArrayList
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity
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
import com.simplemobiletools.commons.extensions.beGone
import com.simplemobiletools.commons.extensions.beVisible
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.normalizePhoneNumber
import com.simplemobiletools.commons.extensions.normalizeString
import com.simplemobiletools.commons.helpers.getProperText
import com.simplemobiletools.commons.models.contacts.Contact
import com.timehop.stickyheadersrecyclerview.StickyRecyclerHeadersDecoration
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ContactListFragment : BaseFragment<FragmentContactListBinding>() {
    private var allContacts = ArrayList<Contact>()
    lateinit var contactsAdapter: ContactsAdapter
    val viewModel: ContactsViewModel by viewModels()
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()
    override fun getViewBinding(): FragmentContactListBinding {
        return FragmentContactListBinding.inflate(layoutInflater)
    }

    @Inject
    lateinit var verifiedCallViewManager: VerifiedCallViewManager
    override fun initView() {
        context?.let {
            if (isLoadData() == false) {
                binding.notAccepLoadingData.visible()
                binding.mainView.gone()
            } else {
                binding.notAccepLoadingData.gone()
                binding.mainView.visible()
            }
            contactsAdapter = ContactsAdapter(it, object : IContactInterface {
                override fun onClickFavourite(contact: Contact) {

                }

                override fun onClickCall(contact: Contact) {
                    val number = contact.phoneNumbers.firstOrNull()
                    if (number != null) {
                        activity?.launchCallIntent(number.normalizedNumber)
                    }
                }

                override fun onClickContact(contact: Contact) {
                    loadAdsInterHome({
                        val gson = Gson()
                        val contactJson = gson.toJson(contact)
                        context?.let {
                            activityResultLauncher.launch(ProfileActivity.newIntent(it, contactJson, false))
                        }
                    })


                }

            })
        }

        contactsAdapter.setFavourite(false)
        val decoration = StickyRecyclerHeadersDecoration(contactsAdapter)
        binding.lvContacts.addItemDecoration(decoration)

        contactsAdapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onChanged() {
                decoration.invalidateHeaders()
            }
        })
        binding.lvContacts.adapter = contactsAdapter

//        HomeActivity.isShowingDialog = { isShowing ->
//            isShowAds(!isShowing)
//        }

        dialogStateViewModel.isShowingDialog.observe(this){
            isShowAds(!it)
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

    }

    fun forceRefresh() {
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            if (context?.config?.isLoadDataSecondTime == true || binding.notAccepLoadingData.isVisible) {
                context?.let { it.config.isLoadDataSecondTime = false }
                binding.notAccepLoadingData.gone()
                binding.mainView.visible()
                viewModel.getContact()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            binding.notAccepLoadingData.gone()
            binding.mainView.visible()
            viewModel.getContact()
            if (::contactsAdapter.isInitialized) {
                contactsAdapter.loadAdsIfNeeded()
            }
        }


    }

    override fun onResume() {
        super.onResume()
        AdsConfig.postLoadData()
    }

    override fun onStop() {
        super.onStop()
        if (::contactsAdapter.isInitialized) {
            contactsAdapter.resetAdState()
        }
    }


    private fun loadAdsInterHome(nextScreen: () -> Unit) {
        context?.let {
            if (context?.let { hasNetworkAvailable(it) } == true && context?.let {
                    ConsentHelper.getInstance(it).canRequestAds()
                } == true
                && AdsConfig.is_load_inter_home && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(it)
            ) {
                val idInterHome = Admob.getInstance().getAdItem("inter_home").ids
                val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
                if (AdsConfig.is_load_native_full_all && Admob.getInstance().isLoadFullAds) {
                    Admob.getInstance()
                        .loadAndShowInterWithNativeFullScreenFromConfig(
                            requireActivity(), "inter_home", "native_full_all", true,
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


    val activityResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        viewModel.getContact()
        verifiedCallViewManager.getContact()
    }

    override fun getObservable() {
        viewModel.contacts.observe(this) {
            allContacts.clear()
            allContacts.addAll(it)
            gotContacts(allContacts)

        }

        AdsConfig.isLoadData.observe(viewLifecycleOwner) {
//            if (it == false) {
//                binding.notAccepLoadingData.visible()
//                binding.mainView.gone()
//            } else {
//                if (context?.config?.isLoadDataSecondTime == true) {
//                    context?.let { it.config.isLoadDataSecondTime = false }
//                    binding.notAccepLoadingData.gone()
//                    binding.mainView.visible()
//                    viewModel.getContact()
//                }
//            }
        }
    }

    fun isLoadData() = context?.let { it.config.enableLoadData == true }
    private fun gotContacts(contacts: ArrayList<Contact>) {
        if (contacts.isEmpty()) {
            binding.apply {
//                frAds.gone()
                fragmentPlaceholder.beVisible()
                fragmentPlaceholder2.beVisible()
                lvContacts.beGone()
            }
        } else {
            binding.apply {
                fragmentPlaceholder.beGone()
                fragmentPlaceholder2.beGone()
                lvContacts.beVisible()
            }
//            loadNativeHome()
            contactsAdapter.isShowAdsHome = shouldShowAds(contacts) == true
            val sortedContacts = contacts.sortedBy { it.getNameToDisplay().uppercase() }.toArrayList()
            contactsAdapter.setData(sortedContacts)

        }
        (activity as? HomeActivity)?.hideLoading()
    }

    fun shouldShowAds(list: MutableList<Contact>) = context?.let {
        hasNetworkAvailable(it) && ConsentHelper.getInstance(it)
            .canRequestAds() && AdsConfig.is_load_native_home && Admob.getInstance().isLoadFullAds && list.isEmpty()
            .not()
    }

    private fun isShowAds(isShow: Boolean) {
        val isCheck = context?.let {
            hasNetworkAvailable(it)
                    && AdsConfig.is_load_native_home
                    && Admob.getInstance().isLoadFullAds
        } ?: false
        contactsAdapter.isShowAdsHome = isShow && isCheck
    }


    override fun onSearchQueryChanged(text: String) {
        if (text.isNotEmpty()) {
            val shouldNormalize = text.normalizeString() == text
            val filtered = allContacts.filter {
                getProperText(it.getNameToDisplay(), shouldNormalize).contains(text, true) ||
                        getProperText(it.nickname, shouldNormalize).contains(text, true) ||
                        it.phoneNumbers.any {
                            text.normalizePhoneNumber()
                                .isNotEmpty() && it.normalizedNumber.contains(text.normalizePhoneNumber(), true)
                        } ||
                        it.emails.any { it.value.contains(text, true) } ||
                        it.addresses.any { getProperText(it.value, shouldNormalize).contains(text, true) } ||
                        it.IMs.any { it.value.contains(text, true) } ||
                        getProperText(it.notes, shouldNormalize).contains(text, true) ||
                        getProperText(it.organization.company, shouldNormalize).contains(text, true) ||
                        getProperText(it.organization.jobPosition, shouldNormalize).contains(text, true) ||
                        it.websites.any { it.contains(text, true) }
            } as ArrayList

            filtered.sortBy {
                val nameToDisplay = it.getNameToDisplay()
                !getProperText(nameToDisplay, shouldNormalize).startsWith(text, true) && !nameToDisplay.contains(
                    text,
                    true
                )
            }

            binding.fragmentPlaceholder.beVisibleIf(filtered.isEmpty())
            contactsAdapter.isShowAdsHome = shouldShowAds(filtered) == true
            contactsAdapter.setData(filtered)
        } else {
            contactsAdapter.isShowAdsHome = shouldShowAds(allContacts) == true
            contactsAdapter.setData(allContacts)
        }
    }

}