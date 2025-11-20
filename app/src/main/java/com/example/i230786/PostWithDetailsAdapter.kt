package com.example.i230786

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class PostWithDetailsAdapter(
    private val list: ArrayList<PostWithDetails>,
    private val onLikeClick: (PostWithDetails) -> Unit
) : RecyclerView.Adapter<PostWithDetailsAdapter.PostViewHolder>() {

    inner class PostViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val username: TextView = v.findViewById(R.id.username)
        val dp: de.hdodenhof.circleimageview.CircleImageView = v.findViewById(R.id.profileImage)
        val postImage: ImageView = v.findViewById(R.id.postImage)
        val captionUser: TextView = v.findViewById(R.id.captionUsername)
        val captionText: TextView = v.findViewById(R.id.captionText)
        val likeBtn: ImageButton = v.findViewById(R.id.likeButton)
        val likesCount: TextView = v.findViewById(R.id.likesCountText)
        val shareBtn: ImageButton = v.findViewById(R.id.shareButton)
        val commentBtn: ImageButton = v.findViewById(R.id.commentButton)
        val postTime: TextView = v.findViewById(R.id.posttime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_postwithdetails, parent, false)
        return PostViewHolder(v)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val p = list[position]

        holder.username.text = p.username
        holder.captionUser.text = p.username
        holder.captionText.text = p.caption
        holder.likesCount.text = "${p.likeCount} likes"

        val postBytes = Base64.decode(p.image, Base64.DEFAULT)
        holder.postImage.setImageBitmap(BitmapFactory.decodeByteArray(postBytes, 0, postBytes.size))

        val dpBytes = Base64.decode(p.profilePic, Base64.DEFAULT)
        holder.dp.setImageBitmap(BitmapFactory.decodeByteArray(dpBytes, 0, dpBytes.size))

        holder.likeBtn.setImageResource(
            if (p.userLiked) R.drawable.like_filled else R.drawable.likeicon
        )
        holder.likeBtn.setOnClickListener { onLikeClick(p) }

        holder.shareBtn.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, sharepost::class.java)
            intent.putExtra("postId", p.id)
            context.startActivity(intent)
        }

        holder.commentBtn.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, comments::class.java)
            intent.putExtra("postId", p.id.toInt())
            context.startActivity(intent)
        }

        holder.postTime.text = getTimeAgo(p.timestamp)
    }

    private fun getTimeAgo(createdAt: String): String {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            val postDate = format.parse(createdAt)?.time ?: return "0s"


            val diff = System.currentTimeMillis() - postDate

            when {
                diff < 60_000 -> "${diff / 1000}s"              // show seconds
                diff < 3_600_000 -> "${diff / 60_000}m"        // minutes
                diff < 86_400_000 -> "${diff / 3_600_000}h"    // hours
                else -> "${diff / 86_400_000}d"               // days
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "0s"
        }
    }

}
