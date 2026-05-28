package com.callerid.call.blocker.security.ui.login

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.lifecycle.lifecycleScope
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityLoginBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.helpers.WEB_CLIENT_ID
import com.callerid.call.blocker.security.models.Profile
import com.callerid.call.blocker.security.network.handle.Status
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.home.call.CallViewModel
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity.Companion.DATA_POSITION
import com.callerid.call.blocker.security.ui.profile.ProfileActivity.Companion.KEY_CONTACT
import com.callerid.call.blocker.security.ui.register.PolicyActivity
import com.callerid.call.blocker.security.ui.register.RegisterActivity
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.isNetworkAvailable
import com.callerid.call.blocker.security.ultil.isValidPhoneNumber
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.verifyPhoneNumber
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.gson.Gson
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : BaseActivity<ActivityLoginBinding>() {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var credentialManager: CredentialManager

    var emailAccount = ""
    val viewModel: CallViewModel by viewModels()

    override fun setBinding(layoutInflater: LayoutInflater): ActivityLoginBinding {
        return ActivityLoginBinding.inflate(layoutInflater)
    }

    override fun initView() {
        AdsConfig.loadBanner(this@LoginActivity, binding.banner, binding.shimmer as ViewGroup)
        handleObservable()


        credentialManager = CredentialManager.create(this)
        firebaseAuth = FirebaseAuth.getInstance()
        if (firebaseAuth.currentUser != null) {
            if (preferenceHelper.isRegister()) {
//                if (checkRoleDialer() && checkDefaultCallerIdApp()) {
//                    if (preferenceHelper.showPermission()) {
//                        startActivity(Intent(this, PolicyActivity::class.java))
//                    } else {
//                        val intent = Intent(this@LoginActivity, HomeActivity::class.java)
//                        startActivity(
//                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                        )
//                    }
//                } else {
//                    startActivity(Intent(this, DefaultAppPermissionActivity::class.java))
//                }
                finish()
            } else {
                val user = firebaseAuth.currentUser
                val newPhoneNumber = if (user?.phoneNumber.isNullOrEmpty() || user.phoneNumber == "null")
                    binding.phoneNumberInput.text.toString() else user.phoneNumber
                if (newPhoneNumber.toString().isBlank().not()) {
                    preferenceHelper.setPhoneNumber(newPhoneNumber.toString())
                    val data = Profile(
                        firstName = "",
                        lastName = "",
                        phoneNumber = newPhoneNumber ?: "",
                        name = user?.displayName.toString(),
                        address = "",
                        photoUrl = user?.photoUrl.toString() ?: "",
                        email = user?.email ?: ""
                    )
                    val gson = Gson()
                    val profileJson = gson.toJson(data)
                    activityResultLauncher1.launch(RegisterActivity.newIntent(this@LoginActivity, profileJson))
//                    finish()
                }
            }
        }
        binding.googleSignInButton.setOnSafeClick {
            if (hasNetworkAvailable(this@LoginActivity)) {
                val phoneNumberInput = binding.phoneNumberInput.text.toString()
                if (verifyPhoneNumber(phoneNumberInput.trim()) && binding.phoneNumberInput.text.toString()
                        .isNotEmpty()
                ) {
                    signInWithGoogle()
                } else {
                    toast(getString(R.string.enter_number))
                }
            } else {
                toast(getString(R.string.no_internet_connection))
            }

        }

        binding.tvNumberId.setOnSafeClick {
            DialogUtils.showCountryPickerDialog(
                this@LoginActivity, supportFragmentManager,
                done = { country ->
                    binding.tvNumberId.text = country.phoneCode
                })
        }
        binding.imgDropDown.setOnSafeClick {
            DialogUtils.showCountryPickerDialog(
                this@LoginActivity, supportFragmentManager,
                done = { country ->
                    binding.tvNumberId.text = country.phoneCode
                })
        }

        binding.countryCodePicker.setOnCountryChangeListener {
            val phoneNumber = "${binding.countryCodePicker.selectedCountryCodeAsInt} ${binding.phoneNumberInput.text}"
            val phoneNumberInput = binding.phoneNumberInput.text.toString()
            val countryCodeName = binding.countryCodePicker.selectedCountryNameCode
            if (isValidPhoneNumber(phoneNumberInput.trim(), countryCodeName) && binding.phoneNumberInput.text.toString()
                    .isNotEmpty()
            ) {
                binding.googleSignInButton.isEnabled = true
                binding.googleSignInButton.alpha = 1F
//                    viewModel.searchPhoneNumber(
//                        binding.countryCodePicker.selectedCountryNameCode,
//                        binding.phoneNumberInput.text.toString()
//                    )
            } else {
                binding.googleSignInButton.isEnabled = false
                binding.googleSignInButton.alpha = 0.5F
            }
        }
        //edittext number
        binding.phoneNumberInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val phoneNumber = "${binding.countryCodePicker.selectedCountryCodeAsInt} ${s.toString()}"
                val phoneNumberInput = s.toString()
                Log.d("vtn", "phone number" + phoneNumber + "phone number input" + phoneNumberInput)
                if (verifyPhoneNumber(phoneNumberInput.trim()) && binding.phoneNumberInput.text.toString()
                        .isNotEmpty()
                ) {
                    binding.googleSignInButton.isEnabled = true
                    binding.googleSignInButton.alpha = 1F
//                    viewModel.searchPhoneNumber(
//                        binding.countryCodePicker.selectedCountryNameCode,
//                        binding.phoneNumberInput.text.toString()
//                    )
                } else {
                    binding.googleSignInButton.isEnabled = false
                    binding.googleSignInButton.alpha = 0.5F
                }
            }
        })
    }

    val activityResultLauncher1 = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != RESULT_OK || result.data == null) {
            Log.d("vtn" ,"login activityResultLauncher RESULT_CANCELED:")
            setResult(RESULT_CANCELED)
            finish()
        } else {
            val data: Intent? = result.data
            val profileJson = data?.getStringExtra(DATA_MY_PROFILE)

            profileJson?.let {
                val profileData = Gson().fromJson(it, Profile::class.java)
                Log.d("vtn" ,"login activityResultLauncher RESULT_OK:")
                if (profileData != null) {
                    val resultIntent = Intent()
                    resultIntent.putExtra(DATA_MY_PROFILE, profileJson)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            }
        }

    }

    private fun handleObservable() {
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

        viewModel.numberInfoResponse.observe(this) {
            when (it.status) {
                Status.LOADING -> {}
                Status.SUCCESS -> {
                    val recentCall = if (it.data?.appuserresults != null) {
                        val data = it.data.appuserresults
                        Profile(
                            firstName = data?.firstName.toString(),
                            lastName = data?.lastName.toString(),
                            phoneNumber = data?.mobileNumber.toString(),
                            name = "${data?.firstName} ${data?.lastName}",
                            address = "",
                            photoUrl = data?.profileUrl ?: "",
                            email = data?.email ?: ""
                        )
                    } else {
                        Profile(
                            firstName = "",
                            lastName = "",
                            phoneNumber = binding.phoneNumberInput.text.toString(),
                            name = "",
                            address = "",
                            photoUrl = "",
                            email = ""
                        )
                    }
                }

                Status.ERROR -> {}
            }
        }

    }

    private fun signInWithGoogle() {

        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(WEB_CLIENT_ID)
            .setAutoSelectEnabled(true)
            .setNonce("test")
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(this@LoginActivity, request)
                handleSignIn(result)
            } catch (e: Exception) {
                Log.e("GoogleSignIn", "Sign-in failed: ${e.message}")
                signIn()
            }
        }
    }

    private fun signIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID)
            .requestEmail()
            .build()

        val googleSignInClient = GoogleSignIn.getClient(this, gso)
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    Log.d("FirebaseAuth", "Sign-in successful: ${user?.displayName}")
                    preferenceHelper.setPhoneNumber(binding.phoneNumberInput.text.toString())
                    val newPhoneNumber = if (user?.phoneNumber.isNullOrEmpty() || user?.phoneNumber == "null")
                        binding.phoneNumberInput.text.toString() else user?.phoneNumber
                    val data = Profile(
                        firstName = "",
                        lastName = "",
                        phoneNumber = newPhoneNumber ?: "",
                        name = user?.displayName.toString(),
                        address = "",
                        photoUrl = user?.photoUrl.toString() ?: "",
                        email = user?.email ?: ""
                    )
                    val gson = Gson()
                    val profileJson = gson.toJson(data)
                    nextScreen(true, profileJson)
                    preferenceHelper.setLogin(true)
//                    finish()
                } else {
                    Log.e("FirebaseAuth", "Sign-in failed1", task.exception)
                    nextScreen(false, getDefaultProfile())
//                    finish()
                }
            }
    }

    fun getDefaultProfile(): String {
        val phoneNumberInput = binding.phoneNumberInput.text.toString()
        val phoneNumber = phoneNumberInput.ifEmpty { preferenceHelper.getPhoneNumber() }
        val dataDefault = Profile(
            firstName = "",
            lastName = "",
            phoneNumber = phoneNumber ?: "",
            name = "",
            address = "",
            photoUrl = "",
            email = ""
        )
        val gson = Gson()
        val profileJson = gson.toJson(dataDefault)

        return profileJson
    }

    fun handleSignIn(result: GetCredentialResponse) {
        // Handle the successfully returned credential.
        val credential = result.credential

        when (credential) {
            is CustomCredential -> {
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    try {
                        // Use googleIdTokenCredential and extract id to validate and
                        // authenticate on your server.
                        val googleIdTokenCredential = GoogleIdTokenCredential
                            .createFrom(credential.data)
                        firebaseAuthWithGoogle(googleIdTokenCredential.idToken)
                    } catch (e: GoogleIdTokenParsingException) {
                        Log.e("TAG", "Received an invalid google id token response", e)
                    }
                } else {
                    Log.e("TAG", "Unexpected type of credential")
                }
            }

            else -> {
                // Catch any unrecognized credential type here.
                Log.e("TAG", "Unexpected type of credential")
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthWithGoogle(account.idToken!!)
                emailAccount = account.email.toString()
            } catch (e: ApiException) {
                Log.e("FirebaseAuth", "onActivityResult Sign-in failed ${e.message}")
                val dataDefault = Profile(
                    firstName = "",
                    lastName = "",
                    phoneNumber = binding.phoneNumberInput.text.toString(),
                    name = "",
                    address = "",
                    photoUrl = "",
                    email = ""
                )
                val gson = Gson()
                val profileJson = gson.toJson(dataDefault)
                nextScreen(false, profileJson)

//                finish()
            }
        }
    }

    fun nextScreen(isSuccess: Boolean, profileJson: String) {
        if (isSuccess) {
            if (preferenceHelper.isRegister().not()) {
                activityResultLauncher1.launch(
                    RegisterActivity.newIntent(
                        this@LoginActivity,
                        profileJson
                    )
                )
            } else {
                setResult(RESULT_CANCELED)
                finish()
            }
//            else if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
//                startActivity(Intent(this, DefaultAppPermissionActivity::class.java))
//            } else if (preferenceHelper.showPermission()) {
//                val intent = Intent(this@LoginActivity, PolicyActivity::class.java)
//                startActivity(intent)
//            } else {
//                val intent = Intent(this@LoginActivity, HomeActivity::class.java)
//                startActivity(
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                )
//            }
        } else {
            setResult(RESULT_CANCELED)
            finish()
//            if (checkRoleDialer().not() || checkDefaultCallerIdApp().not()) {
//                startActivity(Intent(this, DefaultAppPermissionActivity::class.java))
//            } else if (preferenceHelper.showPermission()) {
//                val intent = Intent(this@LoginActivity, PolicyActivity::class.java)
//                startActivity(intent)
//            } else {
//                val intent = Intent(this@LoginActivity, HomeActivity::class.java)
//                startActivity(
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                )
//            }
        }
    }

    companion object {
        private const val RC_SIGN_IN = 9001
        const val DATA_MY_PROFILE = "DATA_MY_PROFILE"
        fun newIntent(context: Context): Intent {
            return Intent(context, LoginActivity::class.java)
        }
    }
}