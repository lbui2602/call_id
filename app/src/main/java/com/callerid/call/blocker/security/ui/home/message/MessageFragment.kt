package com.callerid.call.blocker.security.ui.home.message

import android.content.Intent
import android.content.res.ColorStateList
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.database.dao.ConversationsDao
import com.callerid.call.blocker.security.database.dao.MessagesDao
import com.callerid.call.blocker.security.databinding.FragmentMessageBinding
import com.callerid.call.blocker.security.helpers.SEARCHED_MESSAGE_ID
import com.callerid.call.blocker.security.helpers.THREAD_ID
import com.callerid.call.blocker.security.helpers.THREAD_TITLE
import com.callerid.call.blocker.security.models.SearchResult
import com.callerid.call.blocker.security.models.message.Conversation
import com.callerid.call.blocker.security.models.message.Message
import com.callerid.call.blocker.security.ui.home.DialogStateViewModel
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.premium.PremiumActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.ads.AdsConfig.Companion.viewAdsMediaSmallHome
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.setOnSafeClick
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.nlbn.ads.billing.AppBillingHelper
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.extensions.beGone
import com.simplemobiletools.commons.extensions.beGoneIf
import com.simplemobiletools.commons.extensions.beVisible
import com.simplemobiletools.commons.extensions.beVisibleIf
import com.simplemobiletools.commons.extensions.fadeIn
import com.simplemobiletools.commons.extensions.formatDateOrTime
import com.simplemobiletools.commons.extensions.hideKeyboard
import com.simplemobiletools.commons.extensions.isVisible
import com.simplemobiletools.commons.extensions.onTextChangeListener
import com.simplemobiletools.commons.helpers.SHORT_ANIMATION_DURATION
import com.simplemobiletools.commons.helpers.ensureBackgroundThread
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class MessageFragment : BaseFragment<FragmentMessageBinding>() {

    @Inject
    lateinit var messagesDao: MessagesDao

    @Inject
    lateinit var conversationsDao: ConversationsDao

    private var isSearchActive = false

    private var lastSearchedText = ""
    val dialogStateViewModel: DialogStateViewModel by activityViewModels()

    override fun getViewBinding(): FragmentMessageBinding {
        return FragmentMessageBinding.inflate(layoutInflater)
    }

    override fun initView() {
        //hide ads when show dialog
//        HomeActivity.isShowingDialog = { isShowing ->
//            isShowAds(!isShowing)
//            Log.d("dncAdsHome", "isShowingDialog Message: $isShowing")
//        }
        dialogStateViewModel.isShowingDialog.observe(this){
            isShowAds(!it)
        }
        binding.viewPager.adapter = MessagePagerAdapter(this)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateButtonState(position)

            }

            override fun onPageScrollStateChanged(state: Int) {
                super.onPageScrollStateChanged(state)
//                updateButtonState(binding.viewPager.currentItem)

            }
        })

    }

    fun forceCurrentTabRefresh() {
        val currentItem = binding.viewPager.currentItem
        val tag = "f$currentItem"
        val fragment = childFragmentManager.findFragmentByTag(tag)
        when (fragment) {
            is MessageListFragment -> {
                fragment.forceRefresh()
            }

            is OtpMessageListFragment -> {
                fragment.forceRefresh()
            }

            is UnreadMessageListFragment -> {
                fragment.forceRefresh()
            }
        }
    }

    private fun updateButtonState(position: Int) {
        context?.let {
            val unselectedColor = ContextCompat.getColor(it, R.color.color_text_not_select)
            val selectedColorRecent = ContextCompat.getColor(it, R.color.color_primary)
            val selectedColorContact = ContextCompat.getColor(it, R.color.color_D47A00)
            val selectedColorFavourite = ContextCompat.getColor(it, R.color.color_DA2E29)

            binding.tvMessage.setTextColor(ColorStateList.valueOf(if (position == 0) selectedColorRecent else unselectedColor))
            binding.tvUnread.setTextColor(ColorStateList.valueOf(if (position == 1) selectedColorRecent else unselectedColor))
            binding.tvOtp.setTextColor(ColorStateList.valueOf(if (position == 2) selectedColorRecent else unselectedColor))


//            binding.tabMessage.alpha = if (position == 0) 1.0f else 0.5f
//            binding.tabSpam.alpha = if (position == 1) 1.0f else 0.5f
//            binding.tabBlocked.alpha = if (position == 2) 1.0f else 0.5f

//            binding.tabMessage.setBackgroundResource(if (position == 0) R.drawable.ic_bg_recent_select else 0)
//            binding.tabSpam.setBackgroundResource(if (position == 1) R.drawable.ic_bg_contact_select else 0)
//            binding.tabBlocked.setBackgroundResource(if (position == 2) R.drawable.ic_bg_favourite_select else 0)

            binding.imgMessage.beVisibleIf(position == 0)
            binding.imgUnread.beVisibleIf(position == 1)
            binding.imgOtp.beVisibleIf(position == 2)


            binding.viewSelectedMessage.beVisibleIf(position == 0)
            binding.viewSelectedUnread.beVisibleIf(position == 1)
            binding.viewSelectedOtp.beVisibleIf(position == 2)
        }
    }

    override fun initEvent() {
        binding.imgPremium.setOnClickListener {
            context?.let { it ->
                try {
                    startActivity(Intent(it, PremiumActivity::class.java).apply {
                        putExtra("open", "home")
                    })

                } catch (e: Exception) {
                    Log.d("vtn", " Err: $e")
                }
            }
        }

        binding.imgSearchRecent.setOnClickListener {
            binding.imgSearchRecent.gone()
            binding.imgCloseSearch.visible()
            binding.viewSearch.visible()
        }

        binding.imgCloseSearch.setOnClickListener {
            binding.imgSearchRecent.visible()
            binding.imgCloseSearch.gone()
            binding.viewSearch.gone()
        }

        binding.tabMessage.setOnClickListener {
            binding.viewPager.setCurrentItem(0, true)
        }
        binding.tabUnread.setOnClickListener {
            binding.viewPager.setCurrentItem(1, true)
        }
        binding.tabOtp.setOnClickListener {
            binding.viewPager.setCurrentItem(2, true)
        }

        binding.editSearch.onTextChangeListener {
            if (it.isNotEmpty() == true) {
                isSearchActive = true
                binding.imgSearch.setImageDrawable(context?.let { context ->
                    ContextCompat.getDrawable(
                        context,
                        R.drawable.ic_close_dialog
                    )
                })
                if (binding.layoutSearchResult.isVisible() == false) {
                    binding.layoutSearchResult.fadeIn()
                }
            } else {
                binding.imgSearch.setImageDrawable(context?.let { context ->
                    ContextCompat.getDrawable(
                        context,
                        R.drawable.ic_search
                    )
                })
                fadeOutSearch()
            }
            searchTextChanged(it.toString())
        }
        binding.imgSearch.setOnClickListener {
            if (isSearchActive) {
                binding.viewSearch.gone()
                binding.viewToolBar.visible()
                requireActivity().hideKeyboard()
                binding.editSearch.setText("")
                binding.layoutMain.beVisible()
                binding.layoutSearchResult.beGone()
                activity?.hideKeyboard(binding.editSearch)
                binding.imgSearch.setImageDrawable(context?.let { it1 ->
                    ContextCompat.getDrawable(
                        it1,
                        R.drawable.ic_search
                    )
                })
            }
        }
    }

    override fun getObservable() {
        AdsConfig.adClickEvent.observe(this) { clicked ->
            if (clicked) {
                pushAdsToView()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        pushAdsToView()
    }

    private fun pushAdsToView() {
        context?.let {
            if (hasNetworkAvailable(it) && AdsConfig.is_load_native_messag_block && Admob.getInstance().isLoadFullAds
                && ConsentHelper.getInstance(it).canRequestAds() && !AppBillingHelper.isPremium(it)
            ) {
                binding.frAds.visible()
                if (AdsConfig.nativeAll != null) {
                    val adView = viewAdsMediaSmallHome(it)
                    val adHeadline = adView.findViewById<TextView>(R.id.ad_headline)
                    val adBody = adView.findViewById<TextView>(R.id.ad_body)

                    adHeadline.isSelected = true
                    adBody.isSelected = true
                    binding.frAds.removeAllViews()
                    binding.frAds.addView(adView)
                    Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeAll, adView)
                    AdsConfig.postEventFalse()
                } else {
                    val idNativeAll =
                        AdsConfig.getIdAdsFromConfig("native_all") { it.getString(R.string.native_all) }
                    Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                        context,
                        idNativeAll,
                        object : NativeCallback() {
                            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                                val adView = viewAdsMediaSmallHome(it)
                                val adHeadline = adView.findViewById<TextView>(R.id.ad_headline)
                                val adBody = adView.findViewById<TextView>(R.id.ad_body)
                                adHeadline.isSelected = true
                                adBody.isSelected = true
                                binding.frAds.removeAllViews()
                                binding.frAds.addView(adView)
                                Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
                            }

                            override fun onAdFailedToLoad() {
                                binding.frAds.removeAllViews()
                            }

                            override fun onAdImpression() {
                                super.onAdImpression()
                            }
                        })
                }
            } else {
                binding.frAds.gone()
                binding.frAds.removeAllViews()
            }
        }

    }

    private fun isShowAds(isShow: Boolean) {
        val isCheck = context?.let {
            hasNetworkAvailable(it)
                    && AdsConfig.is_load_native_messag_block
                    && Admob.getInstance().isLoadFullAds
                    && !AppBillingHelper.isPremium(it)
        } ?: false
        binding.frAds.isVisible = isShow && isCheck
    }

    private fun fadeOutSearch() {
        binding.layoutSearchResult.animate().alpha(0f).setDuration(SHORT_ANIMATION_DURATION)
            .withEndAction {
                binding.layoutSearchResult.beGone()
                searchTextChanged("")
            }.start()
    }

    private fun searchTextChanged(text: String) {
        lastSearchedText = text
        binding.searchPlaceholder2.beGoneIf(text.length >= 2)
        if (text.length >= 2) {
            binding.layoutMain.beGone()
            ensureBackgroundThread {
                val searchQuery = "%$text%"
                val messages = messagesDao.getMessagesWithText(searchQuery)
                val conversations = conversationsDao.getConversationsWithText(searchQuery)
                if (text == lastSearchedText) {
                    showSearchResults(messages, conversations, text)
                }
            }
        } else {
            binding.searchPlaceholder.beVisible()
            binding.searchResultsList.beGone()
            binding.layoutMain.beVisible()
        }
    }

    private fun showSearchResults(
        messages: List<Message>,
        conversations: List<Conversation>,
        searchedText: String
    ) {
        val searchResults = ArrayList<SearchResult>()
        conversations.forEach { conversation ->
            val date =
                context?.let { conversation.date.formatDateOrTime(it, true, true) }.toString()
            val searchResult = SearchResult(
                -1,
                conversation.title,
                conversation.phoneNumber,
                date,
                conversation.threadId,
                conversation.photoUri
            )
            searchResults.add(searchResult)
        }

        messages.sortedByDescending { it.id }.forEach { message ->
            var recipient = message.senderName
            if (recipient.isEmpty() && message.participants.isNotEmpty()) {
                val participantNames = message.participants.map { it.name }
                recipient = TextUtils.join(", ", participantNames)
            }
            val date = context?.let { message.date.formatDateOrTime(it, true, true) }.toString()
            val searchResult =
                SearchResult(
                    message.id,
                    recipient,
                    message.body,
                    date,
                    message.threadId,
                    message.senderPhotoUri
                )
            searchResults.add(searchResult)
        }

        activity?.runOnUiThread {
            binding.searchResultsList.beVisibleIf(searchResults.isNotEmpty())
            binding.searchPlaceholder.beVisibleIf(searchResults.isEmpty())

            val currAdapter = binding.searchResultsList.adapter
            if (currAdapter == null) {
                SearchResultsAdapter(
                    requireActivity() as BaseSimpleActivity,
                    searchResults,
                    binding.searchResultsList,
                    searchedText
                ) { item, pos ->
                    activity?.hideKeyboard()
                    Intent(context, ThreadActivity::class.java).apply {
                        putExtra(THREAD_ID, (item as SearchResult).threadId)
                        putExtra(THREAD_TITLE, item.title)
                        putExtra(SEARCHED_MESSAGE_ID, item.messageId)
                        startActivity(this)
                    }
                }.apply {
                    binding.searchResultsList.adapter = this
                }
            } else {
                (currAdapter as SearchResultsAdapter).updateItems(searchResults, searchedText)
            }
        }
    }

    class MessagePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int {
            return 3
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> MessageListFragment()
                1 -> UnreadMessageListFragment()
                else -> OtpMessageListFragment()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        context?.let { context ->
            if (!AppBillingHelper.isPremium(context) && AdsConfig.isShowIap) {
                binding.imgPremium.visibility = View.VISIBLE
            } else {
                binding.imgPremium.visibility = View.GONE
            }
        }
    }


}