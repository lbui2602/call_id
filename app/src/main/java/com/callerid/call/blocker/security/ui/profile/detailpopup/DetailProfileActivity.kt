package com.callerid.call.blocker.security.ui.profile.detailpopup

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
import com.callerid.call.blocker.security.helpers.THREAD_NUMBER
import com.callerid.call.blocker.security.helpers.THREAD_TEXT
import com.callerid.call.blocker.security.helpers.THREAD_TITLE
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager.Companion.IS_SPAM
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager.Companion.USER_DATA_JSON
import com.callerid.call.blocker.security.helpers.VerifiedCallViewManager.Companion.USER_NUMBER
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.home.message.ThreadActivity
import com.callerid.call.blocker.security.ui.profile.edit.EditProfileCallActivity
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.StatusBlockSpam
import com.callerid.call.blocker.security.ultil.Utils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.ads.AdsConfig.Companion.isDeleteNumber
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
import com.simplemobiletools.commons.extensions.blockContact
import com.simplemobiletools.commons.extensions.getEmptyContact
import com.simplemobiletools.commons.extensions.hideKeyboard
import com.simplemobiletools.commons.extensions.launchCallIntent
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.models.PhoneNumber
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DetailProfileActivity : BaseActivity<ActivityProfileBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    val viewModel: DetailProfileViewModel by viewModels()
    private var dataProfile: Contact? = null

    private var allContacts = ArrayList<Contact>()
    var isEdit = false
    var isNewContact = true
    var isBackHome = false
    var isSpam = false
    var isFavourite = false
    private var popupWindow: PopupWindow? = null

    var numberContact: String = ""
    override fun setBinding(layoutInflater: LayoutInflater): ActivityProfileBinding {
        return ActivityProfileBinding.inflate(layoutInflater)
    }

    override fun initView() {
        binding.loading.visible()
        AdsConfig.loadBanner(this@DetailProfileActivity, binding.banner, binding.shimmer as ViewGroup)
        binding.tvSeeAll.gone()
        binding.rcvCallHistory.gone()
        binding.tvCallHistory.gone()

        if (intent != null) {
            val gson = Gson()
            val contactJson = intent.getStringExtra(USER_DATA_JSON)
            numberContact = intent.getStringExtra(USER_NUMBER).toString()
            isBackHome = intent.getBooleanExtra(IS_BACK_HOME, false)
            isSpam = intent.getBooleanExtra(IS_SPAM, false)


            val appUserResult = gson.fromJson(contactJson, Contact::class.java)
            if (appUserResult != null) {
                val numberAppResult = appUserResult.phoneNumbers.firstOrNull()
                if (numberAppResult == null && numberContact.isNotEmpty()) {
                    appUserResult.phoneNumbers.add(
                        PhoneNumber(
                            numberContact,
                            2,
                            numberContact,
                            numberContact,
                            false
                        )
                    )
                }

            }

            val contactUpdated = getEmptyContact()
            contactUpdated.name = getString(R.string.unknown_caller)
            contactUpdated.phoneNumbers.add(
                PhoneNumber(
                    numberContact,
                    2,
                    numberContact,
                    numberContact,
                    false
                )
            )

            dataProfile = appUserResult ?: contactUpdated
            isFavourite = (dataProfile?.starred == 1)

            binding.bgImgAvatarContact.setBackGroundDrawable(if (isSpam) R.drawable.bg_oval_stroke_spam else R.drawable.bg_oval_white)
            binding.toolBar.setBackgroundResource(if (isSpam) R.drawable.bg_profile_spam_toolbar else R.drawable.bg_profile_toolbar)
        } else {
            finish()
            return
        }


//        binding.tabWhatsapp.isEnabled = isWhatsAppInstalled(this@DetailProfileActivity)
        pushAdsToView()
        setListeners()
        getObservable()
        viewModel.getContact(this)
//        setUpData()


    }

    override fun onBackPressed() {
        loadAdsInterBack()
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
            val numberContact1 = dataProfile?.phoneNumbers?.firstOrNull()
            if (numberContact1 != null) {
                binding.tvContactNumber.text = numberContact1.value
            } else {
                binding.tvContactNumber.text = numberContact
            }
            binding.tvContactAddress.text = dataProfile!!.addresses.firstOrNull()?.value
//            binding.tvContactNetwork.text = dataProfile!!.phoneNumbers.firstOrNull()?.value

            //favourite
//            if (dataProfile.favourite){
//                binding.imgFavourite.setImageResource(R.drawable.ic_favourite_gray_bg))
//            }else{
//                binding.imgFavourite.setImageResource(R.drawable.ic_favourite_gray_bg_not_select)
//            }

            binding.loading.gone()

        } else {
            toast(getString(R.string.unknown_error_occurred_sending_message))
            finish()
        }
    }

    fun setUpViewFavourite() {
        if (isFavourite) {
            binding.imgFavourite.setImageResource(R.drawable.ic_favourite_gray_bg)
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
                        this@DetailProfileActivity,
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
                        this@DetailProfileActivity,
                        resources.getString(R.string.spam),
                        resources.getString(R.string.do_you_want_set_spam),
                    ) {
                        viewModel.addToSpamList(dataProfile!!, {
                            when (it) {
                                StatusBlockSpam.SUCCESS -> {

                                    Log.d("vtn", "addToSpamList: success)")
                                    showToastInBackground(this@DetailProfileActivity, getString(R.string.success))

                                    viewModel.checkNumberSpamExist(numberContact)

                                }

                                StatusBlockSpam.EXIST -> {
                                    Log.d("vtn", "addToSpamList: exist)")
                                    showToastInBackground(
                                        this@DetailProfileActivity,
                                        getString(R.string.contact_already_in_spam_list)
                                    )
                                }

                                else -> {
                                    Log.d("vtn", "addToSpamList: failed)")
                                    showToastInBackground(this@DetailProfileActivity, getString(R.string.failed))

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
                        this@DetailProfileActivity,
                        resources.getString(R.string.block),
                        resources.getString(R.string.do_you_want_block),
                    ) {
                        if (blockContact(dataProfile!!)) {
                            viewModel.addToBlockList(dataProfile!!, {
                                when (it) {
                                    StatusBlockSpam.SUCCESS -> {
                                        Log.d("vtn", "addToBlockList: success")
                                        showToastInBackground(
                                            this@DetailProfileActivity,
                                            getString(R.string.block_contact_success)
                                        )

                                    }

                                    StatusBlockSpam.EXIST -> {
                                        Log.d("vtn", "addToBlockList: exist")
                                        showToastInBackground(
                                            this@DetailProfileActivity,
                                            getString(R.string.contact_already_in_block_list)
                                        )

                                    }

                                    else -> {
                                        Log.d("vtn", "addToBlockList: failed")
                                        showToastInBackground(
                                            this@DetailProfileActivity,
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
                if (numberData != null && numberData.value.isEmpty().not()) {
                    launchThreadActivity(numberData.value, numberData.value)
                }

            }

            tabWhatsapp.setOnSafeClick {
                if (isWhatsAppInstalled(this@DetailProfileActivity)) {
                    val numberData = dataProfile?.phoneNumbers?.firstOrNull()
                    if (numberData != null && numberData.value.isEmpty().not()) {
                        openWhatsApp(this@DetailProfileActivity, numberData.value)

                    } else {
                        Toast.makeText(this@DetailProfileActivity, getString(R.string.failed), Toast.LENGTH_SHORT)
                            .show()

                    }
                } else {
                    Toast.makeText(this@DetailProfileActivity, getString(R.string.app_not_found), Toast.LENGTH_SHORT)
                        .show()
                }

            }
        }

    }

    private fun launchThreadActivity(phoneNumber: String, name: String) {
        hideKeyboard()
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra("sms_body") ?: ""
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
            } else if (intent.action == Intent.ACTION_SEND_MULTIPLE && intent.extras?.containsKey(Intent.EXTRA_STREAM) == true) {
                val uris = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                putExtra(THREAD_ATTACHMENT_URIS, uris)
            }

            startActivity(this)
        }
    }

    val activityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
//                if (isDeleteNumber){
//                    setResult(RESULT_OK)
//                    finish()
//                    return@registerForActivityResult
//                }

                val data: Intent? = result.data
                val contactJson = data?.getStringExtra(KEY_CONTACT)

                contactJson?.let {
                    val contactUpdated = Gson().fromJson(it, Contact::class.java)
                    dataProfile = null
                    dataProfile = contactUpdated
                    setUpData()
                    if (!isEdit) isEdit = true
                    if (isNewContact) isNewContact = false
//                    binding.tabFavourite.isEnabled = true
                    viewModel.getContact(this)
                }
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
                        this@DetailProfileActivity,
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
            Toast.makeText(context, context.getString(R.string.failed), Toast.LENGTH_SHORT).show()
        }
    }


    fun getObservable() {
        viewModel.allContacts.observe(this) { list ->
            binding.loading.gone()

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

//        viewModel.isInSpamList.observe(this) {
//
//
//        }

        AdsConfig.adClickEvent.observe(this) { clicked ->
            if (clicked) {
                pushAdsToView()
            }
        }
    }


    private fun copyNumber() {
        val number = dataProfile?.phoneNumbers?.firstOrNull()
        if (number != null) {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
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
            val adView = LayoutInflater.from(this@DetailProfileActivity)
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
                        this@DetailProfileActivity,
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

    fun onBackClicked() {
        if (isEdit || isDeleteNumber) setResult(RESULT_OK)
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
                    this@DetailProfileActivity,
                    HomeActivity::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }

    companion object {
        const val IS_BACK_HOME = "IS_BACK_HOME"
        const val KEY_CONTACT = "KEY_CONTACT"

        fun newIntent(
            context: Context,
            data: String?,
            number: String,
            isSpam: Boolean,
            isBackHome: Boolean = false
        ): Intent {
            val intent = Intent(context, DetailProfileActivity::class.java)
            intent.putExtra(USER_DATA_JSON, data)
            intent.putExtra(USER_NUMBER, number)
            intent.putExtra(IS_SPAM, isSpam)
            intent.putExtra(IS_BACK_HOME, isBackHome)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return intent
        }
    }
}