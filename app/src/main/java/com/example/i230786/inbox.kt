package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.RelativeLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class inbox : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inbox)

        var back=findViewById<ImageButton>(R.id.backbtn)
        var chatpg = findViewById<RelativeLayout>(R.id.dm1)
        var cam=findViewById<ImageButton>(R.id.camerabtn)

        chatpg.setOnClickListener {
            val intent = Intent(this, chat::class.java)
            startActivity(intent)
        }

        back.setOnClickListener {
            finish()
        }

        cam.setOnClickListener {
            var intent=Intent(this, storycamera::class.java)
            startActivity(intent)
        }
    }
}