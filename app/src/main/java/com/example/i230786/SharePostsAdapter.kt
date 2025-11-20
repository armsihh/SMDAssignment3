package com.example.i230786

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import de.hdodenhof.circleimageview.CircleImageView

class SharePostsAdapter(
    private val users: List<UserForShare>,
    private val onClick: (UserForShare) -> Unit
) : RecyclerView.Adapter<SharePostsAdapter.UserViewHolder>() {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val usernameTv: TextView = itemView.findViewById(R.id.username)
        val profileIv: CircleImageView = itemView.findViewById(R.id.userPfp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_usershare, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]

        holder.usernameTv.text = user.username

        if (!user.profilePic.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(user.profilePic, Base64.DEFAULT)
                holder.profileIv.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            } catch (e: Exception) {
                holder.profileIv.setImageResource(R.drawable.mypfp)
            }
        } else {
            holder.profileIv.setImageResource(R.drawable.mypfp)
        }

        holder.itemView.setOnClickListener { onClick(user) }
    }

    override fun getItemCount(): Int = users.size
}
