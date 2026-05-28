package com.callerid.call.blocker.security.ui.home.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.viewModels
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivitySearchNumberBinding
import com.callerid.call.blocker.security.network.handle.Status
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.home.call.CallViewModel
import com.callerid.call.blocker.security.ui.premium.DialogWatchAds
import com.callerid.call.blocker.security.ui.premium.PremiumActivity
import com.callerid.call.blocker.security.ui.profile.ProfileActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.isNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnScaleClick
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.LoadAdError
import com.google.gson.Gson
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.getEmptyContact
import com.simplemobiletools.commons.models.contacts.Contact
import dagger.hilt.android.AndroidEntryPoint
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent.setEventListener
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener


@AndroidEntryPoint
class SearchNumberActivity : BaseActivity<ActivitySearchNumberBinding>() {
    val viewModel: CallViewModel by viewModels()
    lateinit var recentSearchAdapter: RecentSearchAdapter

    private var isPremium = false

    private var isShowingAds = false

    val taskBackPressedDispatcher = OnBackPressedDispatcher {
        loadAdsInterBack()
    }

    override fun setBinding(layoutInflater: LayoutInflater): ActivitySearchNumberBinding {
        return ActivitySearchNumberBinding.inflate(layoutInflater)
    }

    override fun initView() {

        if (!AppBillingHelper.isPremium(this) && AdsConfig.isShowIap) {
            binding.imgPremium.visibility = View.VISIBLE
            isPremium = false
        } else {
            binding.imgPremium.visibility = View.GONE
            isPremium = true
        }


        AdsConfig.loadBanner(
            this@SearchNumberActivity,
            binding.banner,
            binding.shimmer as ViewGroup
        )

        handleObservable()
        initEvent()
        recentSearchAdapter = RecentSearchAdapter {
            binding.editSearch.setText(it.phoneNumber)
        }
        binding.rcvRecentCall.adapter = recentSearchAdapter

        viewModel.getRecentCall(true, 5)

    }

    private fun handleObservable() {

//        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
//            val rect = Rect()
//            binding.root.getWindowVisibleDisplayFrame(rect)
//
//            val screenHeight = binding.root.rootView.height
//            val keypadHeight = screenHeight - rect.height()
//
//            if (keypadHeight > screenHeight * 0.15) {
//                binding.banner.gone()
//            } else {
//                if (isNetworkAvailable(this@SearchNumberActivity) && ConsentHelper.getInstance(this)
//                        .canRequestAds() && AdsConfig.is_load_banner_all
//                ) {
//                    binding.banner.visible()
//                } else {
//                    binding.banner.gone()
//                }
//            }
//        }

        KeyboardVisibilityEvent.setEventListener(this, object : KeyboardVisibilityEventListener {
            override fun onVisibilityChanged(isOpen: Boolean) {
                if (isOpen) {
                    binding.banner.gone()
                } else {
                    if (isNetworkAvailable(this@SearchNumberActivity) && ConsentHelper.getInstance(
                            this@SearchNumberActivity
                        )
                            .canRequestAds() && AdsConfig.is_load_banner_all && !AppBillingHelper.isPremium(
                            this@SearchNumberActivity
                        )
                    ) {
                        binding.banner.visible()
                    } else {
                        binding.banner.gone()
                    }
                }
            }
        })

        viewModel.numberInfoResponse.observe(this) {
            when (it.status) {
                Status.LOADING -> {
                    Log.d("vtn", "handleObservable:LOADING ")
                    binding.loading.visible()
                }

                Status.SUCCESS -> {
                    binding.loading.gone()
                    if (!isShowingAds) {

                        Log.d("vtn", "handleObservable:SUCCESS ")
                        Log.d("vtn", "data: ${it.data?.results}")

                        loadAdsInterSearch {
                            val newContact =
                                if (it.data?.appuserresults != null || it.data?.results != null) {
                                    val data = it.data.appuserresults
                                    val result = it.data.results
                                    convertResultToContact(
                                        data?.mobileNumber ?: binding.editSearch.text.toString(),
                                        data?.firstName ?: result?.filteredContactName
                                        ?: getString(R.string.unknown_caller),
                                        data?.lastName ?: "",
                                        data?.profileUrl ?: ""
                                    ) as Any

                                } else {
                                    convertResultToContact(
                                        binding.editSearch.text.toString(),
                                        getString(R.string.unknown_caller),
                                        "",
                                        ""
                                    )
                                }
                            val gson = Gson()
                            val contactJson = gson.toJson(newContact)
                            startActivity(
                                ProfileActivity.newIntent(
                                    this@SearchNumberActivity,
                                    contactJson,
                                    true,
                                    false
                                )
                            )
                        }
                    } else {
                        val newContact =
                            if (it.data?.appuserresults != null || it.data?.results != null) {
                                val data = it.data.appuserresults
                                val result = it.data.results
                                convertResultToContact(
                                    data?.mobileNumber ?: binding.editSearch.text.toString(),
                                    data?.firstName ?: result?.filteredContactName
                                    ?: getString(R.string.unknown_caller),
                                    data?.lastName ?: "",
                                    data?.profileUrl ?: ""
                                ) as Any

                            } else {
                                convertResultToContact(
                                    binding.editSearch.text.toString(),
                                    getString(R.string.unknown_caller),
                                    "",
                                    ""
                                )
                            }
                        val gson = Gson()
                        val contactJson = gson.toJson(newContact)
                        startActivity(
                            ProfileActivity.newIntent(
                                this@SearchNumberActivity,
                                contactJson,
                                true,
                                false
                            )
                        )
                    }

                }

                Status.ERROR -> {
                    binding.loading.gone()
                    Log.d("vtn", "handleObservable:ERROR code=${it.code}, msg=${it.message}")
                    Toast.makeText(
                        this,
                        it.message ?: getString(R.string.failed),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
        viewModel.recentCalls.observe(this) {
            recentSearchAdapter.setData(it)
        }
    }

    private fun initEvent() {
        binding.editSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0?.length == 0) {
                    binding.imgRemove.gone()
                } else {
                    binding.imgRemove.visible()
                }
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        binding.imgRemove.setOnScaleClick {
            binding.editSearch.setText("")
            binding.imgRemove.gone()
        }
        binding.btnSearch.setOnClickListener {

            if (!isPremium && AdsConfig.isShowIap) {
                if (AdsConfig.is_load_inter_search) {
                    val dialog = DialogWatchAds(
                        this,
                        listenerYes = {
                            loadAdsInterSearch {

                                isShowingAds = true

//                                binding.imgPremium.visibility = View.GONE

                                viewModel.searchPhoneNumber(
                                    binding.countryCodePicker.selectedCountryNameCode,
                                    binding.editSearch.text.toString()
                                )
                            }

                        },
                        listenerNo = {
                            val bundle = Bundle()
                            bundle.putString("open", "home")
                            startActivity(Intent(this, PremiumActivity::class.java).apply {
                                putExtras(bundle)
                            })
                        })

                    binding.banner.gone()

                    dialog.show()

                    dialog.setOnDismissListener {
                        if (AdsConfig.is_load_banner_all && !AppBillingHelper.isPremium(this)) {
                            binding.banner.visible()
                        }
                    }
                } else {
                    val bundle = Bundle()
                    bundle.putString("open", "home")
                    startActivity(Intent(this, PremiumActivity::class.java).apply {
                        putExtras(bundle)
                    })
                }
            } else {
                viewModel.searchPhoneNumber(
                    binding.countryCodePicker.selectedCountryNameCode,
                    binding.editSearch.text.toString()
                )
            }
        }
        binding.btnBack.setOnClickListener {
            taskBackPressedDispatcher.onBackPressed()
        }
    }

    fun convertResultToContact(
        phoneNumber: String,
        fistName: String,
        lastName: String,
        photoUri: String
    ): Contact {
        val contactUpdated = getEmptyContact()
        contactUpdated.name = "$fistName $lastName"
        contactUpdated.firstName = fistName
        contactUpdated.middleName = lastName


        contactUpdated.photoUri = photoUri


        contactUpdated.phoneNumbers.add(
            com.simplemobiletools.commons.models.PhoneNumber(
                phoneNumber,
                2,
                phoneNumber,
                phoneNumber,
                false
            )
        )

        return contactUpdated
    }

    private fun loadAdsInterSearch(nextAction: () -> Unit) {
        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this).canRequestAds()
            && AdsConfig.is_load_inter_search && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(
                this
            )
        ) {
            val idInterSearch = Admob.getInstance().getAdItem("inter_search").ids
            val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
            if (Admob.getInstance().isLoadFullAds && AdsConfig.is_load_native_full_all) {
                Admob.getInstance()
                    .loadAndShowInterWithNativeFullScreenFromConfig(
                        this, "inter_search", "native_full_all", true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                nextAction.invoke()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                nextAction.invoke()

                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
            } else {
                Admob.getInstance()
                    .loadAndShowInterFromConfig(
                        this, "inter_search", true,
                        object : AdCallback() {
                            override fun onNextAction() {
                                nextAction.invoke()
                            }

                            override fun onAdFailedToLoad(p0: LoadAdError?) {
                                nextAction.invoke()

                            }

                            override fun onAdClosed() {
                                super.onAdClosed()
                                AdsConfig.lastTimeInterShow = System.currentTimeMillis()
                            }
                        })
            }

        } else {
            nextAction.invoke()
        }
    }

    private fun loadAdsInterBack() {
        if (hasNetworkAvailable(this) && ConsentHelper.getInstance(this).canRequestAds()
            && Admob.getInstance().isLoadFullAds && AdsConfig.is_load_inter_back && AdsConfig.readyToShowInter() && !AppBillingHelper.isPremium(
                this
            )
        ) {
            val idInterBack = Admob.getInstance().getAdItem("inter_back").ids
            val idNativeFullAds = Admob.getInstance().getAdItem("native_full_all").ids
            if (AdsConfig.is_load_native_full_all) {
                Admob.getInstance()
                    .loadAndShowInterWithNativeFullScreenFromConfig(
                        this, "inter_back",
                        "native_full_all",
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
                        this, "inter_back",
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
            }

        } else {
            onBackClicked()
        }
    }

    fun onBackClicked() {
        if (!isTaskRoot) {
            finish()
        } else {
            startActivity(
                Intent(
                    this@SearchNumberActivity,
                    HomeActivity::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }


    companion object {
        fun getStartIntent(context: Context): Intent {
            val openAppIntent = Intent(context, SearchNumberActivity::class.java)
            openAppIntent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            return openAppIntent
        }
    }
}