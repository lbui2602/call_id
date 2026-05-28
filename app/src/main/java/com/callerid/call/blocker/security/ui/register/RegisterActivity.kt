package com.callerid.call.blocker.security.ui.register

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityRegisterBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.models.Profile
import com.callerid.call.blocker.security.ui.login.LoginActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.getFirstWord
import com.callerid.call.blocker.security.ultil.getLastWord
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.isInternetAvailable
import com.callerid.call.blocker.security.ultil.isNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.verifyEmail
import com.callerid.call.blocker.security.ultil.visible
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nlbn.ads.util.ConsentHelper
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class RegisterActivity : BaseActivity<ActivityRegisterBinding>() {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    private var newUri: Uri? = null

    //    var dataPhoneNumber : String = ""
//    var dataEmail : String = ""
    var dataProfile: Profile? = null
    var count = 0
    var idProfile: String? = ""
    override fun setBinding(layoutInflater: LayoutInflater): ActivityRegisterBinding {
        return ActivityRegisterBinding.inflate(layoutInflater)
    }

    override fun initView() {
        AdsConfig.loadBanner(this@RegisterActivity, binding.banner, binding.shimmer as ViewGroup)

        if (intent != null) {
//            dataPhoneNumber = intent.getStringExtra(DATA_PROFILE_PHONE).toString()
//            dataEmail = intent.getStringExtra(DATA_PROFILE_EMAIL).toString() ?: ""
            val gson = Gson()
            val contactJson = intent.getStringExtra(DATA_PROFILE)

            val type = object : TypeToken<Profile>() {}.type
            dataProfile = gson.fromJson(contactJson, type)

            if (dataProfile?.email?.isBlank()?.not() == true) {
                binding.emailInput.isEnabled = false
                binding.emailInput.setText(dataProfile?.email)
            } else {
                binding.emailInput.setText("")
            }
            binding.firstNameInput.setText(
                if (dataProfile?.name?.isBlank()
                        ?.not() == true
                ) getFirstWord(dataProfile?.name.toString()) else ""
            )
            binding.lastNameInput.setText(
                if (dataProfile?.name?.isBlank()
                        ?.not() == true
                ) getLastWord(dataProfile?.name.toString()) else ""
            )
            if (dataProfile?.photoUrl.isNullOrEmpty().not()) {
                newUri = dataProfile?.photoUrl?.toUri()
                Glide.with(binding.imgAvatar)
                    .load(dataProfile?.photoUrl)
                    .placeholder(R.drawable.ic_no_user_name_avatar)
                    .into(binding.imgAvatar)
            }

        }

        binding.apply {
            binding.root.viewTreeObserver.addOnGlobalLayoutListener {
                val rect = Rect()
                binding.root.getWindowVisibleDisplayFrame(rect)

                val screenHeight = binding.root.rootView.height
                val keypadHeight = screenHeight - rect.height()

                if (keypadHeight > screenHeight * 0.15) {
                    binding.banner.gone()
                } else {
                    if (isNetworkAvailable(this@RegisterActivity) && ConsentHelper.getInstance(this@RegisterActivity)
                            .canRequestAds() && AdsConfig.is_load_banner_all
                    ) {
                        binding.banner.visible()
                    } else {
                        binding.banner.gone()
                    }
                }
            }

            binding.btnContinue.setOnSafeClick {
                if (isInternetAvailable().not()) {
                    Toast.makeText(
                        this@RegisterActivity,
                        getString(R.string.no_internet_connection),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnSafeClick
                }


                val firstName = firstNameInput.text.toString().trim()
                val lastName = lastNameInput.text.toString().trim()
                val phone = if (dataProfile?.phoneNumber.isNullOrEmpty()
                        .not()
                ) dataProfile?.phoneNumber else ""
                val email = emailInput.text.toString()
                val fullName = "$firstName $lastName"

                // Kiểm tra các trường bắt buộc
                if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnSafeClick
                }


                if (!verifyEmail(email)) {
                    Toast.makeText(this@RegisterActivity, "Invalid email", Toast.LENGTH_SHORT)
                        .show()
                    return@setOnSafeClick
                }

                // Kiểm tra ảnh
                if (newUri == null) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Please select a profile image",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnSafeClick
                }

                // Đẩy ảnh lên Firebase Storage trước
//                uploadImageToFirebase(newUri!!) { imageUrl ->
//                    // Sau khi có URL của ảnh, lưu profile vào Firebase Database
//                    val profile = Profile(firstName, lastName, phone, email, imageUrl)
//                    if (saveProfileToFirebaseFirestore(profile)){
//                        preferenceHelper.setRegister(true)
//                        startActivity(
//                            IntroActivity.newIntent(this@RegisterActivity).addFlags(
//                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
//                        finish()
//                    }else{
//                        Toast.makeText(this@RegisterActivity, "Error", Toast.LENGTH_SHORT).show()
//                    }
//                }

                val profile = Profile(
                    firstName,
                    lastName,
                    fullName,
                    phone ?: "",
                    "",
                    email,
                    newUri.toString()
                )
                saveProfileToFirebaseFirestore(profile, callback = { profileId, isSucess ->
                    if (isSucess) {
                        idProfile = profileId
                        preferenceHelper.setRegister(true)
                        preferenceHelper.setProfileId(profileId)
//                        if (checkRoleDialer() && checkDefaultCallerIdApp()) {
//                            if (preferenceHelper.showPermission()) {
//                                startActivity(Intent(this@RegisterActivity, PolicyActivity::class.java))
//                            } else {
//                                val intent = Intent(this@RegisterActivity, HomeActivity::class.java)
//                                startActivity(
//                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                                )
//                            }
//                        } else {
//                            startActivity(Intent(this@RegisterActivity, DefaultAppPermissionActivity::class.java))
//                        }
                        dataProfile = null
                        dataProfile = profile
                        val resultIntent = Intent()
                        val gson = Gson()
                        val contactJson = gson.toJson(profile)
                        resultIntent.putExtra(LoginActivity.DATA_MY_PROFILE, contactJson)
                        Log.d("vtn", "register activityResultLauncher RESULT_CANCELED:")
                        setResult(RESULT_OK, resultIntent)
                        finish()

                    } else {
                        Toast.makeText(this@RegisterActivity, "Error", Toast.LENGTH_SHORT).show()
                    }
                })


            }

            binding.imgAvatar.setOnSafeClick {
                pickImageLauncher.launch("image/*")
            }
        }

    }

    val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                newUri = uri
                binding.imgAvatar.setImageURI(it) //
            }
        }

    override fun onBackPressed() {
        setResult(RESULT_CANCELED)
        super.onBackPressed()
    }

    private fun uploadImageToFirebase(imageUri: Uri, callback: (String) -> Unit) {
        val storageRef = FirebaseStorage.getInstance().reference
        val imageRef = storageRef.child("profile_images/${UUID.randomUUID()}.jpg")

        imageRef.putFile(imageUri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { uri ->
                    callback(uri.toString()) // Trả về URL của ảnh
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to upload image: ${e.message}", Toast.LENGTH_SHORT)
                    .show()
            }
    }


    private fun saveProfileToFirebaseFirestore(
        profile: Profile,
        callback: (String, Boolean) -> Unit
    ) {
        if (hasNetworkAvailable(this@RegisterActivity)) {
            val db = FirebaseFirestore.getInstance()
            db.collection("profiles")
                .add(profile)
                .addOnSuccessListener { documentReference ->
                    callback(documentReference.id, true)
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed to save profile: ${e.message}", Toast.LENGTH_SHORT)
                        .show()
                    callback("", false)
                }
        } else {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
            callback("", false)
        }

    }


    companion object {
        private const val DATA_PROFILE_PHONE = "DATA_PROFILE_PHONE"
        private const val DATA_PROFILE_EMAIL = "DATA_PROFILE_EMAIL"
        private const val DATA_PROFILE = "DATA_PROFILE"
        fun newIntent(context: Context, data: String): Intent {
            val intent = Intent(context, RegisterActivity::class.java)
            intent.putExtra(DATA_PROFILE, data)
            return intent
        }
    }
}