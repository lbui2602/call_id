package com.callerid.call.blocker.security.dialog

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.databinding.LayoutDialogCountryPickerBinding
import com.callerid.call.blocker.security.models.Country
import com.callerid.call.blocker.security.ui.register.CountryAdapter

class DialogCountryPickerFragment : DialogFragment() {

    var onCountrySelected: ((Country) -> Unit)? = null
    private var countryList: List<Country> = listOf()
    private var filteredList: List<Country> = listOf()
    private lateinit var adapter: CountryAdapter
    private var _binding: LayoutDialogCountryPickerBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.dialog) // Sử dụng style tùy chỉnh
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = LayoutDialogCountryPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initData()
        initView()
        initListener()
        showKeyboard() // Hiển thị bàn phím
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun initData() {
//        countryList = listOf(
//            Country(0, "Vietnam", "+84", R.drawable.ic_english_flag),
//            Country(1, "United States", "+1", R.drawable.ic_english_flag),
//            Country(2, "United Kingdom", "+44", R.drawable.ic_english_flag),
//            Country(3, "France", "+33", R.drawable.ic_lg_french),
//            Country(4, "Germany", "+49", R.drawable.ic_german_flag),
//            Country(5, "Japan", "+81", R.drawable.ic_lang_ja),
//            Country(6, "South Korea", "+82", R.drawable.ic_lang_ko),
//            Country(7, "China", "+86", R.drawable.ic_lang_chinese),
//            Country(8, "India", "+91", R.drawable.ic_lang_ar),
//            Country(9, "Australia", "+61", R.drawable.ic_english_flag)
//        )
        filteredList = countryList
    }

    private fun initView() {
        adapter = CountryAdapter(filteredList) { selectedCountry ->
            onCountrySelected?.invoke(selectedCountry)
            dismiss()
        }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(context)

        // Đặt focus cho searchEditText
        binding.searchEditText.requestFocus()
    }

    private fun initListener() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCountries(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterCountries(query: String) {
        filteredList = if (query.isEmpty()) {
            countryList
        } else {
            countryList.filter {
                it.name.contains(query, ignoreCase = true) || it.phoneCode.contains(query)
            }
        }
        adapter.updateList(filteredList)
    }

    // Hàm hiển thị bàn phím
    private fun showKeyboard() {
        val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.searchEditText, InputMethodManager.SHOW_IMPLICIT)
    }
}