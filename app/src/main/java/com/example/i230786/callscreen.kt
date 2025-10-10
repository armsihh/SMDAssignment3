package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class callscreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_callscreen)

        var hangup = findViewById<ImageButton>(R.id.hangupbtn)
        hangup.setOnClickListener {
            finish()
        }

        var tochats=findViewById<ImageButton>(R.id.msgsbtn)

        tochats.setOnClickListener {
            var intent = Intent(this, chat::class.java)
            startActivity(intent)

        }
    }
}