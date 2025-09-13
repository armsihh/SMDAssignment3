package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class storycamera : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_storycamera)

        var shutterbtn=findViewById<ImageButton>(R.id.shutterbtn)
        var back=findViewById<ImageButton>(R.id.backbtn)

        shutterbtn.setOnClickListener {
            var intent = Intent(this, editstory::class.java)
            startActivity(intent)
            finish()
        }

        back.setOnClickListener {
            finish()
        }
    }
}