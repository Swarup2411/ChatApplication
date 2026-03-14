package com.mountrich.whatsapp_clone.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.mountrich.whatsapp_clone.fragments.CallsFragment
import com.mountrich.whatsapp_clone.fragments.ChatsFragment
import com.mountrich.whatsapp_clone.fragments.StatusFragment

//This adapter is used for viewpager
class FragmentAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm) {

    override fun getItem(position: Int): Fragment {

        when(position){
            0 ->{
                return ChatsFragment()
            }
            1 ->{
                return StatusFragment()
            }
            2 ->{
                return CallsFragment()
            }
            else -> {
                return ChatsFragment()
            }
        }
    }

    override fun getCount(): Int {
        return 3
    }

    override fun getPageTitle(position: Int): CharSequence? {
        var title :String = ""
        when(position){
            0->{
                title = "Chats"
            }
            1->{
                title = "Status"
            }
            2->{
                title = "Calls"
            }
        }
        return  title
    }
}