package com.callerid.call.blocker.security.ui.home.call

import android.content.Intent
import android.util.Log
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentFavoriteBinding
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.launchCallIntent
import com.callerid.call.blocker.security.extensions.setContactFavorite
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ui.home.DialpadActivity
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.home.contact.ContactsViewModel
import com.callerid.call.blocker.security.ui.profile.ProfileActivity
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.toast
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
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FavoriteFragment : BaseFragment<FragmentFavoriteBinding>() {
    lateinit var favoriteAdapter: FavouriteAdapter
    private var allContacts = arrayListOf<Contact>()
    val viewModel: ContactsViewModel by viewModels()
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()
    override fun getViewBinding(): FragmentFavoriteBinding {
        return FragmentFavoriteBinding.inflate(layoutInflater)
    }

    override fun initView() {
//        if ((requireActivity() as? HomeActivity)?.cachedContacts?.isNotEmpty() == true){
//            allContacts.clear()
//            allContacts.addAll((requireActivity() as? HomeActivity)?.cachedContacts ?: emptyList())
//        }

        context?.let {
            favoriteAdapter = FavouriteAdapter(it, object : IFavouriteInterface {
                override fun onClickFavourite(contact: Contact) {
                    if (it.setContactFavorite(contact.contactId.toLong(), false)) {
                        it.toast(getString(R.string.success))
                        viewModel.getFavorites()
                    } else {
                        it.toast(getString(R.string.failed))
                    }
                }

                override fun onClickCall(contact: Contact) {
                    val number = contact.phoneNumbers.firstOrNull()
                    if (number != null) {
                        it.launchCallIntent(number.normalizedNumber)
                    }
                }

                override fun onClickContact(contact: Contact) {
                    loadAdsInterHome {
                        val gson = Gson()
                        val contactJson = gson.toJson(contact)
                        startActivity(
                            ProfileActivity.newIntent(
                                it,
                                contactJson,
                                false,
                                isFavourite = true
                            )
                        )
                    }
                }


            })
        }


        favoriteAdapter.setFavourite(true)
        binding.lvContacts.adapter = favoriteAdapter
//        gotContacts(allContacts)

        HomeActivity.isShowingDialog = { isShowing ->
            isShowAds(!isShowing)
        }

        dialogStateViewModel.isShowingDialog.observe(this){
            isShowAds(!it)
        }

        binding.floatingBtnCall.setOnSafeClick {
            startActivity(Intent(context, DialpadActivity::class.java).apply {
            })
        }

        binding.enableLoadData.setOnSafeClick {
            context?.let {
                DialogUtils.showPermissionDialog(
                    parentFragmentManager,
                    done = {
                        it.config.enableLoadData = true
                        it.config.isLoadDataSecondTime = true
                        AdsConfig.postLoadDataTrue()
                        binding.notAccepLoadingData.gone()
                        binding.mainView.visible()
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

    fun isLoadData() = context?.let { it.config.enableLoadData == true }
    override fun onStart() {
        super.onStart()
        if (isLoadData() == false) {
            if (isLoadData() == false) {
                binding.notAccepLoadingData.visible()
                binding.mainView.gone()
            } else {
                binding.notAccepLoadingData.gone()
                binding.mainView.visible()
            }

        } else {
            Log.d("vtn", "onStart: =:")
            viewModel.getFavorites()
            if (::favoriteAdapter.isInitialized) {
                favoriteAdapter.loadAdsIfNeeded()
            }
        }

    }

    override fun onResume() {
        super.onResume()
        AdsConfig.postLoadData()
    }


    override fun onStop() {
        super.onStop()
        if (::favoriteAdapter.isInitialized) {
            favoriteAdapter.resetAdState()
        }
    }

    private fun loadAdsInterHome(nextScreen: () -> Unit) {
        context?.let {
            if (hasNetworkAvailable(it) && ConsentHelper.getInstance(it)
                    .canRequestAds() && AdsConfig.is_load_inter_home && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(
                    it
                )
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

    override fun getObservable() {
        viewModel.favorites.observe(viewLifecycleOwner) {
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
//                    Log.d("vtn", "onStart: =:")
//                    context?.let { it.config.isLoadDataSecondTime = false }
//
//                    binding.notAccepLoadingData.gone()
//                    binding.mainView.visible()
//                    viewModel.getFavorites()
//                }
//
//            }
        }
    }

    fun forceRefresh() {
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            Log.d("vtn", "forceRefresh: =:")
            if (context?.config?.isLoadDataSecondTime == true || binding.notAccepLoadingData.isVisible) {
                context?.let { it.config.isLoadDataSecondTime = false }
                binding.notAccepLoadingData.gone()
                binding.mainView.visible()
                viewModel.getFavorites()
            }
        }
    }

    private fun gotContacts(contacts: ArrayList<Contact>) {

        if (contacts.isEmpty()) {
            binding.apply {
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
            favoriteAdapter.isShowAdsHome = shoudShowAds(contacts) == true
            favoriteAdapter.setData(contacts)

        }
        (activity as? HomeActivity)?.hideLoading()
    }

    fun shoudShowAds(list: MutableList<Contact>) = context?.let {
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
        favoriteAdapter.isShowAdsHome = isShow && isCheck
    }


    override fun onSearchQueryChanged(text: String) {
        if (text.isNotEmpty()) {
            val shouldNormalize = text.normalizeString() == text
            val filtered = allContacts.filter {
                getProperText(it.getNameToDisplay(), shouldNormalize).contains(text, true) ||
                        getProperText(it.nickname, shouldNormalize).contains(text, true) ||
                        it.phoneNumbers.any {
                            text.normalizePhoneNumber()
                                .isNotEmpty() && it.normalizedNumber.contains(
                                text.normalizePhoneNumber(),
                                true
                            )
                        } ||
                        it.emails.any { it.value.contains(text, true) } ||
                        it.addresses.any {
                            getProperText(it.value, shouldNormalize).contains(
                                text,
                                true
                            )
                        } ||
                        it.IMs.any { it.value.contains(text, true) } ||
                        getProperText(it.notes, shouldNormalize).contains(text, true) ||
                        getProperText(it.organization.company, shouldNormalize).contains(
                            text,
                            true
                        ) ||
                        getProperText(it.organization.jobPosition, shouldNormalize).contains(
                            text,
                            true
                        ) ||
                        it.websites.any { it.contains(text, true) }
            } as kotlin.collections.ArrayList

            filtered.sortBy {
                val nameToDisplay = it.getNameToDisplay()
                !getProperText(nameToDisplay, shouldNormalize).startsWith(
                    text,
                    true
                ) && !nameToDisplay.contains(
                    text,
                    true
                )
            }

            binding.fragmentPlaceholder.beVisibleIf(filtered.isEmpty())
            favoriteAdapter.isShowAdsHome = shoudShowAds(filtered) == true
            favoriteAdapter.setData(filtered)
        } else {
            favoriteAdapter.isShowAdsHome = shoudShowAds(allContacts) == true
            favoriteAdapter.setData(allContacts)
        }
    }
}