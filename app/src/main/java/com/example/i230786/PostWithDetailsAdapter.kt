package com.example.i230786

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

        // decode base64 post image
        val postBytes = Base64.decode(p.image, Base64.DEFAULT)
        holder.postImage.setImageBitmap(BitmapFactory.decodeByteArray(postBytes,0,postBytes.size))

        // decode base64 dp
        val dpBytes = Base64.decode(p.profilePic, Base64.DEFAULT)
        holder.dp.setImageBitmap(BitmapFactory.decodeByteArray(dpBytes,0,dpBytes.size))

        // like icon state
        holder.likeBtn.setImageResource(
            if (p.userLiked) R.drawable.like_filled else R.drawable.likeicon
        )

        holder.likeBtn.setOnClickListener {
            onLikeClick(p)
        }
    }
}
