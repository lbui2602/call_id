package com.callerid.call.blocker.security.ui.home.contact

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.callerid.call.blocker.security.base.BaseFragment
import com.callerid.call.blocker.security.databinding.FragmentContactBinding
import com.callerid.call.blocker.security.ui.home.call.FavoriteFragment
import com.google.android.material.tabs.TabLayoutMediator


class ContactFragment : BaseFragment<FragmentContactBinding>() {
    private val tabText = arrayListOf("Contacts", "Favorites")

    override fun getViewBinding(): FragmentContactBinding {
        return FragmentContactBinding.inflate(layoutInflater)
    }

    override fun initView() {
        binding.viewPager.adapter = ContactPagerAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager, true, false) { tab, position ->
            tab.text = tabText[position]
        }.attach()
    }

    override fun getObservable() {
    }


    class ContactPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int {
            return 2
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> ContactListFragment()
                1 -> FavoriteFragment()
                else -> ContactListFragment()
            }
        }
    }
}