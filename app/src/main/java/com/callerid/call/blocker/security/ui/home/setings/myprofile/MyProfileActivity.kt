package com.callerid.call.blocker.security.ui.home.setings.myprofile

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityMyProfileBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.WEB_CLIENT_ID
import com.callerid.call.blocker.security.models.Profile
import com.callerid.call.blocker.security.ui.language.LanguageActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.isNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.onTextChangeListener
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MyProfileActivity : BaseActivity<ActivityMyProfileBinding>() {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    private val viewModel: MyProfileViewModel by viewModels()
    private var isEditNow = false
    private var myProfile: Profile? = null
    private var newPhotoUri = ""

    private var isChangeEmail = false
    private var isChangeFirstName = false
    private var isChangeLastName = false
    private var isChangePhoto = false

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    override fun setBinding(layoutInflater: LayoutInflater): ActivityMyProfileBinding {
        return ActivityMyProfileBinding.inflate(layoutInflater)
    }

    override fun initView() {
        AdsConfig.loadBanner(this@MyProfileActivity, binding.banner, binding.shimmer as ViewGroup)

        firebaseAuth = FirebaseAuth.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID)
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            binding.root.getWindowVisibleDisplayFrame(rect)

            val screenHeight = binding.root.rootView.height
            val keypadHeight = screenHeight - rect.height()

            if (keypadHeight > screenHeight * 0.15) {
                binding.banner.gone()
            } else {
                if (isNetworkAvailable(this) && ConsentHelper.getInstance(this)
                        .canRequestAds() && AdsConfig.is_load_banner_all
                ) {
                    binding.banner.visible()
                } else {
                    binding.banner.gone()
                }
            }
        }


        binding.loading.visible()
        val userID = preferenceHelper.getProfileId()
        Log.d("vtn", "id: ${preferenceHelper.getProfileId()}")
        if (!userID.isNullOrBlank()) {
            fetchProfile(userID)
            // tiếp tục fetch data
        } else {
            Log.e("MyProfile", "userId null hoặc rỗng, không thể fetch profile.")
            setResult(RESULT_CANCELED)
            finish()
        }

        observeViewModel()
        binding.btnSignOut.setOnSafeClick {
            showDialogSignOut()
        }
        binding.apply {
            ivBack.setOnSafeClick { onBackPressed() }

            ivEdit.setOnSafeClick {
                if (isChangeEmail || isChangeFirstName || isChangeLastName || isChangePhoto) {
                    showDiscardChangesDialog()
                } else {
                    viewModel.isEdit.postValue(!isEditNow)
                }
            }

            btnContinue.setOnSafeClick {
                updateProfile(
                    preferenceHelper.getProfileId(),
                    firstNameInput.text.toString(),
                    lastNameInput.text.toString(),
                    myProfile?.phoneNumber ?: "",
                    myProfile?.address ?: "",
                    emailInput.text.toString(),
                    newPhotoUri ?: myProfile?.photoUrl ?: ""
                )
            }

            emailInput.onTextChangeListener { newText ->
                isChangeEmail = myProfile?.email != newText
            }
            firstNameInput.onTextChangeListener {
                isChangeFirstName = myProfile?.firstName != it
            }
            lastNameInput.onTextChangeListener {
                isChangeLastName = myProfile?.lastName != it
            }

            imgAvatar.setOnSafeClick {
                pickImageLauncher.launch("image/*")
            }
        }
    }

    private fun observeViewModel() {
        viewModel.isEdit.observe(this) {
            isEditNow = it
            enableViewEdit(it)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (isChangeEmail || isChangeFirstName || isChangeLastName || isChangePhoto) {
            setResult(RESULT_OK)
        } else {
            setResult(RESULT_CANCELED)
        }
    }

    private fun enableViewEdit(isEdit: Boolean) {
        binding.apply {
            firstNameInput.isEnabled = isEdit
            lastNameInput.isEnabled = isEdit
            emailInput.isEnabled = isEdit
            btnContinue.isVisible = isEdit
        }
    }

    private fun deleteProfileAndLogout(profileId: String?) {
        profileId?.let { id ->
            FirebaseFirestore.getInstance()
                .collection("profiles")
                .document(id)
                .delete()
                .addOnSuccessListener {
                    signOut()
                }
                .addOnFailureListener { e ->
                    showToast("Failed to delete profile: ${e.message}")
                }
        } ?: run {
            Log.d("vtn", "deleteProfileAndLogout: Profile ID is missing")
            signOut()
        }
    }

    private fun signOut() {
        firebaseAuth.signOut()

        googleSignInClient.signOut().addOnCompleteListener(this) {
            preferenceHelper.setLogin(false)
            preferenceHelper.setPhoneNumber("")
            preferenceHelper.setRegister(false)
            preferenceHelper.setProfileId("")

            val intent = LanguageActivity.newIntent(this@MyProfileActivity, true)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finishAffinity()
        }
    }

    private fun showDialogSignOut() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.ask_sign_out))
            .setPositiveButton(getString(R.string.accept)) { _, _ ->
                deleteProfileAndLogout(preferenceHelper.getProfileId())
            }
            .setNegativeButton(getString(R.string.cancel)) { _, _ ->

            }
            .setCancelable(false)
            .show()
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
                            firstNameInput.setText(profile.firstName)
                            lastNameInput.setText(profile.lastName)
                            emailInput.setText(profile.email)
                            newPhotoUri = profile.photoUrl

                            Glide.with(imgAvatar)
                                .load(profile.photoUrl)
                                .placeholder(R.drawable.ic_no_user_name_avatar)
                                .into(imgAvatar)

                            loading.gone()
                        }
                    } ?: run {
                        showToast(getString(R.string.profile_not_found))
                        setResult(RESULT_CANCELED)
                        finish()
                    }
                }
                .addOnFailureListener {
                    showToast("${getString(R.string.failed_to_update_profile)}: ${it.message}")
                    setResult(RESULT_CANCELED)
                    finish()
                }
        }
    }

    private fun updateProfile(
        profileId: String?,
        firstName: String,
        lastName: String,
        phone: String,
        address: String,
        email: String,
        photoUrl: String
    ) {
        profileId?.let { id ->
            val updatedProfile = mapOf(
                "firstName" to firstName,
                "lastName" to lastName,
                "phoneNumber" to phone,
                "address" to address,
                "email" to email,
                "photoUrl" to photoUrl
            )

            FirebaseFirestore.getInstance()
                .collection("profiles")
                .document(id)
                .set(updatedProfile)
                .addOnSuccessListener {
                    showToast(getString(R.string.profile_updated_successfully))
                    resetChanges()
                }
                .addOnFailureListener {
                    showToast("${getString(R.string.failed_to_update_profile)}: ${it.message}")
                }
        }
    }

    private fun resetChanges() {
        isChangeEmail = false
        isChangeFirstName = false
        isChangeLastName = false
        isChangePhoto = false
        viewModel.isEdit.postValue(false)
        newPhotoUri = myProfile?.photoUrl ?: ""
        Glide.with(binding.imgAvatar)
            .load(newPhotoUri)
            .placeholder(R.drawable.ic_no_user_name_avatar)
            .into(binding.imgAvatar)

    }

    private fun showDiscardChangesDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.discard_change))
            .setPositiveButton(getString(R.string.txt_continue)) { dialog, _ ->
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
                resetChanges()
//                setResult(RESULT_CANCELED)
//                finish()
            }
            .show()
    }


    val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                newPhotoUri = it.toString()
                isChangePhoto = true

                Glide.with(binding.imgAvatar)
                    .load(it)
                    .placeholder(R.drawable.ic_no_user_name_avatar)
                    .into(binding.imgAvatar)
            }
        }


    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        fun newIntent(context: Context) = Intent(context, MyProfileActivity::class.java)
    }
}
