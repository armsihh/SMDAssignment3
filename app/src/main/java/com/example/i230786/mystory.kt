package com.example.i230786

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class mystory : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mystory)

        val closebtn = findViewById<ImageButton>(R.id.closebtn)
        val storyPreview = findViewById<ImageView>(R.id.storyPreview)

        val dpView = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.dp)
        val usernameView = findViewById<TextView>(R.id.username)

        // GET STORY BASE64, USERNAME, AND PROFILE PIC FROM INTENT
        val base64Story = intent.getStringExtra("storyImage")
        val storyUsername = intent.getStringExtra("storyUsername") ?: "User"
        val profilePicBase64 = intent.getStringExtra("storyProfilePic")

        // SET STORY IMAGE
        base64Story?.let {
            try {
                val bytes = Base64.decode(it, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                storyPreview.setImageBitmap(bmp)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // SET USERNAME
        usernameView.text = storyUsername

        // SET PROFILE PIC
        profilePicBase64?.let {
            try {
                val bytes = Base64.decode(it, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                dpView.setImageBitmap(bmp)
            } catch (_: Exception) {
                dpView.setImageResource(R.drawable.mypfp) // fallback
            }
        } ?: run {
            dpView.setImageResource(R.drawable.mypfp) // fallback
        }

        closebtn.setOnClickListener { finish() }
    }
}
