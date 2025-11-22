package com.example.i230786

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UserAdapter(
    private val list: ArrayList<User>,
    private val onItemClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val username: TextView = itemView.findViewById(R.id.name)
        val email: TextView = itemView.findViewById(R.id.username)
        val pfp: de.hdodenhof.circleimageview.CircleImageView = itemView.findViewById(R.id.userPfp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.row_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = list[position]

        holder.username.text = user.username
        holder.email.text = user.email

        if (!user.profilePicBase64.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(user.profilePicBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                holder.pfp.setImageBitmap(bitmap)
            } catch (e: Exception) {
                holder.pfp.setImageResource(R.drawable.mypfp)
            }
        } else {
            holder.pfp.setImageResource(R.drawable.mypfp)
        }

        holder.itemView.setOnClickListener {
            onItemClick(user)
        }
    }

    override fun getItemCount(): Int = list.size
}
