package com.example.i230786

import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class editstory : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editstory)

        var closepg=findViewById<ImageButton>(R.id.closebtn)
        var postpg=findViewById<ImageButton>(R.id.postbtn)
        var nextpg=findViewById<ImageButton>(R.id.nextbtn)

        closepg.setOnClickListener {
            finish()
        }

        postpg.setOnClickListener {
            finish()
        }

        nextpg.setOnClickListener {
            finish()

        }
    }
}