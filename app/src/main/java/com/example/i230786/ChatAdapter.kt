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

class ChatAdapter(
    private val messages: MutableList<Message>,
    private val currentUserId: Int,
    private val onEditClick: (Message) -> Unit,
    private val onDeleteClick: (Message) -> Unit,
    private val receiverPfpBase64: String?
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_SENT = 1
        const val TYPE_RECEIVED = 2
        const val TYPE_SCREENSHOT = 3
    }

    override fun getItemViewType(position: Int): Int {
        val m = messages[position]

        return when {
            m.type == "screenshot" -> TYPE_SCREENSHOT
            m.sender_id == currentUserId -> TYPE_SENT
            else -> TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, type: Int): RecyclerView.ViewHolder {
        return when (type) {
            TYPE_SENT -> SentHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_messagesent, parent, false),
                onEditClick,
                onDeleteClick
            )

            TYPE_RECEIVED -> RecvHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_messagerecv, parent, false),
                receiverPfpBase64
            )

            TYPE_SCREENSHOT -> ShotHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_screenshotnotif, parent, false)
            )

            else -> throw Exception("Invalid view type")
        }
    }

    override fun getItemCount() = messages.size

    override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
        val m = messages[pos]
        when (h) {
            is SentHolder -> h.bind(m)
            is RecvHolder -> h.bind(m)
            is ShotHolder -> h.bind(m)
        }
    }

    // ----------------------------------------------------
    // Screenshot Notification
    // ----------------------------------------------------

    class ShotHolder(v: View) : RecyclerView.ViewHolder(v) {
        private val text: TextView = v.findViewById(R.id.screenshotNotifText)

        fun bind(m: Message) {
            text.text = m.text ?: "Screenshot taken"
        }
    }

    // ----------------------------------------------------
    // RECEIVED VIEW HOLDER
    // ----------------------------------------------------

    class RecvHolder(v: View, private val pfp: String?) : RecyclerView.ViewHolder(v) {

        private val msgText: TextView = v.findViewById(R.id.msgText)
        private val msgImg: ImageView = v.findViewById(R.id.msgImage)
        private val senderPfp: de.hdodenhof.circleimageview.CircleImageView =
            v.findViewById(R.id.msgSenderPfp)

        private val postContainer: View = v.findViewById(R.id.postContainer)
        private val postPfp: de.hdodenhof.circleimageview.CircleImageView =
            v.findViewById(R.id.postUserPfp)
        private val postUser: TextView = v.findViewById(R.id.postUsername)
        private val postImage: ImageView = v.findViewById(R.id.postImage)
        private val postCaption: TextView = v.findViewById(R.id.postCaption)

        init {
            if (!pfp.isNullOrEmpty()) {
                try {
                    val bytes = Base64.decode(pfp, Base64.DEFAULT)
                    senderPfp.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
                } catch (_: Exception) { }
            }
        }

        fun bind(m: Message) {
            msgText.visibility = View.GONE
            msgImg.visibility = View.GONE
            postContainer.visibility = View.GONE

            when (m.type) {

                "post" -> {
                    postContainer.visibility = View.VISIBLE
                    msgText.visibility = View.GONE
                    msgImg.visibility = View.GONE

                    loadBase64IntoView(m.postpfp, postPfp)
                    loadBase64IntoView(m.postImage, postImage)

                    postUser.text = m.postusername ?: ""
                    postCaption.text = m.postCaption ?: ""
                }

                "image" -> {
                    msgImg.visibility = View.VISIBLE
                    msgText.visibility = View.GONE
                    postContainer.visibility = View.GONE

                    loadBase64IntoView(m.image, msgImg)
                }

                else -> {   // TEXT MESSAGE ONLY
                    msgText.visibility = View.VISIBLE
                    msgImg.visibility = View.GONE
                    postContainer.visibility = View.GONE

                    msgText.text = m.text ?: ""
                }
            }
        }

        private fun loadBase64IntoView(base64: String?, imageView: ImageView) {
            if (base64.isNullOrEmpty()) return
            try {
                val bytes = Base64.decode(base64, Base64.DEFAULT)
                imageView.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            } catch (_: Exception) { }
        }
    }

    // ----------------------------------------------------
    // SENT VIEW HOLDER
    // ----------------------------------------------------

    class SentHolder(
        v: View,
        val onEdit: (Message) -> Unit,
        val onDelete: (Message) -> Unit
    ) : RecyclerView.ViewHolder(v) {

        private val msgText: TextView = v.findViewById(R.id.msgText)
        private val msgImg: ImageView = v.findViewById(R.id.msgImage)

        private val postContainer: View = v.findViewById(R.id.postContainer)
        private val postPfp: ImageView = v.findViewById(R.id.postUserPfp)
        private val postUser: TextView = v.findViewById(R.id.postUsername)
        private val postImage: ImageView = v.findViewById(R.id.postImage)
        private val postCaption: TextView = v.findViewById(R.id.postCaption)

        private val btns: View = v.findViewById(R.id.btns)
        private val editBtn: ImageButton = v.findViewById(R.id.editmsgbtn)
        private val deleteBtn: ImageButton = v.findViewById(R.id.deletemsgbtn)

        fun bind(m: Message) {
            msgText.visibility = View.GONE
            msgImg.visibility = View.GONE
            postContainer.visibility = View.GONE

            val canEditDelete = (System.currentTimeMillis() - m.timestamp) <= 5 * 60 * 1000

            when (m.type) {

                "post" -> {
                    postContainer.visibility = View.VISIBLE
                    msgText.visibility = View.GONE
                    msgImg.visibility = View.GONE
                    btns.visibility = View.GONE     // cannot edit/delete posts

                    load(m.postpfp, postPfp)
                    load(m.postImage, postImage)

                    postUser.text = m.postusername ?: ""
                    postCaption.text = m.postCaption ?: ""
                }

                "image" -> {
                    msgImg.visibility = View.VISIBLE
                    msgText.visibility = View.GONE
                    postContainer.visibility = View.GONE
                    btns.visibility = View.GONE     // images cannot be edited

                    load(m.image, msgImg)
                }

                else -> {   // TEXT MESSAGE
                    msgText.visibility = View.VISIBLE
                    msgImg.visibility = View.GONE
                    postContainer.visibility = View.GONE

                    msgText.text = m.text ?: ""

                    // edit/delete only for text
                    btns.visibility = if (canEditDelete) View.VISIBLE else View.GONE
                    editBtn.setOnClickListener { onEdit(m) }
                    deleteBtn.setOnClickListener { onDelete(m) }
                }

            }
        }

        private fun load(b64: String?, iv: ImageView) {
            if (b64.isNullOrEmpty()) return
            try {
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                iv.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            } catch (_: Exception) { }
        }
    }
}