package com.callerid.call.blocker.security.ui.home.block

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.database.data.SpamNumberEntity
import com.callerid.call.blocker.security.databinding.ItemAdsSmallHomeBinding
import com.callerid.call.blocker.security.databinding.ItemSpamBlockBinding
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.ads.AdsConfig.Companion.viewAdsMediaSmallHome
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.helpers.SimpleContactsHelper

class SpamContactsAdapter(val const: Context, val listener: ISpamContactInterface) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    val contacts: MutableList<SpamNumberEntity> = mutableListOf()
    var isBlock = true
    var showAds = false
    var isAdsLoaded = false

    var isShowAdsHome = true
        set(value) {
            field = value
            notifyItemChanged(0)
        }

    companion object {
        private const val VIEW_TYPE_ADS = 0
        private const val VIEW_TYPE_CONTACT = 1
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: ArrayList<SpamNumberEntity>) {
        contacts.clear()
        if (showAds) {
            val newContact = SpamNumberEntity(-1, "", "", "")
            contacts.add(newContact)
        }
        contacts.addAll(data)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (showAds && position == 0 && if (contacts.isNotEmpty()) contacts[position].id == -1 else false)
            VIEW_TYPE_ADS else VIEW_TYPE_CONTACT
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is AdsViewHolder -> {
                if (!isShowAdsHome){
                    holder.binding.frAds.gone()
                    return
                }
                if (!isAdsLoaded && position == 0) {
                    holder.bindData()
                    isAdsLoaded = true
                }
            }

            is ContactsViewHolder -> holder.bindData(contacts[position])
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return if (viewType == VIEW_TYPE_ADS) {
            val adView = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_ads_small_home, parent, false)
            AdsViewHolder(ItemAdsSmallHomeBinding.bind(adView))
        } else {
            val binding =
                ItemSpamBlockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ContactsViewHolder(binding)
        }
    }

    override fun getItemCount(): Int = contacts.size

    inner class AdsViewHolder(val binding: ItemAdsSmallHomeBinding) : ViewHolder(binding.root) {
        fun bindData() {
            try {
                if (!isShowAdsHome) {
                    binding.frAds.gone()
                    return
                }
                if (hasNetworkAvailable(const) && ConsentHelper.getInstance(const)
                        .canRequestAds() && AdsConfig.is_load_native_messag_block
                    && Admob.getInstance().isLoadFullAds
                ) {
                    binding.frAds.visible()
                    if (AdsConfig.nativeAll != null) {
                        val adView = viewAdsMediaSmallHome(const)
                        binding.frAds.removeAllViews()
                        binding.frAds.addView(adView)
                        val adHeadline = adView.findViewById<TextView>(R.id.ad_headline)
                        val adBody = adView.findViewById<TextView>(R.id.ad_body)

                        adHeadline.isSelected = true
                        adBody.isSelected = true
                        Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeAll, adView)
                        AdsConfig.postEventFalse()
                    } else {
                        val idNativeAll =
                            AdsConfig.getIdAdsFromConfig("native_all") { const.getString(R.string.native_all) }
                        Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                            const,
                            idNativeAll,
                            object : NativeCallback() {
                                override fun onNativeAdLoaded(nativeAd: NativeAd) {
                                    val adView = viewAdsMediaSmallHome(const)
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
                    binding.frAds.removeAllViews()
                }

            } catch (e: Exception) {
                binding.frAds.removeAllViews()
            }
        }


    }

    inner class ContactsViewHolder(val binding: ItemSpamBlockBinding) : ViewHolder(binding.root) {
        fun bindData(contact: SpamNumberEntity) {
            val numberContact = contact.phoneNumber
            val nameContact = contact.name.ifEmpty { contact.phoneNumber }

            if (numberContact.isEmpty().not()) {
                binding.tvContactNumber.text = numberContact
            } else {
                binding.tvContactNumber.text = nameContact
            }
            binding.btnBlock.isVisible = isBlock
            binding.tvContactName.text = contact.name.ifEmpty { contact.phoneNumber }


            SimpleContactsHelper(binding.root.context).loadContactImage(
                contact.phonePhotoUri,
                binding.ivContactImage,
                nameContact,
                ContextCompat.getDrawable(binding.root.context, R.drawable.ic_no_user_name_avatar)
            )



            binding.btnBlock.setOnClickListener {
                listener.onClickBlock(contact)
            }
            binding.btnDelete.setOnClickListener {
                listener.onClickDelete(contact)
            }
            binding.root.setOnClickListener {
                listener.onClickContact(contact)
            }
        }

    }

    fun setIsBlock(value: Boolean) {
        isBlock = value
        notifyDataSetChanged()
    }

    fun resetAdState() {
        isAdsLoaded = false
    }

    fun loadAdsIfNeeded() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isAdsLoaded && showAds) {
                notifyItemChanged(0)
                isAdsLoaded = true
            }
        }, 1500)
    }
}

interface ISpamContactInterface {
    fun onClickBlock(contact: SpamNumberEntity)
    fun onClickDelete(contact: SpamNumberEntity)
    fun onClickContact(contact: SpamNumberEntity)
}
