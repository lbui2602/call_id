package com.callerid.call.blocker.security.ui.profile.edit

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityEditProfileBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity.Companion.KEY_CONTACT
import com.callerid.call.blocker.security.ui.profile.ProfileViewModel
import com.callerid.call.blocker.security.ui.profile.addcontact.AddContactActivity
import com.callerid.call.blocker.security.ui.profile.detailpopup.DetailProfileActivity
import com.callerid.call.blocker.security.ultil.DialogUtils
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.ads.AdsConfig.Companion.isDeleteNumber
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.isNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.showToastInBackground
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.visible
import com.google.gson.Gson
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.onTextChangeListener
import com.simplemobiletools.commons.extensions.unblockContactWithNumber
import com.simplemobiletools.commons.helpers.PHOTO_ADDED
import com.simplemobiletools.commons.helpers.PHOTO_CHANGED
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.models.contacts.Contact
import com.simplemobiletools.commons.models.contacts.Email
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class EditProfileCallActivity : BaseActivity<ActivityEditProfileBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    val viewModel: ProfileViewModel by viewModels()
    private var dataProfile: Contact? = null
    var isAddNew = false

    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    var newUri: Uri? = null
    var photoStatusUpdate = PHOTO_CHANGED
    override fun setBinding(layoutInflater: LayoutInflater): ActivityEditProfileBinding {
        return ActivityEditProfileBinding.inflate(layoutInflater)
    }

    override fun initView() {
        AdsConfig.loadBanner(this@EditProfileCallActivity, binding.banner, binding.shimmer as ViewGroup)

        if (intent != null) {
            val gson = Gson()
            val contactJson = intent.getStringExtra(DATA_CONTACT)
            isAddNew = intent.getBooleanExtra(IS_ADD_NEW,false)
            dataProfile = gson.fromJson(contactJson, Contact::class.java)


        } else {
            finish()
            return
        }

        pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                newUri = uri
                binding.imgAvatarContact.setImageURI(it) //
            }
        }
        setUpData()
        initEvent()
        setListeners()
        getObservable()
    }


    fun setUpData() {
        binding.tvToolBar.text = if (isAddNew) getString(R.string.new_contact) else getString(R.string.edit_contact)
        binding.btnDelete.isVisible = isAddNew.not()

        if (dataProfile != null) {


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
            binding.tvContactName.setText(dataProfile!!.name)
            binding.tvContactNote.setText(dataProfile!!.notes)
            val email  = dataProfile?.emails?.firstOrNull()
            if (email != null) {
                binding.tvMail.setText(email.value)
            } else {
                binding.tvMail.setText("")
            }
            val numberContact = dataProfile?.phoneNumbers?.firstOrNull()
            if (numberContact != null) {
                binding.tvContactNumber.setText(numberContact.value)
            } else {
                binding.tvContactNumber.setText("")
            }
            binding.tvContactAddress.setText(dataProfile!!.addresses.firstOrNull()?.value ?: "")

        } else {
            toast(getString(R.string.unknown_error_occurred_sending_message))
            finish()
        }
    }

    private fun setListeners() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

        setUpPopupMore()

        binding.apply {
            tvContactName.addTextChangedListener( object : TextWatcher{
                override fun beforeTextChanged(
                    p0: CharSequence?,
                    p1: Int,
                    p2: Int,
                    p3: Int
                ) {

                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (p0?.isNotEmpty() == true){
                        imgRemoveName.visible()
                    }else{
                        imgRemoveName.gone()
                    }
                }

                override fun afterTextChanged(p0: Editable?) {

                }

            })
            tvContactNumber.addTextChangedListener( object : TextWatcher{
                override fun beforeTextChanged(
                    p0: CharSequence?,
                    p1: Int,
                    p2: Int,
                    p3: Int
                ) {

                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (p0?.isNotEmpty() == true){
                        imgRemoveNumber.visible()
                    }else{
                        imgRemoveNumber.gone()
                    }
                }

                override fun afterTextChanged(p0: Editable?) {

                }

            })
            imgRemoveName.setOnSafeClick {
                tvContactName.setText("")
                imgRemoveName.gone()
            }
            imgRemoveNumber.setOnSafeClick {
                tvContactNumber.setText("")
                imgRemoveNumber.gone()
            }
            btnDelete.setOnSafeClick {
                DialogUtils.showDeleteDialog(
                    this@EditProfileCallActivity,
                    isShowIcon = true
                ) {
                    viewModel.deleteContact(dataProfile!!, callback = {isSuccess->
                        if (isSuccess){
                            showToastInBackground(
                                this@EditProfileCallActivity,
                                getString(R.string.delete_contact_success)
                            )
//                        isDeleteNumber = true
//                        setResult(RESULT_OK)
//                        finish()
                            startActivity(
                                Intent(
                                    this@EditProfileCallActivity,
                                    HomeActivity::class.java
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            )
                            finishAffinity()
                        }else{
                            isDeleteNumber = false
                            showToastInBackground(
                                this@EditProfileCallActivity,
                                getString(R.string.delete_contact_failed)
                            )
                        }
                    })

                }

            }
            imgSave.setOnSafeClick {
                val contactUpdated = dataProfile
                contactUpdated?.name = tvContactName.text.toString()
                contactUpdated?.firstName = tvContactName.text.toString()
                //
                val email = contactUpdated?.emails?.firstOrNull()

                if (email != null) {
                    email.value = tvMail.text.toString()
                    email.label = tvMail.text.toString()
                } else {
                    contactUpdated?.emails?.add(Email(tvMail.text.toString(), 0, tvMail.text.toString()))
                }

                contactUpdated?.notes = tvContactNote.text.toString()
                photoStatusUpdate = if (isAddNew) {
                    PHOTO_ADDED
                } else {
                    PHOTO_CHANGED
                }
                if (newUri != null) {
                    contactUpdated?.photoUri = newUri.toString()
                }
                val addressNew = contactUpdated?.addresses?.firstOrNull()
                val phoneNumberNew = contactUpdated?.phoneNumbers?.firstOrNull()

                if (addressNew != null) {
                    addressNew.value = tvContactAddress.text.toString()
                    addressNew.label = tvContactAddress.text.toString()
                } else {
                    contactUpdated?.addresses?.add(
                        com.simplemobiletools.commons.models.contacts.Address(
                            tvContactAddress.text.toString(),
                            0,
                            tvContactAddress.text.toString()
                        )
                    )
                }
                if (phoneNumberNew != null) {
                    phoneNumberNew.value = tvContactNumber.text.toString()
                    phoneNumberNew.normalizedNumber = tvContactNumber.text.toString()
                } else {
                    contactUpdated?.phoneNumbers?.add(
                        com.simplemobiletools.commons.models.PhoneNumber(
                            tvContactNumber.text.toString(),
                            2,
                            tvContactNumber.text.toString(),
                            tvContactNumber.text.toString(),
                            false
                        )
                    )
                }

                if (contactUpdated != null) {
                    if (isAddNew){
                        viewModel.addToContact(contactUpdated, callback = {
                            val resultIntent = Intent()
                            val gson = Gson()
                            val contactJson = gson.toJson(contactUpdated)

                            resultIntent.putExtra(KEY_CONTACT, contactJson)
                            setResult(Activity.RESULT_OK, resultIntent)
                            finish()
                        })
                    }else{
                        viewModel.editProfile(this@EditProfileCallActivity,contactUpdated, photoStatusUpdate, callback = {
                            val resultIntent = Intent()
                            val gson = Gson()
                            val contactJson = gson.toJson(contactUpdated)

                            resultIntent.putExtra(KEY_CONTACT, contactJson)
                            setResult(Activity.RESULT_OK, resultIntent)
                            finish()
                        })
                    }
                }
            }
        }

    }

    private fun setUpPopupMore() {


        binding.imgSave.setOnSafeClick {
        }

        binding.imgAvatarContact.setOnSafeClick {

            pickImageLauncher.launch("image/*")

        }
    }


    private fun initEvent() {

    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            val intent = Intent(this@EditProfileCallActivity, HomeActivity::class.java)
            startActivity(
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        } else {
            // Có Activity khác trong back stack, quay lại bình thường
            onBackPressedDispatcher.onBackPressed()
        }
    }

    fun getObservable() {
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
    }


    companion object {
        const val DATA_CONTACT = "DATA_CONTACT"
        const val IS_ADD_NEW = "IS_ADD_NEW"
        fun newIntent(context: Context, data: String?,isAddNew: Boolean): Intent {
            val intent = Intent(context, EditProfileCallActivity::class.java)
            intent.putExtra(DATA_CONTACT, data)
            intent.putExtra(IS_ADD_NEW, isAddNew)
            return intent
        }

        fun newIntentNew(context: Context, data: String?,isAddNew: Boolean): Intent {
            val intent = Intent(context, EditProfileCallActivity::class.java)
            intent.putExtra(DATA_CONTACT, data)
            intent.putExtra(IS_ADD_NEW, isAddNew)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return intent
        }
    }
}