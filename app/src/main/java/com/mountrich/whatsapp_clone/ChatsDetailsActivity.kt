package com.mountrich.whatsapp_clone

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import com.mountrich.whatsapp_clone.databinding.ActivityChatsDetailsBinding
import com.squareup.picasso.Picasso
import java.util.HashMap

class ChatsDetailsActivity : AppCompatActivity() {
    private lateinit var senderId: String
    private lateinit var receiverId: String
    private lateinit var database: FirebaseDatabase
    lateinit var binding: ActivityChatsDetailsBinding
    lateinit var senderRoom:String
    lateinit var receiverRoom:String
    lateinit var chatAdapter: ChatAdapter


    lateinit var messageModel: ArrayList<MessageModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChatsDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        database = FirebaseDatabase.getInstance()
        messageModel = ArrayList()



        senderId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        receiverId = intent.getStringExtra("UserId") ?: ""

         senderRoom = senderId + receiverId
         receiverRoom = receiverId + senderId

        val userName = intent.getStringExtra("UserName")?:""

        //Setting user data in this activity
        binding.tvUsername.text = userName
        val profilePic = intent.getStringExtra("ProfilePic")

        if (!profilePic.isNullOrEmpty()) {
            Picasso.get()
                .load(profilePic)
                .placeholder(R.drawable.profile_img)
                .into(binding.ivProfile)
        } else {
            binding.ivProfile.setImageResource(R.drawable.profile_img)
        }

        //when user click back button
        binding.ivBack.setOnClickListener {
            startActivity(
                Intent(this@ChatsDetailsActivity, MainActivity::class.java).setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                )
            )
            finish()
        }

        //setting adapter on recyclerview
        setUpRecyclerView()


        //When user sends message

        binding.btnSend.setOnClickListener {
            val msg = binding.etMesssage.text.toString().trim()

            if (msg.isNotEmpty()) {
                sendMessage(msg)
            } else {
                Toast.makeText(
                    this@ChatsDetailsActivity,
                    "Please,provide message",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.chatsActivity)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setUpRecyclerView() {
        getMessageDataFromFirebase()
        chatAdapter = ChatAdapter(messageModel,false,this@ChatsDetailsActivity,receiverId)
        binding.chats.setHasFixedSize(true)//improve recyclerview performance
        binding.chats.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true // downward chat
        }
        binding.chats.adapter = chatAdapter

    }

    private fun getMessageDataFromFirebase(){
        database.reference
            .child("Chats")
            .child(senderRoom)
            .child("Messages")
            .addValueEventListener(object : ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                    messageModel.clear()
                    for(dataSnapShot in snapshot.children){
                       val messageItem = dataSnapShot.getValue(MessageModel::class.java)
                        messageItem?.let {
                            it.msgId = dataSnapShot.key!!
                            messageModel.add(it)
                        }
                    }
                    chatAdapter.notifyDataSetChanged()
                    binding.chats.scrollToPosition(messageModel.size - 1)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@ChatsDetailsActivity,
                        error.toString(),
                        Toast.LENGTH_SHORT
                    ).show()
                }

            })

    }

    private fun sendMessage(msg: String) {

        val randomKey = database.reference.push().key
        val messageItem = MessageModel(senderId, msg, System.currentTimeMillis(), msgId = randomKey.toString() )

        Log.d("Sender Room",senderRoom)
        Log.d("Sender Id",senderId)
        Log.d("Receiver Id",receiverId)

        //saving message data to firebase database

        randomKey?.let {

            database.reference
                .child("Chats")
                .child(senderRoom)
                .child("Messages")
                .child(it)
                .setValue(messageItem)

            database.reference
                .child("Chats")
                .child(receiverRoom)
                .child("Messages")
                .child(it)
                .setValue(messageItem)
        }

        //updating last message and time

            val lastMsgObj = HashMap<String,Any>()
            lastMsgObj["lastMsg"] = msg
            lastMsgObj["lastMsgTime"] = System.currentTimeMillis()

            database.reference
                .child("Chats")
                .child(senderRoom)
                .updateChildren(lastMsgObj)

            database.reference
                .child("Chats")
                .child(receiverRoom)
                .updateChildren(lastMsgObj)

        binding.etMesssage.setText("")
    }
}