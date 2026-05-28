package com.callerid.call.blocker.security.helpers

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Context.LAYOUT_INFLATER_SERVICE
import android.content.Context.WINDOW_SERVICE
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.repository.phonenumber.PhoneNumberRepository
import com.callerid.call.blocker.security.databinding.EndCallInfoPopupBinding
import com.callerid.call.blocker.security.databinding.FloatingCallerInfoBinding
import com.callerid.call.blocker.security.enums.CallTypeEnum.ANSWERED_EXTERNALLY_TYPE
import com.callerid.call.blocker.security.enums.CallTypeEnum.BLOCKED_TYPE
import com.callerid.call.blocker.security.enums.CallTypeEnum.INCOMING_TYPE
import com.callerid.call.blocker.security.enums.CallTypeEnum.MISSED_TYPE
import com.callerid.call.blocker.security.enums.CallTypeEnum.OUTGOING_TYPE
import com.callerid.call.blocker.security.enums.CallTypeEnum.REJECTED_TYPE
import com.callerid.call.blocker.security.enums.PhoneNumberVerifiedStatusEnum
import com.callerid.call.blocker.security.extensions.formatPhoneNumber
import com.callerid.call.blocker.security.extensions.getIsoCodeFromPhoneNumber
import com.callerid.call.blocker.security.extensions.isSMSDefaultGranted
import com.callerid.call.blocker.security.extensions.launchCallIntent
import com.callerid.call.blocker.security.extensions.toArrayList
import com.callerid.call.blocker.security.models.SearchNumberInfoRequest
import com.callerid.call.blocker.security.network.handle.Resource
import com.callerid.call.blocker.security.network.handle.Status
import com.callerid.call.blocker.security.network.response.AppUserResults
import com.callerid.call.blocker.security.network.response.NumberInfoResponse
import com.callerid.call.blocker.security.network.response.Results
import com.callerid.call.blocker.security.repository.ContactRepository
import com.callerid.call.blocker.security.ui.home.message.ThreadActivity
import com.callerid.call.blocker.security.ui.profile.detailpopup.DetailProfileActivity
import com.callerid.call.blocker.security.ui.profile.edit.EditProfileCallActivity
import com.callerid.call.blocker.security.ui.splash.SplashActivity
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.StatusBlockSpam
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.getAdUnitId
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.showToastInBackground
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.gson.Gson
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.addBlockedNumber
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.extensions.getEmptyContact
import com.simplemobiletools.commons.extensions.getMyContactsCursor
import com.simplemobiletools.commons.extensions.isDefaultDialer
import com.simplemobiletools.commons.helpers.ContactsHelper
import com.simplemobiletools.commons.helpers.MyContactsContentProvider
import com.simplemobiletools.commons.helpers.SMT_PRIVATE
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.helpers.SystemUtilCommon
import com.simplemobiletools.commons.helpers.WAS_PROTECTION_HANDLED
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VerifiedCallViewManager @Inject constructor(@ApplicationContext private val context: Context) {
    private var windowManager: WindowManager? = null
    private var inComingPopupBinding: FloatingCallerInfoBinding? = null
    private var endCallPopupBinding: EndCallInfoPopupBinding? = null
    private var endCallPopupView: View? = null
    private var currentIncomingPopupView: View? = null
    private var appUserData: AppUserResults? = null
    private var results: Results? = null
    private var numberInfoObserver: Observer<Resource<NumberInfoResponse>>? = null
    private var spamStatusObserver: Observer<Boolean>? = null

    val numberInfoResponse: MutableLiveData<Resource<NumberInfoResponse>> = MutableLiveData()
    val isInSpamList = MutableLiveData<Boolean>(false)
    var params: WindowManager.LayoutParams? = null

    private var currentPhoneNumber: String = ""
    private var isSpam: Boolean = false

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    var numberName = ""

    private var phoneType = PhoneNumberVerifiedStatusEnum.NONE
    val listContact = mutableListOf<Contact>()

    @Inject
    lateinit var contactRepository: ContactRepository


    @Inject
    lateinit var conversationsDao: ConversationsDao

    @Inject
    lateinit var phoneNumberRepository: PhoneNumberRepository


    companion object {
        const val IS_SPAM = "IS_SPAM"
        const val USER_DATA_JSON = "USER_DATA_JSON"
        const val USER_NUMBER = "USER_NUMBER"
        const val FROM_VERIFIED_POPUP = "FROM_VERIFIED_POPUP"
        const val FROM_VERIFIED_POPUP_ADD = "FROM_VERIFIED_POPUP_ADD"

    }

    private var incomingParams: WindowManager.LayoutParams? = null
    private var endCallParams: WindowManager.LayoutParams? = null

    init {
        windowManager = context.getSystemService(WINDOW_SERVICE) as WindowManager
//        params = WindowManager.LayoutParams(
//            WindowManager.LayoutParams.MATCH_PARENT,
//            WindowManager.LayoutParams.MATCH_PARENT,
//            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
//            (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
//                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
//                    or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
//                    or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
//                    or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON),
//            PixelFormat.TRANSLUCENT
//        )
//        params?.gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL

        incomingParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                    or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON),
            PixelFormat.TRANSLUCENT
        )

        incomingParams?.gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL

        endCallParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                    or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON),
            PixelFormat.TRANSLUCENT
        )

//        endCallParams?.gravity = Gravity.TOP

        endCallParams?.gravity = Gravity.TOP or Gravity.START
//        endCallParams?.x = 0
//        endCallParams?.y = 0
        getContact()
    }


    fun checkNumberSpamExistAndGetListContact(phoneNumber: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val newPhone = phoneNumber.replace("\\s".toRegex(), "")
            val checkSpam = phoneNumberRepository.checkNumberSpamExist(newPhone)
            isInSpamList.postValue(checkSpam)
        }
    }

    fun getContact() {
        CoroutineScope(Dispatchers.IO).launch {
            val contactsList = ArrayList<Contact>()
            val privateCursor = context.getMyContactsCursor(false, true)
            ContactsHelper(context).getContacts(
                getAll = true,
                showOnlyContactsWithNumbers = true
            ) { contacts ->
                contactsList.addAll(contacts)

                if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                    val privateContacts =
                        MyContactsContentProvider.getContacts(context, privateCursor)
                    if (privateContacts.isNotEmpty()) {
                        contactsList.addAll(privateContacts)
                        contactsList.sort()
                    }
                }
                listContact.clear()
                listContact.addAll(contactsList.sortedBy { it.getNameToDisplay() }.toArrayList())
            }
        }

    }

    @SuppressLint("ClickableViewAccessibility")
    fun showInComingCallPopup(number: String) {
        if (!context.isDefaultDialer()) return
        removeIncomingPopup()
        currentPhoneNumber = number
        val tempRoot = FrameLayout(context)
        val inflater = context.getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater
        inComingPopupBinding = FloatingCallerInfoBinding.inflate(inflater, tempRoot, false)
        val rootView = inComingPopupBinding!!.root
        currentIncomingPopupView = rootView
        rootView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = incomingParams?.x ?: 0
                    initialY = incomingParams?.y ?: 0
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
//                    incomingParams?.x = initialX + (event.rawX - initialTouchX).toInt()
                    incomingParams?.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(rootView, incomingParams)
                    true
                }

                else -> false
            }
        }

        inComingPopupBinding?.let {
            setupViewIncomingCall(it, null, null, "")
            try {
                windowManager?.addView(it.root, incomingParams)
            } catch (e: Exception) {
                Log.e("TAG", "addView error: ", e)
            }
            handleObservable(it)
            getNumberInfo(number)
        }
    }

    fun removeIncomingCallPopupIfExists() {
        if (currentIncomingPopupView != null) {
            currentIncomingPopupView?.let {
                if (it.isAttachedToWindow) {
                    try {
                        windowManager?.removeView(it)
                    } catch (e: Exception) {
                        Log.e("TAG", "removePopup: ", e)
                    }
                }
                currentIncomingPopupView = null
            }
        }
    }

    fun removeIncomingPopup() {
        removeIncomingCallPopupIfExists()
        if (inComingPopupBinding?.root != null) {
            try {
                if (inComingPopupBinding?.root?.isAttachedToWindow == true) {
                    windowManager?.removeView(inComingPopupBinding?.root)
                }
            } catch (e: Exception) {
                Log.e("ViewManager", "Error removing view", e)
            }
            inComingPopupBinding = null
        }
    }

    fun removeEndCallPopup() {
        removeEndCallPopupIfExists()
        if (endCallPopupBinding?.root != null) {
            try {
                if (endCallPopupBinding?.root?.isAttachedToWindow == true) {
                    windowManager?.removeView(endCallPopupBinding?.root)
                }
            } catch (e: Exception) {
                Log.e("ViewManager", "Error removing view", e)
            }

        }
        endCallPopupBinding = null

        numberInfoObserver?.let {
//            numberInfoResponse.removeObserver(it)
            numberInfoObserver = null
        }
        spamStatusObserver?.let {
            isInSpamList.removeObserver(it)
            spamStatusObserver = null
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun showEndCallPopup() {
        removeEndCallPopup()
        val tempRoot = FrameLayout(context)
        val inflater = context.getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater

        endCallPopupBinding = EndCallInfoPopupBinding.inflate(inflater, tempRoot, false)
        val rootView = endCallPopupBinding!!.root
        endCallPopupView = rootView

//        params = WindowManager.LayoutParams(
//            WindowManager.LayoutParams.MATCH_PARENT,
//            WindowManager.LayoutParams.MATCH_PARENT,
//            WindowManager.LayoutParams.TYPE_APPLICATION, // Android 8+
//            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
//                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
//            PixelFormat.TRANSLUCENT
//        )
//
//        params?.gravity = Gravity.TOP or Gravity.START
//        params?.x = 0
//        params?.y = 0

        rootView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialY = endCallParams?.y ?: 0
                    initialTouchY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    endCallParams?.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(rootView, endCallParams)
                    true
                }

                else -> false
            }
        }

        endCallPopupBinding?.frAds?.let {
            if (AdsConfig.nativeEndCall != null) {
                val adView = if (Admob.getInstance().isLoadFullAds) {
                    LayoutInflater.from(context)
                        .inflate(
                            R.layout.native_home_full_ads,
                            null
                        ) as NativeAdView
                } else {
                    LayoutInflater.from(context)
                        .inflate(
                            R.layout.layout_native_small_media,
                            null
                        ) as NativeAdView
                }
                it.removeAllViews()
                it.addView(adView)
                Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeEndCall, adView)
            } else {
                loadNativeEndCall(it)
            }

        }
        setupViewEndCall(endCallPopupBinding!!, appUserData, "")

        try {
            windowManager?.addView(rootView, endCallParams)
        } catch (e: Exception) {
            Log.e("TAG", "showPopup: ", e)
        }
    }

    fun removeEndCallPopupIfExists() {
        endCallPopupView?.let {
            if (it.isAttachedToWindow) {
                try {
                    windowManager?.removeView(it)
                } catch (e: Exception) {
                    Log.e("TAG", "removePopup: ", e)
                }
            }
            endCallPopupView = null
        }
    }

    private fun loadNativeEndCall(viewGroup: FrameLayout) {
        try {
            if (hasNetworkAvailable(context) && ConsentHelper.getInstance(context)
                    .canRequestAds() && AdsConfig.is_load_native_endcall
            ) {
                val idNativeEndCalls =
                    AdsConfig.getIdAdsFromConfig("native_endcall") { context.getString(R.string.native_endcall) }
                Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                    context,
                    idNativeEndCalls,
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
                            val adView = if (Admob.getInstance().isLoadFullAds) {
                                LayoutInflater.from(context)
                                    .inflate(
                                        R.layout.native_home_full_ads,
                                        null
                                    ) as NativeAdView
                            } else {
                                LayoutInflater.from(context)
                                    .inflate(
                                        R.layout.layout_native_small_media,
                                        null
                                    ) as NativeAdView
                            }
                            viewGroup.removeAllViews()
                            viewGroup.addView(adView)
                            Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
                        }

                        override fun onAdFailedToLoad() {
                            viewGroup.removeAllViews()
                        }
                    }
                )
            } else {
                viewGroup.removeAllViews()
            }

        } catch (e: Exception) {
            viewGroup.removeAllViews()
        }

    }

    private fun setupViewIncomingCall(
        binding: FloatingCallerInfoBinding,
        data: AppUserResults?,
        result: Results?,
        type: String
    ) {
        val context = SystemUtilCommon.getLocalContext(context)
        val nameCaller = if (data == null && result == null) {
            context.getString(R.string.unknown_caller)
        } else if (data != null) {
            "${data.firstName} ${data.lastName}"
        } else {
//            appUserData?.firstName = result?.filtered_contact_name ?: context.getString(R.string.unknown_caller)
            result?.filteredContactName ?: context.getString(R.string.unknown_caller)
        }
        val contactFound = findContactByCall(listContact, currentPhoneNumber)
        if (listContact.isEmpty() || contactFound == null) {
            binding.tvName.text = nameCaller
            binding.tvCountry.gone()
            if (data != null && data.email != null) {
                binding.tvType.text = data.email
                binding.tvType.isVisible = data.email.isNotEmpty() == true
            } else {
                binding.tvType.gone()
            }
        } else {
            binding.tvName.text = contactFound.name
            binding.tvType.isVisible

            //email
            if (contactFound.emails.isNotEmpty()) {
                binding.tvType.text = contactFound.emails[0].value
                binding.tvCountry.isVisible = contactFound.emails[0].value.isNotEmpty()
            } else {
                binding.tvType.gone()
            }
            //address
            if (contactFound.addresses.isNotEmpty()) {
                binding.tvCountry.text = contactFound.addresses[0].value
                binding.tvCountry.isVisible = contactFound.addresses[0].value.isNotEmpty()
            } else {
                binding.tvCountry.gone()
            }
        }

        binding.tvCountry.text = data?.name
        binding.tvPhoneNumber.text = currentPhoneNumber

        val verifiedStatus =
            if (data != null) {
                if ((data.spamCount ?: 1) <= 1) {
                    PhoneNumberVerifiedStatusEnum.VERIFIED
                } else {
                    PhoneNumberVerifiedStatusEnum.SPAM
                }
            } else {
                PhoneNumberVerifiedStatusEnum.NONE
            }
        val avatarUri = contactFound?.photoUri ?: data?.profileUrl.toString()
        Log.d(
            "dncCalling",
            "setupViewIncomingCall: $data, avatar: ${avatarUri}, $contactFound, ${contactFound?.name}"
        )
        SimpleContactsHelper(context).loadContactImage(
            avatarUri,
            binding.ivAvatar,
            data?.firstName ?: "",
            ContextCompat.getDrawable(context, R.drawable.ic_no_user_name_avatar)
        )
        phoneType = verifiedStatus
        binding.ivAvatar.setStrokeColorResource(verifiedStatus.getStrokeColor())
        binding.ivAvatar.setStrokeWidthResource(com.simplemobiletools.commons.R.dimen.small_margin)

        binding.btnClose.setImageResource(R.drawable.ic_close_gray)
        binding.btnClose.setOnClickListener {

            removeIncomingPopup()
        }

        currentPhoneNumber.formatPhoneNumber(context)
            ?.let { checkNumberSpamExistAndGetListContact(it) }


    }

    private fun setupViewEndCall(
        binding: EndCallInfoPopupBinding,
        data: AppUserResults?,
        type: String
    ) {
        val contactFound = findContactByCall(listContact, currentPhoneNumber)

        val context = SystemUtilCommon.getLocalContext(context)
        val nameCaller = if (data == null && results == null) {
            context.getString(R.string.unknown_caller)
        } else if (data != null) {
            "${data.firstName} ${data.lastName}"
        } else {
            results?.filteredContactName ?: context.getString(R.string.unknown_caller)
        }
        //set text to translate
        binding.apply {
            tvCallEnd.text = context.getString(R.string.txt_call_ended)

            btnCallBack.text = context.getString(R.string.calls)
            btnMessage.text = context.getString(R.string.message)
            btnAdd.text = context.getString(R.string.add_to_contact)
            btnSpam.text = context.getString(R.string.spam)
            btnBlock.text = context.getString(R.string.block)
            btnDetail.text = context.getString(com.simplemobiletools.commons.R.string.details)

        }

        val nameUser = if (listContact.isEmpty() || contactFound == null) {
            binding.tvName.text = nameCaller
            binding.tvNameTop.text = nameCaller
            binding.btnAdd.visible()
            nameCaller
        } else {
            binding.tvName.text = contactFound.name
            binding.tvNameTop.text = contactFound.name
            binding.btnAdd.gone()
            contactFound.name
        }
        binding.tvCallDateTime.text = formatDateOld(System.currentTimeMillis())
        binding.tvCountry.gone()
        binding.tvPhoneNumber.text = currentPhoneNumber
        binding.tvType.text = type
        val verifiedStatus =
            if (data != null) {
                if ((data.spamCount
                        ?: 1) <= 1
                ) PhoneNumberVerifiedStatusEnum.VERIFIED else PhoneNumberVerifiedStatusEnum.SPAM
            } else {
                PhoneNumberVerifiedStatusEnum.NONE
            }
        val avatarUri = contactFound?.photoUri ?: data?.profileUrl.toString()

        if (verifiedStatus == PhoneNumberVerifiedStatusEnum.SPAM || isSpam) {
            SimpleContactsHelper(context).loadContactImage(
                "",
                binding.ivAvatar,
                "",
                ContextCompat.getDrawable(context, R.drawable.ic_ava_spam_call)
            )
            SimpleContactsHelper(context).loadContactImage(
                "",
                binding.ivAvatarTop,
                "",
                ContextCompat.getDrawable(context, R.drawable.ic_ava_spam_call)
            )
            SimpleContactsHelper(context).loadContactImage(
                "",
                binding.ivBackground,
                "",
                ContextCompat.getDrawable(context, R.drawable.ic_ava_spam_call)
            )
            val redColor =
                ContextCompat.getColor(context, com.simplemobiletools.commons.R.color.md_red)
            binding.ivAvatar.strokeColor = ColorStateList.valueOf(redColor)


            binding.tvVerifiedStatus.text =
                context.getString(PhoneNumberVerifiedStatusEnum.SPAM.getText())
            binding.tvVerifiedStatus.setBackgroundResource(PhoneNumberVerifiedStatusEnum.SPAM.getDrawableText())
            binding.tvVerifiedStatus.setTextColor(
                ContextCompat.getColor(context, PhoneNumberVerifiedStatusEnum.SPAM.getTextColor())
            )
        } else {
            SimpleContactsHelper(context).loadContactImage(
                avatarUri,
                binding.ivAvatar,
                data?.firstName ?: "",
                ContextCompat.getDrawable(context, R.drawable.ic_no_user_name_avatar)
            )
            SimpleContactsHelper(context).loadContactImage(
                avatarUri,
                binding.ivAvatarTop,
                data?.firstName ?: "",
                ContextCompat.getDrawable(context, R.drawable.ic_no_user_name_avatar)
            )
            SimpleContactsHelper(context).loadContactImage(
                avatarUri,
                binding.ivBackground,
                data?.firstName ?: "",
                ContextCompat.getDrawable(context, R.drawable.ic_no_user_name_avatar)
            )
//            val redColor = ContextCompat.getColor(context, com.simplemobiletools.commons.R.color.md_red)
//            binding.ivAvatar.strokeColor = ColorStateList.valueOf(redColor)
            binding.ivAvatar.setStrokeColorResource(verifiedStatus.getStrokeColor())
            binding.tvVerifiedStatus.text = context.getString(verifiedStatus.getText())
            binding.tvVerifiedStatus.setBackgroundResource(verifiedStatus.getDrawableText())
            binding.tvVerifiedStatus.setTextColor(
                ContextCompat.getColor(
                    context,
                    verifiedStatus.getTextColor()
                )
            )
        }

//        val decorView = (context as Activity).window.decorView.findViewById<ViewGroup>(android.R.id.content)
//
//        binding.blurView.setupWith(binding.target)
//            .setFrameClearDrawable(decorView.background)
//            .setBlurRadius(8f)
//            .setBlurAutoUpdate(true)
//
//        binding.blurView.setBlurEnabled(true)


        val callType = getLastCallType(context)
        when (callType) {
            MISSED_TYPE -> binding.tvCallType.setTextColor(
                ContextCompat.getColor(
                    context,
                    R.color.color_FF5858
                )
            )

            else -> binding.tvCallType.setTextColor(ContextCompat.getColor(context, R.color.black))
        }
        binding.tvCallType.text = callType.getText(context)
        binding.ivCallType.setImageResource(callType.getDrawable())

        binding.btnCallBack.setOnClickListener {
            removeEndCallPopup()
            context.launchCallIntent(currentPhoneNumber, null)
        }
        binding.btnClose.setOnClickListener {

            removeEndCallPopup()

        }

        binding.btnSpam.setOnSafeClick {
            addToSpamList(currentPhoneNumber, nameCaller, "", {
                when (it) {
                    StatusBlockSpam.SUCCESS -> {

                        Log.d("vtn", "addToSpamList: success)")
                        showToastInBackground(context, context.getString(R.string.success))


                    }

                    StatusBlockSpam.EXIST -> {
                        Log.d("vtn", "addToSpamList: exist)")
                        showToastInBackground(
                            context,
                            context.getString(R.string.contact_already_in_spam_list)
                        )
                    }

                    else -> {
                        Log.d("vtn", "addToSpamList: failed)")
                        showToastInBackground(context, context.getString(R.string.failed))

                    }
                }
            })
        }

        binding.btnBlock.setOnSafeClick {
            if (context.addBlockedNumber(currentPhoneNumber)) {
                val name = currentPhoneNumber
                val photoUri = ""

                addToBlockList(currentPhoneNumber, name, photoUri, {
                    when (it) {
                        StatusBlockSpam.SUCCESS -> {
                            Log.d("vtn", "addToBlockList: success)")
                            showToastInBackground(
                                context,
                                context.getString(R.string.block_contact_success)
                            )

                        }

                        StatusBlockSpam.EXIST -> {
                            Log.d("vtn", "addToBlockList: exst)")
                            showToastInBackground(
                                context,
                                context.getString(R.string.contact_already_in_block_list)
                            )

                        }

                        else -> {
                            Log.d("vtn", "addToBlockList: failed)")
                            showToastInBackground(
                                context,
                                context.getString(R.string.block_contact_failed)
                            )
                        }
                    }
                })

            } else {
                context.toast(context.getString(R.string.add_failed))
            }
        }


        binding.btnAdd.setOnSafeClick {
            removeEndCallPopup()
            removeIncomingPopup()
            showAddScreen()
        }
        binding.btnDetail.setOnSafeClick {
            removeEndCallPopup()
            removeIncomingPopup()
            showDetail()
        }

        binding.btnMessage.isEnabled = context.isSMSDefaultGranted()
        binding.btnMessage.setOnSafeClick {
            removeEndCallPopup()
            ensureBackgroundThread {
                val conversation =
                    conversationsDao.getConversationWithPhoneNumber(currentPhoneNumber)
                Intent(context, ThreadActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra(THREAD_ID, conversation?.threadId)
                    putExtra(THREAD_TITLE, nameUser)
                    putExtra(THREAD_NUMBER, currentPhoneNumber)
                    putExtra(THREAD_IMAGE, avatarUri)
                    putExtra(WAS_PROTECTION_HANDLED, true)
                    context.startActivity(this)
                    Log.d("vtn", "setupViewEndCall: ThreadActivity")
                }
            }
        }
    }

    fun setupEmtyContact(): Contact {
        val context = SystemUtilCommon.getLocalContext(context)
        val contactUpdated = context.getEmptyContact()
        if (appUserData != null) {
            var nameCaller = if (appUserData == null && results == null) {
                context.getString(R.string.unknown_caller)
            } else if (appUserData != null) {
                "${appUserData?.firstName} ${appUserData?.lastName}"
            } else {
                results?.filteredContactName ?: context.getString(R.string.unknown_caller)
            }
            contactUpdated.name = nameCaller
            contactUpdated.firstName = appUserData?.firstName.toString()
            contactUpdated.middleName = appUserData?.lastName.toString()

            contactUpdated.photoUri = appUserData?.profileUrl.toString()

            val numberContact =
                appUserData?.mobileNumber?.formatPhoneNumber(context) ?: currentPhoneNumber

            contactUpdated.phoneNumbers.add(
                com.simplemobiletools.commons.models.PhoneNumber(
                    numberContact.toString(),
                    2,
                    numberContact.toString(),
                    numberContact.toString(),
                    false
                )
            )
            return contactUpdated
        } else {
            var nameCaller = if (results == null) {
                context.getString(R.string.unknown_caller)
            } else {
                results?.filteredContactName ?: context.getString(R.string.unknown_caller)
            }
            val contactFound = findContactByCall(listContact, currentPhoneNumber)

            if (listContact.isEmpty() || contactFound == null) {
                contactUpdated.name = nameCaller
                contactUpdated.firstName = context.getString(R.string.unknown_caller)
                contactUpdated.middleName = ""
            } else {
                contactUpdated.name = contactFound.name.toString()
                contactUpdated.firstName = contactFound.firstName.toString()
                contactUpdated.middleName = contactFound.middleName.toString()

            }

            contactUpdated.photoUri = ""

            val numberContact = currentPhoneNumber.formatPhoneNumber(context) ?: currentPhoneNumber

            contactUpdated.phoneNumbers.add(
                com.simplemobiletools.commons.models.PhoneNumber(
                    numberContact,
                    2,
                    numberContact,
                    numberContact,
                    false
                )
            )
            return contactUpdated
        }
    }


    fun showAddScreen() {

        val json = Gson().toJson(setupEmtyContact())

        val intent = if (isAppInForeground(context)) {
            EditProfileCallActivity.newIntentNew(context, json, true)
        } else {
            Intent(context, SplashActivity::class.java).apply {
                putExtra(USER_DATA_JSON, json)
                putExtra(USER_NUMBER, currentPhoneNumber)
                putExtra(FROM_VERIFIED_POPUP_ADD, true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }

        context.startActivity(intent)

    }

    fun showDetail() {

        val json = Gson().toJson(setupEmtyContact())

        val intent = if (isAppInForeground(context)) {
            DetailProfileActivity.newIntent(context, json, currentPhoneNumber, isSpam, true)
        } else {
            Intent(context, SplashActivity::class.java).apply {
                putExtra(USER_DATA_JSON, json)
                putExtra(USER_NUMBER, currentPhoneNumber)
                putExtra(IS_SPAM, isSpam)
                putExtra(FROM_VERIFIED_POPUP, true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }

        context.startActivity(intent)


    }

    fun formatDateOld(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDate(timestamp: Long): String {
        val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault())
        val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(formatter)
    }

    fun addToSpamList(
        phoneNumber: String,
        name: String,
        phonePhoto: String,
        callback: (StatusBlockSpam) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            if (phoneNumber.isBlank()) {
                callback(StatusBlockSpam.ERROR)
                return@launch
            } else {
                if (phoneNumberRepository.checkNumberSpamExist(phoneNumber)) {
                    callback(StatusBlockSpam.EXIST)
                    return@launch
                } else {
                    phoneNumberRepository.addSpamNumber(phoneNumber, name, phonePhoto)
                    callback(StatusBlockSpam.SUCCESS)
                }

            }
        }
    }

    fun Activity.canShowDialog(): Boolean {
        return !isFinishing && !isDestroyed
    }

    fun showDialogSpam(nameCaller: String) {

        DialogUtils.showBlockContactDialog(
            context,
            context.getString(R.string.spam),
            context.getString(R.string.do_you_want_set_spam),
        ) {

            addToSpamList(currentPhoneNumber, nameCaller, "", {
                when (it) {
                    StatusBlockSpam.SUCCESS -> {

                        Log.d("vtn", "addToSpamList: success)")
                        showToastInBackground(context, context.getString(R.string.success))


                    }

                    StatusBlockSpam.EXIST -> {
                        Log.d("vtn", "addToSpamList: exist)")
                        showToastInBackground(
                            context,
                            context.getString(R.string.contact_already_in_spam_list)
                        )
                    }

                    else -> {
                        Log.d("vtn", "addToSpamList: failed)")
                        showToastInBackground(context, context.getString(R.string.failed))

                    }
                }
            })
        }


    }

    fun addToBlockList(
        phoneNumber: String,
        name: String,
        phonePhoto: String,
        callback: (StatusBlockSpam) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            if (phoneNumber.isBlank()) {
                callback(StatusBlockSpam.ERROR)
                return@launch
            } else {
                if (phoneNumberRepository.checkNumberBlockExist(phoneNumber)) {
                    callback(StatusBlockSpam.EXIST)
                    return@launch
                } else {
                    phoneNumberRepository.addBlockedNumber(phoneNumber, name, phonePhoto)
                    callback(StatusBlockSpam.SUCCESS)
                }

            }
        }
    }

    fun showDialogBlockNumber() {
//        if (context !is Activity || context.isFinishing || context.isDestroyed) return

        DialogUtils.showBlockContactDialog(
            context,
            context.getString(R.string.spam),
            context.getString(R.string.do_you_want_set_spam),
        ) {
            if (context.addBlockedNumber(currentPhoneNumber)) {
                val name = currentPhoneNumber
                val photoUri = ""

                addToBlockList(currentPhoneNumber, name, photoUri, {
                    when (it) {
                        StatusBlockSpam.SUCCESS -> {
                            Log.d("vtn", "addToBlockList: success)")
                            showToastInBackground(
                                context,
                                context.getString(R.string.block_contact_success)
                            )

                        }

                        StatusBlockSpam.EXIST -> {
                            Log.d("vtn", "addToBlockList: exst)")
                            showToastInBackground(
                                context,
                                context.getString(R.string.contact_already_in_block_list)
                            )

                        }

                        else -> {
                            Log.d("vtn", "addToBlockList: failed)")
                            showToastInBackground(
                                context,
                                context.getString(R.string.block_contact_failed)
                            )
                        }
                    }
                })

            } else {
                context.toast(context.getString(R.string.add_failed))
            }
        }
    }

    private fun getNumberInfo(phoneNumber: String) {
        if (currentIncomingPopupView == null) return

        numberInfoResponse.postValue(Resource.loading())
        CoroutineScope(Dispatchers.IO).launch {
            val request = SearchNumberInfoRequest(
                phoneNumber.getIsoCodeFromPhoneNumber(context) ?: "",
                phoneNumber
            )

            val response = contactRepository.getContactNameByPhoneNumber(request)
            numberInfoResponse.postValue(response)

        }
    }

    @SuppressLint("ResourceAsColor")
    private fun handleObservable(rootView: FloatingCallerInfoBinding) {
        numberInfoObserver = Observer {
            when (it.status) {
                Status.LOADING -> {

                }

                Status.SUCCESS -> {
                    rootView.let { binding ->
                        val type = it.data?.locationInfo?.split(",")?.get(0)
                        results = it.data?.results
                        appUserData = it.data?.appuserresults
                        Log.e("dncCalling", "handleObservable: $appUserData")
                        setupViewIncomingCall(
                            binding,
                            it.data?.appuserresults,
                            it.data?.results,
                            type ?: ""
                        )
//                        numberInfoResponse.removeObserver(numberInfoObserver!!)
                    }
                }

                else -> {
                    rootView.let { binding ->
                        setupViewIncomingCall(binding, null, null, "")
//                        numberInfoResponse.removeObserver(numberInfoObserver!!)
                    }
                }
            }
        }
        numberInfoObserver?.let {
//            numberInfoResponse.observeForever(it)
        }


        spamStatusObserver = Observer { spamValue ->

            inComingPopupBinding?.let { binding ->
                isSpam = spamValue
                val context = SystemUtilCommon.getLocalContext(context)
                if (spamValue) {
//                    binding.ivAvatar.setImageResource(R.drawable.ic_ava_spam_call)
                    SimpleContactsHelper(context).loadContactImage(
                        "",
                        binding.ivAvatar,
                        "",
                        ContextCompat.getDrawable(context, R.drawable.ic_ava_spam_call)
                    )
                    val redColor = ContextCompat.getColor(
                        context,
                        com.simplemobiletools.commons.R.color.md_red
                    )
                    binding.ivAvatar.strokeColor = ColorStateList.valueOf(redColor)

                    binding.tvVerifiedStatus.text =
                        context.getString(PhoneNumberVerifiedStatusEnum.SPAM.getText())
                    binding.tvVerifiedStatus.setBackgroundResource(PhoneNumberVerifiedStatusEnum.SPAM.getDrawableText())
                    binding.tvVerifiedStatus.setTextColor(
                        ContextCompat.getColor(
                            context,
                            PhoneNumberVerifiedStatusEnum.SPAM.getTextColor()
                        )
                    )
                } else {
                    binding.tvVerifiedStatus.text = context.getString(phoneType.getText())
                    binding.tvVerifiedStatus.setBackgroundResource(phoneType.getDrawableText())
                    binding.tvVerifiedStatus.setTextColor(
                        ContextCompat.getColor(
                            context,
                            phoneType.getTextColor()
                        )
                    )
                }
            }
        }
        isInSpamList.observeForever(spamStatusObserver!!)
    }

    private fun findContactByCall(list: MutableList<Contact>, phoneNumber: String): Contact? {
        var contactFound: Contact? = null
        contactFound = list.find { it.doesHavePhoneNumber(phoneNumber) }
        return contactFound
    }

    fun isAppInForeground(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val appProcesses = activityManager.runningAppProcesses ?: return false
        val packageName = context.packageName

        for (appProcess in appProcesses) {
            if (appProcess.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
                appProcess.processName == packageName
            ) {
                return true
            }
        }
        return false
    }
}