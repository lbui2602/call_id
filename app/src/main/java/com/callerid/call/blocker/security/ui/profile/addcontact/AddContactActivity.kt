package com.callerid.call.blocker.security.ui.profile.addcontact

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivityEditProfileBinding
import com.callerid.call.blocker.security.helpers.PreferenceHelper
import com.callerid.call.blocker.security.models.RecentCall
import com.callerid.call.blocker.security.ui.home.setings.myprofile.MyProfileActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity.Companion.NEW_CONTACT
import com.callerid.call.blocker.security.ui.profile.ProfileViewModel
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.isNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.toast
import com.callerid.call.blocker.security.ultil.visible
import com.google.gson.Gson
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.getEmptyContact
import com.simplemobiletools.commons.helpers.PHOTO_ADDED
import com.simplemobiletools.commons.helpers.PHOTO_CHANGED
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.models.contacts.Contact
import com.simplemobiletools.commons.models.contacts.Email
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AddContactActivity : BaseActivity<ActivityEditProfileBinding>() {
    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    val viewModel: ProfileViewModel by viewModels()
    private var dataProfileRecent: Contact? = null

    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    var newUri: Uri? = null
    var photoStatusUpdate = PHOTO_CHANGED
    override fun setBinding(layoutInflater: LayoutInflater): ActivityEditProfileBinding {
        return ActivityEditProfileBinding.inflate(layoutInflater)
    }

    override fun initView() {
        AdsConfig.loadBanner(this@AddContactActivity, binding.banner, binding.shimmer as ViewGroup)

        if (intent != null) {
            val gson = Gson()
            val contactJson = intent.getStringExtra(DATA_RECENT_CALL)
            dataProfileRecent = gson.fromJson(contactJson, Contact::class.java)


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
        binding.tvToolBar.text = getString(R.string.new_contact)
        if (dataProfileRecent != null) {
            SimpleContactsHelper(this).loadContactImage(
                dataProfileRecent!!.photoUri,
                binding.imgAvatarContact,
                dataProfileRecent!!.name
            )

            binding.tvContactName.setText(dataProfileRecent!!.name)
            binding.tvContactNote.setText(dataProfileRecent!!.notes)
            val email  = dataProfileRecent?.emails?.firstOrNull()
            if (email != null) {
                binding.tvMail.setText(email.value)
            } else {
                binding.tvMail.setText("")
            }
            val numberContact = dataProfileRecent?.phoneNumbers?.firstOrNull()?.value
            if (numberContact.isNullOrBlank().not()) {
                binding.tvContactNumber.setText(numberContact)
            } else {
                binding.tvContactNumber.setText("")
            }
            binding.tvContactAddress.setText("")

        } else {
            toast(getString(R.string.unknown_error_occurred_sending_message))
            finish()
        }
    }

    private fun setListeners() {
        binding.ivBack.setOnClickListener {
            finish()
        }

        setUpPopupMore()


        binding.apply {
            imgSave.setOnSafeClick {
                val contactUpdated = getEmptyContact()
                contactUpdated.name = tvContactName.text.toString()
                contactUpdated.firstName = tvContactName.text.toString()


                contactUpdated.emails.add(Email(tvMail.text.toString(), 0, tvMail.text.toString()))
                contactUpdated.notes = tvContactNote.text.toString()
//                contactUpdated.birthdays.add(tvDateNetwork.text.toString())

                photoStatusUpdate = if (dataProfileRecent?.photoUri.isNullOrBlank()) {
                    PHOTO_ADDED
                } else {
                    PHOTO_CHANGED
                }
                if (newUri != null) {
                    contactUpdated.photoUri = newUri.toString()
                }
                val addressNew = contactUpdated.addresses.firstOrNull()
                val phoneNumberNew = contactUpdated.phoneNumbers.firstOrNull()
                if (addressNew != null) {
                    addressNew.value = tvContactAddress.text.toString()
                    addressNew.label = tvContactAddress.text.toString()
                } else {
                    contactUpdated.addresses.add(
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
                    contactUpdated.phoneNumbers.add(
                        com.simplemobiletools.commons.models.PhoneNumber(
                            tvContactNumber.text.toString(),
                            2,
                            tvContactNumber.text.toString(),
                            tvContactNumber.text.toString(),
                            false
                        )
                    )
                }

                viewModel.addToContact(contactUpdated, callback = {
                    val resultIntent = Intent()
                    val gson = Gson()
                    val contactJson = gson.toJson(contactUpdated)

                    resultIntent.putExtra(NEW_CONTACT, contactJson)
                    setResult(Activity.RESULT_OK, resultIntent)
                    finish()
                })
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
        const val DATA_RECENT_CALL = "DATA_RECENT_CALL"
        fun newIntent(context: Context, data: String?): Intent {
            val intent = Intent(context, AddContactActivity::class.java)
            intent.putExtra(DATA_RECENT_CALL, data)
            return intent
        }
    }
}