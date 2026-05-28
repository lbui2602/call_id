package com.callerid.call.blocker.security.ui.home.block

import android.util.Log
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.database.data.BlockedNumberEntity
import com.callerid.call.blocker.security.databinding.FragmentBlockBinding
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.interfaces.RefreshItemsListener
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ui.home.HomeActivity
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
import com.simplemobiletools.commons.extensions.unblockContact
import com.simplemobiletools.commons.extensions.unblockContactWithNumber
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class BlockFragment : BaseFragment<FragmentBlockBinding>(), RefreshItemsListener {
    val viewModel: BlockSpamViewModel by activityViewModels()
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()
    var blocksTemp = mutableListOf<BlockedNumberEntity>()


    lateinit var blockContactAdapter: BlockContactsAdapter

    var isShowAds = false

    override fun getViewBinding(): FragmentBlockBinding {
        return FragmentBlockBinding.inflate(layoutInflater)
    }

    fun isLoadData() = context?.let { it.config.enableLoadData == true }

    override fun onStart() {
        super.onStart()
        if (isLoadData() == false) {
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        } else {
            binding.notAccepLoadingData.gone()
            binding.mainView.visible()
            viewModel.getListBlock()

            if (::blockContactAdapter.isInitialized) {
                if (blockContactAdapter.isAdsLoaded.not()) {
                    blockContactAdapter.loadAdsIfNeeded()
                }
            }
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

    override fun onResume() {
        super.onResume()
        AdsConfig.postLoadData()
    }

    override fun onDestroy() {
        super.onDestroy()
//        EventBus.getDefault().unregister(this)
    }

    fun shouldShowAds(list: ArrayList<BlockedNumberEntity>): Boolean {
        return context?.let { hasNetworkAvailable(it) } == true && context?.let {
            ConsentHelper.getInstance(
                it
            )
        }
            ?.canRequestAds() == true
                && AdsConfig.is_load_native_messag_block && Admob.getInstance().isLoadFullAds && list.isEmpty()
            .not()
    }

    private fun isShowAds(isShow: Boolean) {
        val isCheck = context?.let {
            hasNetworkAvailable(it)
                    && AdsConfig.is_load_native_messag_block
                    && Admob.getInstance().isLoadFullAds
        } ?: false
                && blocksTemp.isEmpty().not()
        blockContactAdapter.isShowAdsHome = isShow && isCheck
    }

    override fun initView() {

        context?.let { cons ->
            blockContactAdapter = BlockContactsAdapter(cons, object : IBlockContactInterface {

                override fun onClickDelete(contact: BlockedNumberEntity) {
                    isShowAds(false)
                    DialogUtils.showDeleteDialog(
                        cons,
                        isShowIcon = false,
                        dismiss = {isShowAds(true)}
                    ) {
                        if (contact.phoneNumber.isNotEmpty()) {
                            if (cons.unblockContactWithNumber(contact.phoneNumber)) {
                                viewModel.deleteBlockContact(contact, {
                                    if (it) {
                                        cons.toast(getString(R.string.success))
                                        lifecycleScope.launch {
                                            withContext(Dispatchers.Main) {
                                                viewModel.getListBlock()
                                            }
                                        }
                                    } else {
                                        cons.toast(getString(R.string.delete_contact_failed))
                                    }

                                })
                            } else {
                                cons.toast(getString(R.string.delete_contact_failed))
                            }

                        } else {
                            cons.toast(getString(R.string.delete_contact_failed))
                        }
                    }
                }

                override fun onClickContact(contact: BlockedNumberEntity) {
//                val gson = Gson()
//                val contactJson = gson.toJson(contact)
//                startActivity(ProfileActivity.newIntent(requireContext(), contactJson))
                }

            })
            blockContactAdapter.setIsBlock(false)
            binding.lvContacts.adapter = blockContactAdapter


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
                        if (cons.addBlockedNumber(number)) {
                            val phoneData = number
                            val name = number
                            val photoUri = ""

                            viewModel.addToBlockList(phoneData, name, photoUri, {
                                when (it) {
                                    StatusBlockSpam.SUCCESS -> {
                                        Log.d("vtn", "addToBlockList: success)")
                                        showToastInBackground(
                                            cons,
                                            getString(R.string.block_contact_success)
                                        )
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
                            cons.toast(getString(R.string.add_failed))
                        }
                    }
                )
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


    override fun getObservable() {
        viewModel.blockList.observe(this) {
            gotBlockList(it as ArrayList<BlockedNumberEntity>)
        }

        AdsConfig.adClickEvent.observe(viewLifecycleOwner) { clicked ->
            if (clicked && isShowAds) {
                blockContactAdapter.notifyItemChanged(0)
            }
        }
        AdsConfig.isLoadData.observe(viewLifecycleOwner) {
//            if (it == false) {
//                binding.notAccepLoadingData.visible()
//                binding.mainView.gone()
//            } else {
//                if (context?.config?.isLoadDataSecondTime == true) {
//                    context?.let { it.config.isLoadDataSecondTime = false }
//
//                    binding.notAccepLoadingData.gone()
//                    binding.mainView.visible()
//                    refreshItems()
//                }
//
//
//            }
        }
    }


    override fun refreshItems(callback: (() -> Unit)?) {

    }

    override fun onStop() {
        super.onStop()
        if (::blockContactAdapter.isInitialized) {
            blockContactAdapter.resetAdState()
        }
    }

    private fun gotBlockList(blockContact: ArrayList<BlockedNumberEntity>) {
        isShowAds = shouldShowAds(blockContact)

        if (blockContact.isEmpty()) {
            binding.apply {
                fragmentPlaceholder.visible()
                lvContacts.beGone()
            }
        } else {
            binding.apply {
                fragmentPlaceholder.beGone()
                lvContacts.beVisible()
            }
            blockContactAdapter.showAds = shouldShowAds(blockContact)
            blockContactAdapter.setData(blockContact)
            blocksTemp.clear()
            blocksTemp.addAll(blockContact)
        }

    }
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    fun getRecentCall(event: GetRecentCallEvent) {
//        refreshItems()
//    }
}