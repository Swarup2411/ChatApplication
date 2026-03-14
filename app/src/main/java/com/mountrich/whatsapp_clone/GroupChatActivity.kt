package com.mountrich.whatsapp_clone

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.mountrich.whatsapp_clone.Model.MessageModel
import com.mountrich.whatsapp_clone.adapters.ChatAdapter
import com.mountrich.whatsapp_clone.databinding.ActivityGroupChatBinding

class GroupChatActivity : AppCompatActivity() {
    private lateinit var database: FirebaseDatabase
    private lateinit var auth: FirebaseAuth
    var currentUserName = ""
    lateinit var binding: ActivityGroupChatBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGroupChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()
        database = FirebaseDatabase.getInstance()
        auth = FirebaseAuth.getInstance()
        val messageModels = ArrayList<MessageModel>()

        //recyclerview setup
        binding.chats.layoutManager = LinearLayoutManager(this@GroupChatActivity).apply {
            stackFromEnd = true
        }
        val chatAdapter = ChatAdapter(
            messageModels, true,
            this@GroupChatActivity,""
        )
        binding.chats.adapter = chatAdapter

        //user setup
        val senderId = auth.uid
        binding.tvUsername.setText("Group Chat")
        binding.ivProfile.setImageResource(R.drawable.group_icon)

        //get current user name
        database.reference
            .child("Users")
            .child(senderId!!)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    currentUserName =
                        snapshot.child("userName").getValue(String::class.java) ?: ""

                }

                override fun onCancelled(error: DatabaseError) {}
            })


        //Getting messages from firebase db
        database.reference
            .child("GroupChats")
            .addValueEventListener(object : ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                    messageModels.clear()

                    if(snapshot.exists()){
                        for(datasnapShot in snapshot.children){
                           val messageModel =  datasnapShot.getValue(MessageModel::class.java)
                            messageModel?.let {
                                messageModels.add(messageModel)
                            }

                        }
                        chatAdapter.notifyDataSetChanged()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@GroupChatActivity,
                        error.toString(),
                        Toast.LENGTH_SHORT
                    ).show()
                }

            })


        //when user click back button
        binding.ivBack.setOnClickListener {
            startActivity(
                Intent(this@GroupChatActivity, MainActivity::class.java).setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                )
            )
            finish()
        }

        binding.btnSend.setOnClickListener {
            val msg = binding.etMesssage.text.toString().trim()

            if (msg.isNotEmpty()) {

                val messageModel = MessageModel(senderId!!,msg, System.currentTimeMillis(),currentUserName)

                database.reference
                    .child("GroupChats")
                    .push()
                    .setValue(messageModel)
                    .addOnSuccessListener {
                        binding.etMesssage.setText("")
                    }

            } else {
                Toast.makeText(
                    this@GroupChatActivity,
                    "Please provide message",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.groupChatActivity)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


}