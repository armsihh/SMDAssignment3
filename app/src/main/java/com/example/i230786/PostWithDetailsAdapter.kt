package com.example.i230786

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PostWithDetailsAdapter (
    private val list: ArrayList<PostWithDetails>,
    private val onLikeClick: (PostWithDetails) -> Unit
) : RecyclerView.Adapter<PostWithDetailsAdapter.PostViewHolder>() {

    inner class PostViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val username = v.findViewById<TextView>(R.id.username)
        val dp = v.findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.profileImage)
        val postImage = v.findViewById<ImageView>(R.id.postImage)
        val captionUser = v.findViewById<TextView>(R.id.captionUsername)
        val captionText = v.findViewById<TextView>(R.id.captionText)
        val likeBtn = v.findViewById<ImageButton>(R.id.likeButton)
        val likesCount = v.findViewById<TextView>(R.id.likesCountText)
        val shareBtn = v.findViewById<ImageButton>(R.id.shareButton) // make sure shareButton exists in item_postwithdetails.xml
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
        holder.postImage.setImageBitmap(BitmapFactory.decodeByteArray(postBytes,0,postBytes.size))

        val dpBytes = Base64.decode(p.profilePic, Base64.DEFAULT)
        holder.dp.setImageBitmap(BitmapFactory.decodeByteArray(dpBytes,0,dpBytes.size))

        holder.likeBtn.setImageResource(
            if (p.userLiked) R.drawable.like_filled else R.drawable.likeicon
        )

        holder.likeBtn.setOnClickListener {
            onLikeClick(p)
        }

        // share button click
        holder.shareBtn.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, sharepost::class.java)
            intent.putExtra("postId", p.id) // send postId to SharePosts activity
            context.startActivity(intent)
        }
    }
}
