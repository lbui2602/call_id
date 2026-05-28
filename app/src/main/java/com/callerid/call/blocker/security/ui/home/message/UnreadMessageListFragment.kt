package com.callerid.call.blocker.security.ui.home.message

import android.app.Activity.RESULT_OK
import android.app.role.RoleManager
import android.content.Intent
import android.provider.Telephony
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentUnreadMessageListBinding
import com.callerid.call.blocker.security.dialog.DialogRequestDefaultSms
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.extensions.toArrayList
import com.callerid.call.blocker.security.helpers.THREAD_ID
import com.callerid.call.blocker.security.helpers.THREAD_IMAGE
import com.callerid.call.blocker.security.helpers.THREAD_PHONE_NUMBER
import com.callerid.call.blocker.security.helpers.THREAD_TITLE
import com.callerid.call.blocker.security.models.GrantedSMSPermissionEvent
import com.callerid.call.blocker.security.models.RefreshMessages
import com.callerid.call.blocker.security.models.message.Conversation
import com.callerid.call.blocker.security.repository.MessageRepository
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.visible
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.extensions.areSystemAnimationsEnabled
import com.simplemobiletools.commons.extensions.hideKeyboard
import com.simplemobiletools.commons.helpers.PERMISSION_READ_CONTACTS
import com.simplemobiletools.commons.helpers.PERMISSION_READ_SMS
import com.simplemobiletools.commons.helpers.PERMISSION_SEND_SMS
import com.simplemobiletools.commons.helpers.WAS_PROTECTION_HANDLED
import com.simplemobiletools.commons.helpers.isQPlus
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
class UnreadMessageListFragment : BaseFragment<FragmentUnreadMessageListBinding>() {
    val viewModel: MessageViewModel by viewModels()
    private val MAKE_DEFAULT_APP_REQUEST = 1


    @Inject
    lateinit var messageRepository: MessageRepository

    private val smsDefaultRequestLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                askPermissions()
                binding.notDefaultSmsLayout.isVisible = false
                EventBus.getDefault().post(GrantedSMSPermissionEvent(1))
            } else {
                binding.notDefaultSmsLayout.isVisible = true
            }
        }

    override fun getViewBinding(): FragmentUnreadMessageListBinding {
        return FragmentUnreadMessageListBinding.inflate(layoutInflater)
    }

    override fun initView() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        loadMessages()
        binding.conversationsFab.setOnClickListener {
            launchNewConversation()
        }
        binding.enableSmsButton.setOnClickListener {
            activity?.let {
                val dialogRequestDefaultSms = DialogRequestDefaultSms(it) {
                    if (isQPlus()) {
                        val roleManager = context?.getSystemService(RoleManager::class.java)
                        val intent = roleManager?.createRequestRoleIntent(RoleManager.ROLE_SMS)
                        smsDefaultRequestLauncher.launch(intent)
                    } else {
                        val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
                        intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context?.packageName)
                        startActivityForResult(intent, MAKE_DEFAULT_APP_REQUEST)
                    }

                }
                dialogRequestDefaultSms.show()
            }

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
                        binding.mainView.gone() }
                )
            }

        }

    }
    fun isLoadData() =  context?.let { it.config.enableLoadData == true }
    fun isLoadDataSecond() =  context?.let { it.config.isLoadDataSecondTime == true }

    override fun getObservable() {
        viewModel.conversations.observe(this) {
            if (it.isNullOrEmpty()) {
                binding.noConversationsPlaceholder.isVisible = true
                binding.noConversationsPlaceholder2.isVisible = true
            } else {
                binding.noConversationsPlaceholder.isVisible = false
                binding.noConversationsPlaceholder2.isVisible = false
                getOrCreateConversationsAdapter().apply {
                    val unreadConversations = mutableListOf<Conversation>()
                    unreadConversations.addAll(it.filter { it.read == false })
                    updateConversations(unreadConversations.toArrayList())
                    updateDrafts()
                }
            }
        }
        AdsConfig.isLoadData.observe(viewLifecycleOwner) {
//            if (it == false) {
//                binding.notAccepLoadingData.visible()
//                binding.mainView.gone()
//            } else {
//                if (isLoadDataSecond() == true){
//                    context?.let { it.config.isLoadDataSecondTime = false }
//                    binding.notAccepLoadingData.gone()
//                    binding.mainView.visible()
//                    getOrCreateConversationsAdapter().apply {
//                        updateDrafts()
//                    }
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
            if (isLoadDataSecond() == true || binding.notAccepLoadingData.isVisible){
                context?.let { it.config.isLoadDataSecondTime = false }
                binding.notAccepLoadingData.gone()
                binding.mainView.visible()
                getOrCreateConversationsAdapter().apply {
                    updateDrafts()
                }
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String?>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == MAKE_DEFAULT_APP_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == RESULT_OK) {
                askPermissions()
                binding.notDefaultSmsLayout.isVisible = false
                EventBus.getDefault().post(GrantedSMSPermissionEvent(1))
            } else {
                binding.notDefaultSmsLayout.isVisible = true
            }
        }
    }

    private fun getOrCreateConversationsAdapter(): ConversationsAdapter {
        var currAdapter = binding.conversationsList.adapter
        if (currAdapter == null) {
            activity?.hideKeyboard()
            currAdapter = ConversationsAdapter(
                activity = activity as BaseSimpleActivity,
                recyclerView = binding.conversationsList,
                onRefresh = { notifyDatasetChanged() },
                itemClick = { handleConversationClick(it) },
                messageRepository
            )

            binding.conversationsList.adapter = currAdapter
            if (context?.areSystemAnimationsEnabled == true) {
                binding.conversationsList.scheduleLayoutAnimation()
            }
        }
        return currAdapter as ConversationsAdapter
    }

    private fun notifyDatasetChanged() {
        getOrCreateConversationsAdapter().notifyDataSetChanged()
    }

    private fun launchNewConversation() {
        activity?.hideKeyboard()
        Intent(activity, NewConversationActivity::class.java).apply {
            startActivity(this)
        }
    }

    private fun handleConversationClick(any: Any) {
        Intent(activity, ThreadActivity::class.java).apply {
            val conversation = any as Conversation
            putExtra(THREAD_ID, conversation.threadId)
            putExtra(THREAD_TITLE, conversation.title)
            putExtra(THREAD_IMAGE, conversation.photoUri)
            putExtra(THREAD_PHONE_NUMBER, conversation.phoneNumber)
            putExtra(WAS_PROTECTION_HANDLED, true)
            startActivity(this)
        }
    }

    private fun loadMessages() {
        if (isQPlus()) {
            val roleManager = context?.getSystemService(RoleManager::class.java)
            if (roleManager!!.isRoleAvailable(RoleManager.ROLE_SMS)) {
                if (roleManager.isRoleHeld(RoleManager.ROLE_SMS)) {
                    binding.notDefaultSmsLayout.isVisible = false
                    askPermissions()
                } else {
//                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
//                    startActivityForResult(intent, MAKE_DEFAULT_APP_REQUEST)
                    binding.notDefaultSmsLayout.isVisible = true
                }
            } else {
                activity?.finish()
            }
        } else {
            if (Telephony.Sms.getDefaultSmsPackage(activity) == context?.packageName) {
                askPermissions()
            } else {
//                val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
//                intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, context?.packageName)
//                startActivityForResult(intent, MAKE_DEFAULT_APP_REQUEST)
                binding.notDefaultSmsLayout.isVisible = true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AdsConfig.postLoadData()

        if (isLoadData() == false){
            binding.notAccepLoadingData.visible()
            binding.mainView.gone()
        }else{
            binding.notAccepLoadingData.gone()
            binding.mainView.visible()
            getOrCreateConversationsAdapter().apply {
                updateDrafts()
            }
        }

    }

    private fun askPermissions() {
        (activity as BaseSimpleActivity).handlePermission(PERMISSION_READ_SMS) {
            if (it) {
                (activity as BaseSimpleActivity).handlePermission(PERMISSION_SEND_SMS) {
                    if (it) {
                        (activity as BaseSimpleActivity).handlePermission(PERMISSION_READ_CONTACTS) {
                            (activity as BaseSimpleActivity).handleNotificationPermission { granted ->
                                if (!granted) {
//                                    PermissionRequiredDialog(
//                                        activity = this,
//                                        textId = com.simplemobiletools.commons.R.string.allow_notifications_incoming_messages,
//                                        positiveActionCallback = { openNotificationSettings() })
                                }
                            }

                            viewModel.getCachedConversations()

                        }
                    } else {
                        activity?.finish()
                    }
                }
            } else {
                activity?.finish()
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun refreshMessages(event: RefreshMessages) {
        loadMessages()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun grantedSmsPermission(event: GrantedSMSPermissionEvent) {
        if (event.position != 1) {
            binding.notDefaultSmsLayout.isVisible = false
            askPermissions()
        }
    }

}