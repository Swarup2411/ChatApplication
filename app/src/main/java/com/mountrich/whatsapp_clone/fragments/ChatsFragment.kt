package com.mountrich.whatsapp_clone.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.play.integrity.internal.ac
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.mountrich.whatsapp_clone.Model.User
import com.mountrich.whatsapp_clone.R
import com.mountrich.whatsapp_clone.adapters.UserAdapter
import com.mountrich.whatsapp_clone.databinding.FragmentChatsBinding

class ChatsFragment : Fragment() {
    lateinit var binding: FragmentChatsBinding
    var list = ArrayList<User>()
    lateinit var database: FirebaseDatabase
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentChatsBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        database = FirebaseDatabase.getInstance()


        binding.chatsView.layoutManager = LinearLayoutManager(activity)
        val adapter = UserAdapter(list)
        binding.chatsView.adapter = adapter
        val currentUid = FirebaseAuth.getInstance().uid

        //Getting users from firebase database
        database.reference.child("Users").addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()){
                    list.clear()
                    for(datasnapshot in snapshot.children){
                        val user = datasnapshot.getValue(User::class.java)
                        val userId = datasnapshot.key !!//getting node value user id
                        user?.let {

                            user.userId = userId

                            //Don't show current user
                            if (it.userId != currentUid) {
                                list.add(it)
                            }

                        }
                    }
                    list.sortByDescending {
                        it.lastMsgTime
                    }
                    adapter.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })


    }


}