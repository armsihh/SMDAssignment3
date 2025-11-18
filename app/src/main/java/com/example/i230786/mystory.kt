package com.example.i230786

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class mystory : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mystory)

        val closebtn = findViewById<ImageButton>(R.id.closebtn)
        val storyPreview = findViewById<ImageView>(R.id.storyPreview)

        // GET STORY BASE64 PASSED FROM ADAPTER
        val base64Story = intent.getStringExtra("storyImage")

        if (!base64Story.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(base64Story, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                storyPreview.setImageBitmap(bmp)   // SET YOUR STORY IMAGE HERE
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        closebtn.setOnClickListener {
            finish()
        }
    }
}
