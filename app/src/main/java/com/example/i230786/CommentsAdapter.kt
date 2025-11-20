package com.example.i230786

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

class CommentsAdapter(
    private val list: ArrayList<Comment>
) : RecyclerView.Adapter<CommentsAdapter.CommentViewHolder>() {

    inner class CommentViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val userImg = v.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.commentUserImage)
        val username = v.findViewById<TextView>(R.id.commentUserName)
        val text = v.findViewById<TextView>(R.id.commentText)
        val time = v.findViewById<TextView>(R.id.commentTime)
        val like = v.findViewById<ImageView>(R.id.likeComment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.comment_row, parent, false)
        return CommentViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val c = list[position]

        holder.username.text = c.username
        holder.text.text = c.commentText

        // Set "time ago"
        holder.time.text = getTimeAgo(c.createdAt)

        // load dp
        val bytes = Base64.decode(c.profilePic, Base64.DEFAULT)
        holder.userImg.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
    }

    private fun getTimeAgo(createdAt: String): String {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            // Don't set timezone if server timestamp is local
            val postDate = format.parse(createdAt)?.time ?: return "0s"

            val diff = max(0L, System.currentTimeMillis() - postDate)

            when {
                diff < 60_000 -> "${diff / 1000}s"           // seconds
                diff < 3_600_000 -> "${diff / 60_000}m"     // minutes
                diff < 86_400_000 -> "${diff / 3_600_000}h" // hours
                else -> "${diff / 86_400_000}d"            // days
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "0s"
        }
    }

}
