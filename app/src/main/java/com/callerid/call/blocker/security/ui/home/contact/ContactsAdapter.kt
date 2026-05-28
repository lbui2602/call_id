package com.callerid.call.blocker.security.ui.home.contact

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.ItemAdsSmallHomeBinding
import com.callerid.call.blocker.security.databinding.ItemContactBinding
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.callerid.call.blocker.security.ultil.gone
import com.callerid.call.blocker.security.ultil.hasNetworkAvailable
import com.callerid.call.blocker.security.ultil.visible
import com.google.android.gms.ads.nativead.NativeAd
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.simplemobiletools.commons.extensions.getEmptyContact
import com.simplemobiletools.commons.helpers.SimpleContactsHelper
import com.simplemobiletools.commons.models.contacts.Contact
import com.timehop.stickyheadersrecyclerview.StickyRecyclerHeadersAdapter

class ContactsAdapter(val const: Context, val listener: IContactInterface) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(), StickyRecyclerHeadersAdapter<RecyclerView.ViewHolder> {

    val contacts: MutableList<Contact> = mutableListOf()
    var isFavorite = false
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

    var showAds = false

    override fun getHeaderId(position: Int): Long {
        val contact = contacts.getOrNull(position) ?: return -1
        val name = contact.getNameToDisplay()
        return if (name.isNotEmpty()) name.first().uppercaseChar().code.toLong() else -1
    }

    override fun onCreateHeaderViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_header, parent, false)
        return object : RecyclerView.ViewHolder(view) {}
    }

    override fun onBindHeaderViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val contact = contacts.getOrNull(position)
        val headerChar = contact?.getNameToDisplay()?.firstOrNull()?.uppercaseChar() ?: '#'
        (holder.itemView as? TextView)?.text = headerChar.toString()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: ArrayList<Contact>) {
        contacts.clear()
        if (showAds) {
            val newContact = const.getEmptyContact()
            newContact.id = -1
            contacts.add(newContact)
        }
        contacts.addAll(data)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (showAds && position == 0 && if (contacts.isNotEmpty()) contacts[position].id == -1 else false)
            VIEW_TYPE_ADS else VIEW_TYPE_CONTACT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_ADS) {
            val adView = LayoutInflater.from(parent.context).inflate(R.layout.item_ads_small_home, parent, false)
            AdsViewHolder(ItemAdsSmallHomeBinding.bind(adView))
        } else {
            val binding = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ContactsViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is AdsViewHolder -> {
                if (showAds && position == 0) {
                    holder.bindData()
                    isAdsLoaded = true
//                    holder.itemView.postDelayed({
//                        if (holder.binding.frAds.childCount == 0) {
//                            notifyItemChanged(0)
//                        }
//                    }, 1000)
                }
            }

            is ContactsViewHolder -> {
                holder.bindData(contacts[position])
            }
        }
    }

    fun loadAdsIfNeeded() {
//        if (!isAdsLoaded && showAds) {
//            notifyItemChanged(0)
//            isAdsLoaded = true
//        }
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isAdsLoaded && showAds) {
                notifyItemChanged(0)
                isAdsLoaded = true
            }
        }, 1500)
    }

    fun resetAdState() {
        isAdsLoaded = false
    }

    override fun getItemCount(): Int = contacts.size


    inner class AdsViewHolder(val binding: ItemAdsSmallHomeBinding) : ViewHolder(binding.root) {
        fun bindData() {
            try {
                if (!isShowAdsHome){
                    binding.frAds.gone()
                    return
                }
                if (hasNetworkAvailable(const) && ConsentHelper.getInstance(const)
                        .canRequestAds() && AdsConfig.is_load_native_home && Admob.getInstance().isLoadFullAds
                ) {

                    binding.frAds.visible()
                    Admob.getInstance().loadNativeAdFromConfig(
                        const,
                        "native_home",
                        object : NativeCallback() {
                            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                                Log.e("SONTT","Contact Adapter")
                                val adView = AdsConfig.viewAdsMediaSmallHome(const)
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

                        }
                    )
                } else {
                    binding.frAds.removeAllViews()
                }

            } catch (e: Exception) {
                binding.frAds.removeAllViews()
            }
        }

    }

    inner class ContactsViewHolder(val binding: ItemContactBinding) : ViewHolder(binding.root) {
        fun bindData(contact: Contact) {
            val numberContact = contact.phoneNumbers.firstOrNull()
            if (numberContact != null) {
                binding.tvContactNumber.text = numberContact.value
            } else {
                binding.tvContactNumber.text = ""
            }
            binding.btnFavourite.isVisible = isFavorite
            binding.tvContactName.text = contact.getNameToDisplay()

            SimpleContactsHelper(binding.root.context).loadContactImage(
                contact.photoUri,
                binding.ivContactImage,
                contact.getNameToDisplay()
            )

            binding.btnFavourite.setOnClickListener {
                listener.onClickFavourite(contact)
            }
            binding.btnCall.setOnClickListener {
                listener.onClickCall(contact)
            }
            binding.root.setOnClickListener {
                listener.onClickContact(contact)
            }
        }

    }

    fun setFavourite(value: Boolean) {
        isFavorite = value
        notifyDataSetChanged()
    }

}

interface IContactInterface {
    fun onClickFavourite(contact: Contact)
    fun onClickCall(contact: Contact)
    fun onClickContact(contact: Contact)
}
