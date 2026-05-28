package com.callerid.call.blocker.security.ui.register

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.models.Country

class CountryAdapter(
    private var countryList: List<Country>,
    private val onItemClick: (Country) -> Unit
) : RecyclerView.Adapter<CountryAdapter.CountryViewHolder>() {

    private var filteredList = countryList.toMutableList()

    class CountryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCountry: TextView = view.findViewById(R.id.tv_country_name)
        val tvCountryNumber: TextView = view.findViewById(R.id.tv_country_number)
        val ivCountry: ImageView = view.findViewById(R.id.iv_country)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_country, parent, false)
        return CountryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CountryViewHolder, position: Int) {
        val country = filteredList[position]
        holder.tvCountry.text = country.name
        holder.tvCountryNumber.text = country.phoneCode
        holder.ivCountry.setImageResource(country.photoId)
        holder.itemView.setOnClickListener { onItemClick(country) }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            countryList.toMutableList()
        } else {
            countryList.filter { it.name.contains(query, ignoreCase = true) }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun updateList(newList: List<Country>) {
        countryList = newList
        notifyDataSetChanged()
    }
}
