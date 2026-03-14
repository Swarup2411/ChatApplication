package com.mountrich.whatsapp_clone.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.mountrich.whatsapp_clone.Model.MessageModel
import com.mountrich.whatsapp_clone.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatAdapter (
    val messageModel: ArrayList<MessageModel>,
    val isGroupChat: Boolean,
    val context: Context,
    val receiverId: String
):
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    //identify which view type is to set to recyclerview
    val SENDER_VIEW_TYPE = 1
    val RECEIVER_VIEW_TYPE = 2

    override fun getItemViewType(position: Int): Int {
        val messageItem = messageModel[position]
        //checking messageId == current user id -> user View type(user message)
        if(messageItem.senderId == FirebaseAuth.getInstance().uid){
            return SENDER_VIEW_TYPE
        }else{
            return RECEIVER_VIEW_TYPE
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {

        if(viewType == SENDER_VIEW_TYPE){
            val senderView = LayoutInflater.from(parent.context).inflate(R.layout.sample_sender,parent,false)
            return SenderViewHolder(senderView)

        }else{
            val receiverView = LayoutInflater.from(parent.context).inflate(R.layout.sample_receiver,parent,false)
            return ReceiverViewHolder(receiverView)
        }


    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val messageItem = messageModel[position]
        //checking view holder type
        if(holder is SenderViewHolder){
            holder.senderMsgTxt.text = messageItem.msgTxt

            val messageTime = messageItem.msgTime;
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault());
            val formattedTime = sdf.format(Date(messageTime));

            holder.senderMsgTime.setText(formattedTime);

            if(isGroupChat){
                holder.senderName.visibility = View.VISIBLE
                holder.senderName.setText(messageItem.senderName)
            }else{
                holder.senderName.visibility = View.GONE
            }

        }else if(holder is ReceiverViewHolder){
            holder.receiverMsgTxt.text = messageItem.msgTxt

            val messageTime = messageItem.msgTime;
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault());
            val formattedTime = sdf.format(Date(messageTime));

            holder.receiverMsgTime.setText(formattedTime);

            if(isGroupChat){
                holder.receiverName.visibility = View.VISIBLE
                holder.receiverName.setText(messageItem.senderName)
            }else{
                holder.receiverName.visibility = View.GONE
            }
        }

      holder.itemView.setOnLongClickListener {
          AlertDialog.Builder(context)
              .setTitle("Delete")
              .setMessage("Are you sure you want to this delete message?")
              .setPositiveButton("Yes") { dialog, p1 ->

                  val senderRoom = FirebaseAuth.getInstance().uid + receiverId
                  //delete messsage
                  FirebaseDatabase.getInstance().reference
                      .child("Chats")
                      .child(senderRoom)
                      .child("Messages")
                      .child(messageItem.msgId)
                      .removeValue()
                      .addOnSuccessListener {

                          val ref = FirebaseDatabase.getInstance().reference
                              .child("Chats")
                              .child(senderRoom)
                              .child("Messages")

                          ref.orderByChild("msgTime").limitToLast(1)
                              .addListenerForSingleValueEvent(object : ValueEventListener {

                                  override fun onDataChange(snapshot: DataSnapshot) {

                                      if (snapshot.exists()) {

                                          for (data in snapshot.children) {

                                              val lastMessage = data.getValue(MessageModel::class.java)

                                              val updateMap = HashMap<String, Any>()
                                              updateMap["lastMsg"] = lastMessage?.msgTxt ?: ""
                                              updateMap["lastMsgTime"] = lastMessage?.msgTime ?: 0

                                              FirebaseDatabase.getInstance().reference
                                                  .child("Chats")
                                                  .child(senderRoom)
                                                  .updateChildren(updateMap)
                                          }

                                      } else {

                                          val updateMap = HashMap<String, Any>()
                                          updateMap["lastMsg"] = ""
                                          updateMap["lastMsgTime"] = 0

                                          FirebaseDatabase.getInstance().reference
                                              .child("Chats")
                                              .child(senderRoom)
                                              .updateChildren(updateMap)
                                      }
                                  }

                                  override fun onCancelled(error: DatabaseError) {}
                              })
                      }
              }.setNegativeButton("No"){dialog,p1 ->
                  dialog.dismiss()
              }.show()
          true
      }
    }

    override fun getItemCount(): Int {
        return messageModel.size
    }


    class SenderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val  senderMsgTxt = itemView.findViewById<TextView>(R.id.tvSenderMessage)
        val  senderMsgTime = itemView.findViewById<TextView>(R.id.tvMsgSenderTime)
        val  senderName = itemView.findViewById<TextView>(R.id.tvSenderName)
    }

    class ReceiverViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val  receiverMsgTxt = itemView.findViewById<TextView>(R.id.tvReceiverMessage)
        val  receiverMsgTime = itemView.findViewById<TextView>(R.id.tvMsgReceiverTime)
        val  receiverName = itemView.findViewById<TextView>(R.id.tvReceiverName)
    }
}