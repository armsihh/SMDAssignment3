package com.example.i230786

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import de.hdodenhof.circleimageview.CircleImageView

class chat : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)

        val backtoinbox = findViewById<ImageButton>(R.id.backbtn)
        val callbtn = findViewById<ImageButton>(R.id.videocallbtn)
        val dp = findViewById<CircleImageView>(R.id.dp)
        val usernameTv = findViewById<TextView>(R.id.username)

        // get data from intent
        val chatUsername = intent.getStringExtra("chatUsername")
        val chatUserPfp = intent.getStringExtra("chatUserPfp")

        // set username
        usernameTv.text = chatUsername

        // set profile pic if available
        if (!chatUserPfp.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(chatUserPfp, Base64.DEFAULT)
                dp.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            } catch (e: Exception) {
                dp.setImageResource(R.drawable.pfp1) // fallback
            }
        } else {
            dp.setImageResource(R.drawable.pfp1) // fallback
        }

        backtoinbox.setOnClickListener { finish() }

        callbtn.setOnClickListener {
            val intent = Intent(this, callscreen::class.java)
            startActivity(intent)
        }
    }
}
