package com.example.i230786

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import de.hdodenhof.circleimageview.CircleImageView

class StoryAdapter(
    private val context: Context,
    private val items: MutableList<Story>
) : RecyclerView.Adapter<StoryAdapter.Holder>() {

    inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val dp: CircleImageView = v.findViewById(R.id.storyImage)
        val username: TextView = v.findViewById(R.id.storyUsername)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.storyitem, parent, false)
        return Holder(v)
    }

    override fun onBindViewHolder(h: Holder, position: Int) {
        val s = items[position]

        h.username.text = (s.username ?: "User").ifBlank { "User" }

        // profile picture from Base64
        s.profilePicBase64?.let {
            try {
                val b = Base64.decode(it, Base64.DEFAULT)
                h.dp.setImageBitmap(BitmapFactory.decodeByteArray(b, 0, b.size))
            } catch (_: Exception) {
                h.dp.setImageResource(R.drawable.mypfp)
            }
        } ?: run { h.dp.setImageResource(R.drawable.mypfp) }

        h.itemView.setOnClickListener {
            val intent = Intent(context, mystory::class.java)
            intent.putExtra("storyImage", s.storyBase64)
            intent.putExtra("storyUsername", s.username)
            intent.putExtra("storyProfilePic", s.profilePicBase64)
            context.startActivity(intent)
        }


    }

    override fun getItemCount(): Int = items.size
}
