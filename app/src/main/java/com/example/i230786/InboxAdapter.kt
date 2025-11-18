package com.example.i230786

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InboxAdapter(
    private val users: List<UserForInbox>,
    private val onClick: (UserForInbox) -> Unit
) : RecyclerView.Adapter<InboxAdapter.UserViewHolder>() {

    inner class UserViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val pfp = v.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.userPfp)
        val onlineDot = v.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.onlineDot)
        val username = v.findViewById<TextView>(R.id.username)
        val lastMessage = v.findViewById<TextView>(R.id.lastMessage)
        val cameraBtn = v.findViewById<ImageButton>(R.id.cameraBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_users, parent, false)
        return UserViewHolder(v)
    }

    override fun getItemCount() = users.size

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]

        holder.username.text = user.username

        if (!user.profilePic.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(user.profilePic, Base64.DEFAULT)
                holder.pfp.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            } catch (e: Exception) {
                holder.pfp.setImageResource(R.drawable.mypfp)
            }
        }

        holder.onlineDot.visibility = if (user.onlineStatus == 1) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener { onClick(user) }
        holder.cameraBtn.setOnClickListener { /* optional camera action */ }
    }
}
