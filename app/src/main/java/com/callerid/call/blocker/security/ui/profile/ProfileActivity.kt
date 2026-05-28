package com.callerid.call.blocker.security.ui.profile

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityProfileBinding
import com.callerid.call.blocker.security.extensions.getThreadId
import com.callerid.call.blocker.security.extensions.setContactFavorite
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.THREAD_ATTACHMENT_URI
import com.callerid.call.blocker.security.helpers.THREAD_ATTACHMENT_URIS
import com.callerid.call.blocker.security.helpers.THREAD_ID
import com.callerid.call.blocker.security.helpers.THREAD_IMAGE
import com.callerid.call.blocker.security.helpers.THREAD_NUMBER
import com.callerid.call.blocker.security.helpers.THREAD_TEXT
import com.callerid.call.blocker.security.helpers.THREAD_TITLE
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.home.message.ThreadActivity
import com.callerid.call.blocker.security.ui.profile.edit.EditProfileCallActivity
import com.callerid.call.blocker.security.ui.profile.history.HistoryCallActivity
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.StatusBlockSpam
import com.callerid.call.blocker.security.ultil.Utils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.popup.PopupUtil
import com.callerid.call.blocker.security.ultil.setBackGroundDrawable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.showToastInBackground
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.LoadAdError
import com.google.gson.Gson
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.blockContact
import com.simplemobiletools.commons.extensions.getBlockedNumbers
import com.simplemobiletools.commons.extensions.hideKeyboard
import com.simplemobiletools.commons.extensions.isNumberBlocked
import com.simplemobiletools.commons.extensions.launchCallIntent
import com.simplemobiletools.commons.extensions.toast
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProfileActivity : BaseActivity<ActivityProfileBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    val viewModel: ProfileViewModel by viewModels()
    private var dataProfile: Contact? = null

    lateinit var historyCallAdapter: HistoryCallAdapter
    var isEdit = false
    var isFavourite = false
    var isNewContact = false
    var isBackHome = true
    private var popupWindow: PopupWindow? = null
    var listHistory = mutableListOf<RecentCall>()
    var listHistoryFull = mutableListOf<RecentCall>()
    var numberContact: String = ""
    var numberPos = 0

    private var allContacts = ArrayList<Contact>()

    override fun setBinding(layoutInflater: LayoutInflater): ActivityProfileBinding {
        return ActivityProfileBinding.inflate(layoutInflater)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        Log.d("dncProfile", "onWindowFocusChanged: isFocus = $hasFocus")
        isShowAds(hasFocus)
    }

    override fun initView() {
        AdsConfig.loadBanner(this@ProfileActivity, binding.banner, binding.shimmer as ViewGroup)

        if (intent != null) {
            val gson = Gson()
            val contactJson = intent.getStringExtra(DATA_CONTACT)
            isNewContact = intent.getBooleanExtra(IS_NEW_CONTACT, false)
            isBackHome = intent.getBooleanExtra(IS_BACK_HOME, true)
            numberPos = intent.getIntExtra(DATA_POSITION, 0)
            dataProfile = gson.fromJson(contactJson, Contact::class.java)


//            binding.tabFavourite.isEnabled = !isNewContact

            if (dataProfile != null) {
                viewModel.getRecentCall(dataProfile!!.name)
                isFavourite = (dataProfile?.starred == 1)
            }
            val number = dataProfile?.phoneNumbers?.firstOrNull()
            if (number != null) {
                numberContact = number.value
                viewModel.checkNumberSpamExist(number.value)
            }

        } else {
            finish()
            return
        }
//        binding.tabWhatsapp.isEnabled = isWhatsAppInstalled(this@ProfileActivity)

        pushAdsToView()
        setUpData()
        initEvent()
        setListeners()
        getObservable()
        viewModel.getContact()
    }

    override fun onStart() {
        super.onStart()

    }

    override fun onBackPressed() {
        loadAdsInterBack()
    }

    private fun findContactByCall(contact: Contact?): Contact? {
        return allContacts.find {
//            it.name == contact?.name && it.doesHavePhoneNumber(
//                numberContact
//            )
            it.doesHavePhoneNumber(
                numberContact
            )
        }
    }

    private fun setUpData() {
        if (dataProfile != null) {
            setUpViewFavourite()
            binding.imgCheck.gone()
            binding.ivEdit.isVisible = !isNewContact

            if (dataProfile!!.photoUri.isBlank()) {
                SimpleContactsHelper(binding.root.context).loadContactImage(
                    dataProfile!!.photoUri,
                    binding.imgAvatarContact,
                    dataProfile!!.getNameToDisplay()
                )
            } else {
                Glide.with(this)
                    .load(dataProfile!!.photoUri)
                    .into(binding.imgAvatarContact)
            }
            if (dataProfile?.websites?.isEmpty() == true) {
                binding.tvWebSearch.gone()
            } else {
                binding.tvWebSearch.visible()
            }


            binding.tvContactName.text = dataProfile!!.name
            Log.e("dncProfile", "ProfileContact: ${dataProfile!!.name}")
            val numberContact = dataProfile?.phoneNumbers?.firstOrNull()
            if (numberContact != null) {
                binding.tvContactNumber.text = numberContact.value
            } else {
                binding.tvContactNumber.text = ""
            }
            //note
            binding.tvNoteNetwork.text = dataProfile!!.notes

            binding.tvContactAddress.text = dataProfile!!.addresses.firstOrNull()?.value
            binding.tvContactNetwork.text = dataProfile!!.emails.firstOrNull()?.value


            //favourite
//            if (dataProfile.favourite){
//                binding.imgFavourite.setImageResource(R.drawable.ic_favourite_gray_bg))
//            }else{
//                binding.imgFavourite.setImageResource(R.drawable.ic_favourite_gray_bg_not_select)
//            }

            //adapter
            historyCallAdapter = HistoryCallAdapter(this@ProfileActivity)
            val layoutManager = LinearLayoutManager(this@ProfileActivity, LinearLayoutManager.VERTICAL, false)
            binding.rcvCallHistory.layoutManager = layoutManager
            binding.rcvCallHistory.adapter = historyCallAdapter

        } else {
            toast(getString(R.string.unknown_error_occurred_sending_message))
            finish()
        }
    }

    fun setUpViewFavourite() {
        if (isFavourite) {
            binding.imgFavourite.setImageResource(R.drawable.ic_favourite_gray_bg_selected)
        } else {
            binding.imgFavourite.setImageResource(R.drawable.ic_favourite_gray_bg_not_select)
        }

    }

    private fun setListeners() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }


        setUpPopupMore()


        binding.apply {


            binding.ivEdit.setOnSafeClick {
                val gson = Gson()
                val contactJson = gson.toJson(dataProfile)
                activityResultLauncher.launch(
                    EditProfileCallActivity.newIntent(
                        this@ProfileActivity,
                        contactJson,
                        isNewContact
                    )
                )
            }

            tabFavourite.setOnSafeClick {
                if (dataProfile != null) {
                    if (!isNewContact) {
                        if (setContactFavorite(dataProfile!!.contactId.toLong(), !isFavourite)) {
                            isFavourite = !isFavourite
                            setUpViewFavourite()
                            toast(getString(R.string.success))
                        } else {
                            toast(getString(R.string.failed))
                        }
                    } else {
                        toast(getString(R.string.please_add_to_contact))
                    }

                }
            }
            tabSpam.setOnSafeClick {
                if (dataProfile != null) {
                    DialogUtils.showBlockContactDialog(
                        this@ProfileActivity,
                        resources.getString(R.string.spam),
                        resources.getString(R.string.do_you_want_set_spam),
                    ) {
                        viewModel.addToSpamList(dataProfile!!, {
                            when (it) {
                                StatusBlockSpam.SUCCESS -> {

                                    Log.d("vtn", "addToSpamList: success)")
                                    showToastInBackground(this@ProfileActivity, getString(R.string.success))

                                    viewModel.checkNumberSpamExist(numberContact)

                                }

                                StatusBlockSpam.EXIST -> {
                                    Log.d("vtn", "addToSpamList: exist)")
                                    showToastInBackground(
                                        this@ProfileActivity,
                                        getString(R.string.contact_already_in_spam_list)
                                    )
                                }

                                else -> {
                                    Log.d("vtn", "addToSpamList: failed)")
                                    showToastInBackground(this@ProfileActivity, getString(R.string.failed))

                                }
                            }
                        })
                    }
                } else {
                    toast(getString(R.string.failed))
                }
            }

            tabBlock.setOnSafeClick {
                if (dataProfile != null) {
                    DialogUtils.showBlockContactDialog(
                        this@ProfileActivity,
                        resources.getString(R.string.block),
                        resources.getString(R.string.do_you_want_block),
                    ) {
                        if (blockContact(dataProfile!!)) {
                            viewModel.addToBlockList(dataProfile!!, {
                                when (it) {
                                    StatusBlockSpam.SUCCESS -> {
                                        Log.d("vtn", "addToBlockList: success")
                                        showToastInBackground(
                                            this@ProfileActivity,
                                            getString(R.string.block_contact_success)
                                        )

                                    }

                                    StatusBlockSpam.EXIST -> {
                                        Log.d("vtn", "addToBlockList: exist")
                                        showToastInBackground(
                                            this@ProfileActivity,
                                            getString(R.string.contact_already_in_block_list)
                                        )

                                    }

                                    else -> {
                                        Log.d("vtn", "addToBlockList: failed")
                                        showToastInBackground(
                                            this@ProfileActivity,
                                            getString(R.string.block_contact_failed)
                                        )
                                    }
                                }
                            })
                        } else
                            toast(getString(R.string.block_contact_failed))
                    }
                } else {
                    toast(getString(R.string.block_contact_failed))
                }
            }

            //tab call
            tabCall.setOnSafeClick {
                val numberData = dataProfile?.phoneNumbers?.firstOrNull()
                if (numberData != null && numberData.value.isEmpty().not()) {
                    launchCallIntent(numberData.value)
                }
            }
            tabMessage.setOnSafeClick {
                val numberData = dataProfile?.phoneNumbers?.firstOrNull()
                val contact = findContactByCall(dataProfile)
                if (numberData != null && numberData.value.isEmpty().not()) {
                    val nameContact = contact?.name?.ifBlank { numberData.value } ?: getString(R.string.txt_unknown)
                    val isCheckBlock = isNumberBlocked(numberData.value.replace("tel:", ""), getBlockedNumbers())
                    if (isCheckBlock){
                        toast(getString(R.string.messaging_blocked_number))
                        return@setOnSafeClick
                    }
                    Log.d("dncProfile", "data put: ${numberData.value}, ${dataProfile?.name}, $isCheckBlock")
                    launchThreadActivity(numberData.value,
                        nameContact
                    )

                }

            }

            tabWhatsapp.setOnSafeClick {
                if (isWhatsAppInstalled(this@ProfileActivity)) {
                    val numberData = dataProfile?.phoneNumbers?.firstOrNull()
                    if (numberData != null && numberData.value.isEmpty().not()) {
                        openWhatsApp(this@ProfileActivity, numberData.value)
                    } else {
                        Toast.makeText(this@ProfileActivity, getString(R.string.failed), Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ProfileActivity, getString(R.string.app_not_found), Toast.LENGTH_SHORT).show()
                }
            }


        }

    }

    private fun launchThreadActivity(phoneNumber: String, name: String) {
        hideKeyboard()
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra("sms_body") ?: ""
        val numbers = phoneNumber.split(";").toSet()
        val number = if (numbers.size == 1) phoneNumber else Gson().toJson(numbers)
        val avatarUri = dataProfile?.photoUri
        Log.d("dncProfile", "showSmsAct: name: $name, phoneNumber: $number")
        Intent(this, ThreadActivity::class.java).apply {
            putExtra(THREAD_ID, getThreadId(numbers))
            putExtra(THREAD_TITLE, name)
            putExtra(THREAD_TEXT, text)
            putExtra(THREAD_NUMBER, number)
            putExtra(THREAD_IMAGE, avatarUri)

            if (intent.action == Intent.ACTION_SEND && intent.extras?.containsKey(Intent.EXTRA_STREAM) == true) {
                val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                putExtra(THREAD_ATTACHMENT_URI, uri?.toString())
            } else if (intent.action == Intent.ACTION_SEND_MULTIPLE && intent.extras?.containsKey(Intent.EXTRA_STREAM) == true) {
                val uris = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                putExtra(THREAD_ATTACHMENT_URIS, uris)
            }

            startActivity(this)
        }
    }

    val activityResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val contactJson = data?.getStringExtra(KEY_CONTACT)

            contactJson?.let {
                val contactUpdated = Gson().fromJson(it, Contact::class.java)
                dataProfile = null
                dataProfile = contactUpdated
                if (!isEdit) isEdit = true
                if (isNewContact) isNewContact = false
//                binding.tabFavourite.isEnabled = true
                viewModel.getContact()
            }
        }
    }
    val activityHistoryResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                binding.tvSeeAll.gone()
                binding.rcvCallHistory.gone()
                listHistoryFull.clear()
                listHistory.clear()
                historyCallAdapter.setData(listHistory)
            }
        }

    private fun setUpPopupMore() {
        PopupUtil.popupMoreProfile(
            binding.root.context, isNewContact,
            actionCopyNumber = {
                copyNumber()
            },
            actionShare = {
                shareAppUrlUd(packageName)
            },
            actionAddToContact = {
                val gson = Gson()
                val contactJson = gson.toJson(dataProfile)
                activityResultLauncher.launch(
                    EditProfileCallActivity.newIntent(
                        this@ProfileActivity,
                        contactJson,
                        isNewContact
                    )
                )
            },
            popup = {
                popupWindow = it
            }
        )

        binding.imgMore.setOnSafeClick {
            popupWindow?.showAsDropDown(binding.imgMore)
        }
        binding.tvSeeAll.setOnSafeClick {
            val gson = Gson()
            val contactJson = gson.toJson(listHistoryFull)
            activityHistoryResultLauncher.launch(HistoryCallActivity.newIntent(this@ProfileActivity, contactJson))
        }
    }


    private fun initEvent() {

    }

    fun isWhatsAppInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.whatsapp", PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun openWhatsApp(context: Context, phoneNumber: String) {
        val formattedNumber = phoneNumber.replace("+", "").replace(" ", "")
        val uri = Uri.parse("https://wa.me/$formattedNumber")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.whatsapp")
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Không tìm thấy WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    fun getObservable() {
        viewModel.recentCalls.observe(this) { list ->
            binding.tvSeeAll.isVisible = list.isNotEmpty()
            listHistory.clear()
            listHistory.addAll(list)

            historyCallAdapter.setData(listHistory)


        }

        viewModel.contacts.observe(this) { list ->
            allContacts.clear()
            allContacts.addAll(list)

            val contactFind = list.find {
                it.name == dataProfile?.name && it.doesHavePhoneNumber(
                    numberContact
                )
            }
            if (contactFind != null) {
                isNewContact = false
                isFavourite = (contactFind.starred == 1)
                dataProfile = contactFind
            }
            setUpData()
//            binding.tabFavourite.isEnabled = !isNewContact
        }

        viewModel.listFullRecentCalls.observe(this) { list ->
            listHistoryFull.clear()
            listHistoryFull.addAll(list)

        }

        viewModel.isInSpamList.observe(this) {

            binding.bgImgAvatarContact.setBackGroundDrawable(if (it) R.drawable.bg_oval_stroke_spam else R.drawable.bg_oval_white)
            binding.ivCheckSpam.beVisibleIf(it)
            if (it) binding.imgAvatarContact.setImageResource(R.drawable.img_spam_user)

            binding.toolBar.setBackgroundResource(if (it) R.drawable.bg_profile_spam_toolbar else R.drawable.bg_profile_toolbar)
        }
        AdsConfig.adClickEvent.observe(this) { clicked ->
            if (clicked) {
                pushAdsToView()
            }
        }
    }


    private fun copyNumber() {
        val number = dataProfile?.phoneNumbers?.firstOrNull()
        if (number != null) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("label", number.normalizedNumber)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(
                this,
                getString(com.simplemobiletools.commons.R.string.copy_to_clipboard),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            toast(getString(R.string.unknown_error_occurred_sending_message))
        }

    }

    private fun shareAppUrlUd(packageUrl: String) {
        val sendIntent = Intent()
        sendIntent.action = Intent.ACTION_SEND
        sendIntent.putExtra(
            Intent.EXTRA_TEXT,
            "Check out the App at: https://play.google.com/store/apps/details?id=$packageUrl"
        )
        sendIntent.type = "text/plain"
//        AppOpenManager.getInstance().disableAppResumeWithActivity(DocumentActivity::class.java)
        startActivity(sendIntent)
    }

    private fun pushAdsToView() {
        if (hasNetworkAvailable(this) && AdsConfig.is_load_native_detail && ConsentHelper.getInstance(this)
                .canRequestAds()
        ) {
            binding.frAds.visible()
            val adView = LayoutInflater.from(this@ProfileActivity)
                .inflate(R.layout.layout_native_small_media_shimer, null)
            binding.frAds.removeAllViews()
            binding.frAds.addView(adView)
            if (AdsConfig.nativeAll != null) {
                val adView = AdsConfig.viewAdsMediaSmall(this)
                binding.frAds.removeAllViews()
                binding.frAds.addView(adView)
                Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeAll, adView)
                AdsConfig.postEventFalse()
            } else {
                lifecycleScope.launch {
                    AdsConfig.loadNativeAll(
                        this@ProfileActivity,
                        true,
                        binding.frAds
                    )
                }
            }
        } else {
            binding.frAds.gone()
            binding.frAds.removeAllViews()
        }
    }

    private fun loadAdsInterBack() {
        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this).canRequestAds()
            && Admob.getInstance().isLoadFullAds && AdsConfig.is_load_inter_back
            && AdsConfig.readyToShowInter() && isBackHome && !AppBillingHelper.isPremium(
                this
            )
        ) {
            val idInterBack = Admob.getInstance().getAdItem("inter_back").ids
            val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
            if (AdsConfig.is_load_native_full_all) {
                Admob.getInstance()
                    .loadAndShowInterWithNativeFullScreenFromConfig(
                        this,
                        "inter_back", "native_full_all",
                        true,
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

    private fun isShowAds(isShow: Boolean){
        val isCheck = ConsentHelper.getInstance(this).canRequestAds()
                && hasNetworkAvailable(this)
                && !AppBillingHelper.isPremium(this)
                && isShow
        binding.frAds.isVisible = isCheck && AdsConfig.is_load_native_detail
        binding.banner.isVisible = isCheck && AdsConfig.is_load_banner_all
    }

    fun onBackClicked() {
        if (isEdit) {
            val resultIntent = Intent()
            val gson = Gson()
            val contactJson = gson.toJson(dataProfile)

            resultIntent.putExtra(KEY_CONTACT, contactJson)
            resultIntent.putExtra(DATA_POSITION, numberPos)
            setResult(RESULT_OK, resultIntent)
        }
        if (!isTaskRoot) {
            if (preferenceHelper.isRate().not()) {
                Utils.countBackDetail += 1
                preferenceHelper.countBackDetailTime += 1
                val intent = Intent(HomeActivity.ACTION_SHOW_RATE)
                LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
            }
            finish()
        } else {
            startActivity(
                Intent(
                    this@ProfileActivity,
                    HomeActivity::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }

    companion object {
        const val DATA_CONTACT = "DATA_CONTACT"
        const val NEW_CONTACT = "NEW_CONTACT"
        const val IS_NEW_CONTACT = "IS_NEW_CONTACT"
        const val IS_BACK_HOME = "IS_BACK_HOME"
        const val IS_FAVOURITE = "IS_FAVOURITE"
        const val KEY_CONTACT = "KEY_CONTACT"
        const val DATA_POSITION = "DATA_POSITION"
        fun newIntent(
            context: Context,
            data: String?,
            isNewContact: Boolean,
            isBackHome: Boolean = true,
            isFavourite: Boolean = false,
            pos: Int = 0
        ): Intent {
            val intent = Intent(context, ProfileActivity::class.java)
            intent.putExtra(DATA_CONTACT, data)
            intent.putExtra(IS_NEW_CONTACT, isNewContact)
            intent.putExtra(IS_BACK_HOME, isBackHome)
            intent.putExtra(IS_FAVOURITE, isFavourite)
            intent.putExtra(DATA_POSITION, pos)
            return intent
        }
    }
}