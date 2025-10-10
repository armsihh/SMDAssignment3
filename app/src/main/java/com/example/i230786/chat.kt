package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class chat : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)

        var callbtn=findViewById<ImageButton>(R.id.videocallbtn)
        var backtoinbox=findViewById<ImageButton>(R.id.backbtn)

        callbtn.setOnClickListener {
            var intent = Intent(this, callscreen::class.java)
            startActivity(intent)

        }

        backtoinbox.setOnClickListener {
            finish()

        }
    }
}