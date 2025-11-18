package com.example.i230786

import android.app.Activity
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class editstory : AppCompatActivity() {

    private var receivedBase64Image: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editstory)

        val closepg = findViewById<ImageButton>(R.id.closebtn)
        val postpg = findViewById<ImageButton>(R.id.postbtn)
        val nextpg = findViewById<ImageButton>(R.id.nextbtn)
        val imgPreview = findViewById<ImageView>(R.id.storyPreview)

        receivedBase64Image = intent.getStringExtra("image")

        if (!receivedBase64Image.isNullOrEmpty()) {
            val decodedBytes = Base64.decode(receivedBase64Image, Base64.DEFAULT)
            imgPreview.setImageBitmap(BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size))
        }

        closepg.setOnClickListener { finish() }

        postpg.setOnClickListener {
            val resultIntent = intent
            resultIntent.putExtra("finalStory", receivedBase64Image)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        nextpg.setOnClickListener {
            val resultIntent = intent
            resultIntent.putExtra("finalStory", receivedBase64Image)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}
