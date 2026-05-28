package com.callerid.call.blocker.security.ui.home.setings

import android.app.Activity
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentSettingBinding
import com.callerid.call.blocker.security.dialog.DialogRatting
import com.callerid.call.blocker.security.extensions.config
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.WEB_CLIENT_ID
import com.callerid.call.blocker.security.models.Profile
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.home.setings.myprofile.MyProfileActivity
import com.callerid.call.blocker.security.ui.language.LanguageActivity
import com.callerid.call.blocker.security.ui.login.LoginActivity
import com.callerid.call.blocker.security.ui.premium.PremiumActivity
import com.callerid.call.blocker.security.ui.premium.SubSuccessfullyActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.remoteConfig
import com.google.gson.Gson
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.helpers.SystemUtilCommon
import com.simplemobiletools.commons.helpers.SystemUtilCommon.getPreLanguage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class SettingFragment : BaseFragment<FragmentSettingBinding>() {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()

    override fun getViewBinding(): FragmentSettingBinding {
        return FragmentSettingBinding.inflate(layoutInflater)
    }

    var isSignIn = false
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private var myProfile: Profile? = null
    override fun initView() {

        context?.let { context ->
            val isPremium = AppBillingHelper.isPremium(context)

            if (AdsConfig.isShowIap) {
                binding.layoutPremium.visibility = View.VISIBLE
                if (isPremium) {
                    binding.layoutPremiumActive.visibility = View.VISIBLE
                    binding.layoutUpgradePremium.visibility = View.GONE
                } else {
                    binding.layoutPremiumActive.visibility = View.GONE
                    binding.layoutUpgradePremium.visibility = View.VISIBLE
                }
            } else {
                binding.layoutPremium.visibility = View.GONE
            }
        }

        pushAdsToView()
        setUpView()

        binding.btnGo.setOnClickListener {
            context?.let {
                startActivity(Intent(it, PremiumActivity::class.java).apply {
                    putExtra("open", "home")
                })
            }
        }

        binding.btnManager.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = "https://play.google.com/store/account/subscriptions".toUri()
            }
            startActivity(intent)
        }

        binding.layoutPremiumActive.setOnClickListener {
            context?.let {
                startActivity(Intent(it, SubSuccessfullyActivity::class.java))
            }
        }

        binding.apply {

            getProfile()
            layoutProfile.setOnSafeClick {
                if (isSignIn) {
                    context?.let {
                        activityResultLauncherMyProfile.launch(MyProfileActivity.newIntent(it))

                    }
                }
            }
            tvSignIn.setOnSafeClick {
                context?.let { activityResultLauncher.launch(LoginActivity.newIntent(it)) }
            }
            viewBlockCall.setOnSafeClick {
//                val type =
//                    if (requireActivity().config.isTypeAutoRejectCall) BlockCallType.AUTO_REJECT else BlockCallType.SILENT
//                DialogUtils.showBlockCallTypeDialog(
//                    requireContext(), type, childFragmentManager,
//                    done = { type ->
//                        requireActivity().config.isTypeAutoRejectCall = type == BlockCallType.AUTO_REJECT
//                        val typeBlockString =
//                            if (type == BlockCallType.AUTO_REJECT) getString(R.string.auto_reject) else getString(R.string.silent)
//                        binding.tvBlockCallType.text = typeBlockString
//
//                    })
            }

            switchCommonSpammer.setOnCheckedChangeListener { compoundButton, b ->
                context?.let { it.config.enableCommonSpammer = b }
            }

            switchPrivateHiddenNumbers.setOnCheckedChangeListener { compoundButton, b ->
                context?.let { it.config.enablePrivateHiddenNumber = b }
            }

            switchInternationalNumbers.setOnCheckedChangeListener { compoundButton, b ->
                context?.let { it.config.enableInternationalNumber = b }
            }

            switchNotInContacts.setOnCheckedChangeListener { compoundButton, b ->
                context?.let { it.config.enableNotInContact = b }
            }

            switchCallNotification.setOnCheckedChangeListener { compoundButton, b ->
                context?.let { it.config.enableCallNotification = b }

            }

            switchMessageNotification.setOnCheckedChangeListener { compoundButton, b ->
                context?.let { it.config.enableMessageNotification = b }
            }
            switchVibrate.setOnCheckedChangeListener { compoundButton, b ->
                context?.let { it.config.enableVibrate = b }
            }


            ctlLanguage.setOnSafeClick {
                context?.let {
                    LanguageActivity.newIntent(it, false).apply {
                        startActivity(this)
                    }
                }

            }

            isShowRate(preferenceHelper.isRate().not())
            ctlRate.setOnSafeClick {
                showDialogRate()
            }


            binding.ctlPrivacyPolicy.setOnSafeClick {
                val linkPolicy = AdsConfig.link_policy
                if (linkPolicy.isNotEmpty()) {
                    val browserIntent =
                        Intent(
                            Intent.ACTION_VIEW,
                            linkPolicy.toUri()
                        )
                    startActivity(browserIntent)
                }
            }
            binding.ctlShare.setOnSafeClick {
                shareApp()
            }

        }
        AdsConfig.adClickEvent.observe(this) { clicked ->
            if (clicked) {
                pushAdsToView()
            }
        }
    }

    val activityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK || result.data == null) {
                Log.d("vtn", "activityResultLauncher RESULT_Cancel:")
            } else {
                val data: Intent? = result.data
                val contactJson = data?.getStringExtra(LoginActivity.DATA_MY_PROFILE)

                contactJson?.let {
                    val profileUpdate = Gson().fromJson(it, Profile::class.java)
                    Log.d("vtn", "activityResultLauncher profileUpdate:")

                    if (profileUpdate != null) {
                        myProfile = profileUpdate
//                binding.layoutProfile.visible()
//                updateViewProfile(profileUpdate)
                        Log.d("vtn", "activityResultLauncher profileUpdate:")
                        getProfile()

                    }

                }
            }
        }
    val activityResultLauncherMyProfile =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK || result.data == null) {
                Log.d("vtn", "activityResultLauncherMyProfile RESULT_Cancel:")
            } else {
                getProfile()
            }
        }

    fun getProfile() {
        val userID = preferenceHelper.getProfileId()
        Log.d("vtn", "id: ${preferenceHelper.getProfileId()}")
        if (!userID.isNullOrBlank()) {
            firebaseAuth = FirebaseAuth.getInstance()
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(WEB_CLIENT_ID)
                .requestEmail()
                .build()
            googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)

            isSignIn = true
            binding.tvSignIn.gone()
            fetchProfile(userID)
            Log.d("vtn", "fetch id: ${preferenceHelper.getProfileId()}")

        } else {
            Log.e("MyProfile", "userId null hoặc rỗng, không thể fetch profile.")
            binding.tvSignIn.visible()
            isSignIn = false
        }
    }

    private fun fetchProfile(profileId: String?) {
        profileId?.let { id ->
            FirebaseFirestore.getInstance()
                .collection("profiles")
                .document(id)
                .get()
                .addOnSuccessListener { documentSnapshot ->
                    documentSnapshot.toObject(Profile::class.java)?.let { profile ->
                        Log.d(
                            "fetchProfile",
                            "Profile fetched successfully: $profile id: $id phone: ${profile.phoneNumber} email: ${profile.email} photoUrl: ${profile.photoUrl} firstName: ${profile.firstName} lastName: ${profile.lastName} address: ${profile.address}"
                        )
                        myProfile = profile
                        binding.apply {
                            tvName.text = "${profile.firstName} ${profile.lastName}"
                            tvNumber.text = profile.phoneNumber
                            Glide.with(imgAvatar)
                                .load(profile.photoUrl)
                                .placeholder(R.drawable.ic_no_user_name_avatar)
                                .into(imgAvatar)

                        }
                    } ?: run {
                        Toast.makeText(
                            requireActivity(),
                            getString(R.string.profile_not_found),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(
                        requireActivity(),
                        "${getString(R.string.failed_to_update_profile)}: ${it.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    fun updateViewProfile(profile: Profile) {
        binding.tvName.text = profile.name
        binding.tvNumber.text = profile.phoneNumber
        Glide.with(binding.imgAvatar)
            .load(profile.photoUrl)
            .placeholder(R.drawable.ic_no_user_name_avatar)
            .into(binding.imgAvatar)
    }

    fun shareApp() {
//        AppOpenManager.getInstance().disableAppResumeWithActivity(SettingScreenActivity::class.java)
        val intentShare = Intent(Intent.ACTION_SEND)
        intentShare.type = "text/plain"
        intentShare.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
        intentShare.putExtra(
            Intent.EXTRA_TEXT,
            "Download application :https://play.google.com/store/apps/details?id=${requireActivity().packageName}"
        )
        startActivity(Intent.createChooser(intentShare, "Share with"))
    }

    fun setUpView() {
        binding.apply {

            context?.let { tvCurrentLang.text = getNameCurrentLang() }

            binding.tvBlockCallType.text = getString(R.string.auto_reject)
//                if (requireActivity().config.isTypeAutoRejectCall) getString(R.string.auto_reject) else getString(R.string.silent)

            switchCommonSpammer.isChecked = context?.config?.enableCommonSpammer == false
            switchPrivateHiddenNumbers.isChecked =
                context?.config?.enablePrivateHiddenNumber == false
            switchInternationalNumbers.isChecked =
                context?.config?.enableInternationalNumber == false
            switchNotInContacts.isChecked = context?.config?.enableNotInContact == false
            switchCallNotification.isChecked = context?.config?.enableCallNotification == true
            switchMessageNotification.isChecked = context?.config?.enableMessageNotification == true
            switchVibrate.isChecked = context?.config?.enableVibrate == true


        }

        //hide ads when show dialog
//        HomeActivity.isShowingDialog = { isShowing ->
//            isShowAds(!isShowing)
//        }

        dialogStateViewModel.isShowingDialog.observe(this){
            isShowAds(!it)
        }
    }

    fun getNameCurrentLang() : String {
        val langCode = preferenceHelper.getString(PreferenceHelper.PREF_CURRENT_LANGUAGE)
        return when (langCode) {
            "hi" -> "Hindi"
            "es" -> "Spanish"
            "pt" -> "Portugal"
            "pt-rBR" -> "Brazilian Portuguese"
            "fr" -> "French"
            "ar" -> "Arabic"
            "bn" -> "Bengali"
            "ru" -> "Russian"
            "de" -> "German"
            "ja" -> "Japanese"
            "ko" -> "Korean"
            "tr" -> "Turkey"
            "in" -> "Indonesian"
            "zh" -> "Simplified Chinese"
            "zh-rTW" -> "Traditional Chinese"
            else -> "English"
        }
    }


    private fun showDialogRate() {
        context?.let {
            val ratingDialog = DialogRatting(it)
            ratingDialog.init(it, object : DialogRatting.OnPress {
                override fun sendThank() {
                    preferenceHelper.forceRated()
                    ratingDialog.dismiss()
                    isShowRate(false)
                    isShowAds(true)
                    Toast.makeText(
                        it,
                        getString(R.string.string_thanks_for_your_feedback),
                        Toast.LENGTH_SHORT
                    ).show()

                }

                override fun rating() {
                    val manager = ReviewManagerFactory.create(it)
                    val request = manager.requestReviewFlow()
                    request.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val reviewInfo = task.result
                            val flow = manager.launchReviewFlow(requireActivity(), reviewInfo)
                            flow.addOnSuccessListener {
                                preferenceHelper.forceRated()
                                isShowRate(false)
                                isShowAds(true)
                                ratingDialog.dismiss()
                            }
                        } else {
                            preferenceHelper.forceRated()
                            isShowRate(false)
                            isShowAds(true)
                            ratingDialog.dismiss()
                        }
                    }

                }

                override fun later() {
                    ratingDialog.dismiss()
                    isShowAds(true)

                }
            })

            try {
                isShowAds(false)
                ratingDialog.show()
            } catch (e: WindowManager.BadTokenException) {
                e.printStackTrace()
            }
        }


    }

    private fun pushAdsToView() {
        context?.let {
            if (hasNetworkAvailable(it) && Admob.getInstance().isLoadFullAds && AdsConfig.is_load_native_setting && ConsentHelper.getInstance(
                    it
                ).canRequestAds()
            ) {
                binding.frAds.visible()
                val adView = LayoutInflater.from(it)
                    .inflate(R.layout.layout_native_small_media_shimer, null)
                binding.frAds.removeAllViews()
                binding.frAds.addView(adView)
                if (AdsConfig.nativeAll != null) {
                    val adView = AdsConfig.viewAdsMediaSmall(it)

                    binding.frAds.removeAllViews()
                    binding.frAds.addView(adView)
                    Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeAll, adView)
                    AdsConfig.postEventFalse()

                } else {
                    lifecycleScope.launch {
                        AdsConfig.loadNativeAll(
                            it,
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

    }

    override fun getObservable() {
    }

    private fun isShowRate(isShow: Boolean) {
        binding.ctlRate.isVisible = isShow
        binding.lineRate.isVisible = isShow
    }

    private fun isShowAds(isShow: Boolean) {
        val context = context ?: return
        val isCheck = hasNetworkAvailable(context)
                && Admob.getInstance().isLoadFullAds
                && AdsConfig.is_load_native_setting
                && ConsentHelper.getInstance(context).canRequestAds()
                && isShow
        binding.frAds.isVisible = isCheck
    }


}