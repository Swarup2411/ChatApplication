package com.mountrich.whatsapp_clone.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.mountrich.whatsapp_clone.ChatsDetailsActivity
import com.mountrich.whatsapp_clone.Model.User
import com.mountrich.whatsapp_clone.R
import com.squareup.picasso.Picasso
import de.hdodenhof.circleimageview.CircleImageView
import okhttp3.EventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserAdapter(val list: ArrayList<User>) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    lateinit var context: Context;
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UserViewHolder {
        context = parent.context
        val view = LayoutInflater.from(parent.context)
            .inflate(com.mountrich.whatsapp_clone.R.layout.sample_chat_item, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = list[position]

        if (user.profileImage.isNotEmpty()) {
            Picasso.get()
                .load(user.profileImage)
                .placeholder(R.drawable.profile_img)
                .error(R.drawable.profile_img)
                .into(holder.ivProfile)

        } else {
            holder.ivProfile.setImageResource(R.drawable.profile_img)
        }

        holder.tvUserName.text = user.userName

        FirebaseDatabase.getInstance().reference
            .child("Chats")
            .child(FirebaseAuth.getInstance().uid + user.userId)//sender room
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val lastMsg = snapshot.child("lastMsg").getValue(String::class.java)
                        val lastMsgTime = snapshot.child("lastMsgTime").getValue(Long::class.java)

                        holder.tvLastMsg.text = lastMsg

                        val messageTime: Long = lastMsgTime ?: 0;
                        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault());
                        val formattedTime = sdf.format(Date(messageTime));
                        holder.tvMsgTime.text = formattedTime

                        user.lastMsgTime = lastMsgTime ?: 0

                    } else {
                        holder.tvLastMsg.text = "Tap to chat"
                        holder.tvMsgTime.text = ""
                    }
                }

                override fun onCancelled(error: DatabaseError) {

                }

            })


        holder.itemView.setOnClickListener {
            val intent = Intent(context, ChatsDetailsActivity::class.java)
            intent.putExtra("UserId", user.userId)
            intent.putExtra("UserName", user.userName)
            intent.putExtra("ProfilePic", user.profileImage)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName = itemView.findViewById<TextView>(R.id.tvPersonName)
        val tvLastMsg = itemView.findViewById<TextView>(R.id.tvLastMsg)
        val ivProfile = itemView.findViewById<CircleImageView>(R.id.profile_image)
        val tvMsgTime = itemView.findViewById<TextView>(R.id.tvMsgTime)
    }
}