package com.callerid.call.blocker.security.ui.home.block

import android.telephony.PhoneNumberUtils
import android.util.Log
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.database.data.SpamNumberEntity
import com.callerid.call.blocker.security.databinding.FragmentSpamBinding
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.interfaces.RefreshItemsListener
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.StatusBlockSpam
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.showToastInBackground
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.visible
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.addBlockedNumber
import com.simplemobiletools.commons.extensions.beGone
import com.simplemobiletools.commons.extensions.beVisible
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class SpamFragment : BaseFragment<FragmentSpamBinding>(), RefreshItemsListener {
    val viewModel: BlockSpamViewModel by activityViewModels()
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()
    var spamsTemp = mutableListOf<SpamNumberEntity>()


    lateinit var spamContactAdapter: SpamContactsAdapter

    var isShowAds = false

    override fun getViewBinding(): FragmentSpamBinding {
        return FragmentSpamBinding.inflate(layoutInflater)
    }

    override fun onStart() {
        super.onStart()

        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            binding.notAccepLoadingData.gone()
            binding.mainView.visible()
            viewModel.getListSpam()
            if (::spamContactAdapter.isInitialized) {
                if (spamContactAdapter.isAdsLoaded.not()) {
                    spamContactAdapter.loadAdsIfNeeded()
                }
            }
        }

    }


    override fun initView() {
        context?.let { cons ->
            spamContactAdapter = SpamContactsAdapter(cons, object : ISpamContactInterface {
                override fun onClickBlock(contact: SpamNumberEntity) {
                    isShowAds(false)
                    DialogUtils.showDeleteDialog(
                        cons,
                        getString(R.string.block),
                        getString(R.string.do_you_want_block),
                        dismiss = { isShowAds(true) }
                    ) {
                        if (contact.phoneNumber.isNotEmpty()) {
                            val phoneData = contact.phoneNumber
                            val name = contact.name
                            val photoUri = contact.phonePhotoUri

                            viewModel.addToBlockList(phoneData, name, photoUri, {
                                when (it) {
                                    StatusBlockSpam.SUCCESS -> {
                                        Log.d("vtn", "addToBlockList: success)")
                                        showToastInBackground(
                                            cons,
                                            getString(R.string.block_contact_success)
                                        )
                                        //add to update block list
                                        ensureBackgroundThread {
                                            cons.addBlockedNumber(
                                                PhoneNumberUtils.stripSeparators(
                                                    contact.phoneNumber
                                                )
                                            )
                                        }
                                        lifecycleScope.launch {
                                            withContext(Dispatchers.Main) {
                                                viewModel.getListBlock()
                                            }
                                        }
                                    }

                                    StatusBlockSpam.EXIST -> {
                                        Log.d("vtn", "addToBlockList: exst)")
                                        showToastInBackground(
                                            cons,
                                            getString(R.string.contact_already_in_block_list)
                                        )
                                    }

                                    else -> {
                                        Log.d("vtn", "addToBlockList: failed)")
                                        showToastInBackground(
                                            cons,
                                            getString(R.string.block_contact_failed)
                                        )
                                    }
                                }
                            })
                        } else {
                            cons.toast(getString(R.string.block_contact_failed))

                        }
                        isShowAds(true)
                    }
                }

                override fun onClickDelete(contact: SpamNumberEntity) {
                    isShowAds(false)
                    DialogUtils.showDeleteDialog(
                        cons,
                        dismiss = { isShowAds(true) }
                    ) {
                        isShowAds(true)
                        if (contact.phoneNumber.isNotEmpty()) {
                            viewModel.deleteSpamContact(contact, {
                                if (it) {
                                    Log.d("vtn", "deleteSpamContact: success)")
                                    lifecycleScope.launch {
                                        withContext(Dispatchers.Main) {
                                            viewModel.getListBlock()
                                        }
                                    }
                                } else {
                                    Log.d("vtn", "deleteSpamContact: failed)")
                                }
                            })
                        } else {
                            cons.toast(getString(R.string.failed))
                        }

                    }

                }

                override fun onClickContact(contact: SpamNumberEntity) {
//                val gson = Gson()
//                val contactJson = gson.toJson(contact)
//                startActivity(ProfileActivity.newIntent(requireContext(), contactJson))
                }

            })
            spamContactAdapter.setIsBlock(true)
            binding.lvContacts.adapter = spamContactAdapter


            //hide ads when show dialog
//            HomeActivity.isShowingDialog = { isShowing ->
//                isShowAds(!isShowing)
//            }

            dialogStateViewModel.isShowingDialog.observe(this) {
                isShowAds(!it)
            }

            binding.floatingBtnCall.setOnClickListener {
                isShowAds(false)
                DialogUtils.showAddDialog(
                    cons,
                    parentFragmentManager,
                    cancel = { isShowAds(true) },
                    done = { number ->
                        viewModel.addToSpamList(
                            phoneData = number,
                            name = number,
                            phonePhoto = "",
                            {
                                when (it) {
                                    StatusBlockSpam.SUCCESS -> {
                                        Log.d("vtn", "addToSpamList: success)")
                                        showToastInBackground(cons, getString(R.string.success))
                                        lifecycleScope.launch {
                                            withContext(Dispatchers.Main) {
                                                viewModel.getListSpam()
                                            }
                                        }


                                    }

                                    StatusBlockSpam.EXIST -> {
                                        Log.d("vtn", "addToSpamList: exst)")
                                        showToastInBackground(
                                            cons,
                                            getString(R.string.contact_already_in_spam_list)
                                        )
                                    }

                                    else -> {
                                        Log.d("vtn", "addToSpamList: failed)")
                                        showToastInBackground(cons, getString(R.string.failed))
                                    }
                                }
                            })

                    })
            }
        }
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            binding.notAccepLoadingData.gone()
            binding.mainView.visible()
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

    fun isLoadData() = context?.let { it.config.enableLoadData == true }

    override fun getObservable() {
        viewModel.spamList.observe(this) {
            gotSpamList(it as ArrayList<SpamNumberEntity>)
        }
        AdsConfig.adClickEvent.observe(viewLifecycleOwner) { clicked ->
            if (clicked && isShowAds) {
                spamContactAdapter.notifyItemChanged(0)
            }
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
//                    refreshItems()
//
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
                refreshItems()
            }
        }
    }

    override fun refreshItems(callback: (() -> Unit)?) {
//        viewModel.getListSpam()
    }

    override fun onResume() {
        super.onResume()
//        AdsConfig.postLoadData()
    }

    override fun onStop() {
        super.onStop()
        if (::spamContactAdapter.isInitialized) {
            spamContactAdapter.resetAdState()
        }
    }

    private fun gotSpamList(blockContact: ArrayList<SpamNumberEntity>) {
        isShowAds = shouldShowAds(blockContact)
        if (blockContact.isEmpty()) {
            binding.apply {
                fragmentPlaceholder.beVisible()
                lvContacts.beGone()
            }
        } else {
            binding.apply {
                fragmentPlaceholder.beGone()
                lvContacts.beVisible()
            }
            spamContactAdapter.showAds = shouldShowAds(blockContact)
            spamContactAdapter.setData(blockContact)
            spamsTemp.clear()
            spamsTemp.addAll(blockContact)

        }
    }

    fun shouldShowAds(list: ArrayList<SpamNumberEntity>): Boolean {
        return context?.let { hasNetworkAvailable(it) } == true
                && context?.let { ConsentHelper.getInstance(it).canRequestAds() } == true
                && AdsConfig.is_load_native_messag_block && Admob.getInstance().isLoadFullAds
                && list.isEmpty().not()

    }

    private fun isShowAds(isShow: Boolean) {
        val isCheck = context?.let {
            hasNetworkAvailable(it)
                    && AdsConfig.is_load_native_messag_block
                    && Admob.getInstance().isLoadFullAds
        } ?: false
                && spamsTemp.isEmpty().not()
        spamContactAdapter.isShowAdsHome = isShow && isCheck
    }
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    fun getRefreshList(event: GetSpamCallEvent) {
//        refreshItems()
//    }
}