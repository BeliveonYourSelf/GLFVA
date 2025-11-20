package com.gall.my.app

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.gall.my.app.fragments.FolderFragment
import com.gall.my.app.fragments.ImageFragment
import com.gall.my.app.fragments.VideoFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> FolderFragment()
            1 -> ImageFragment()
            2 -> VideoFragment()
            else -> FolderFragment()
        }
    }
}