package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class editprofile : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editprofile)

        var backpg=findViewById<TextView>(R.id.backbtn)
        var donepg=findViewById<TextView>(R.id.donebtn)

        backpg.setOnClickListener {
            finish()
        }

        donepg.setOnClickListener {/*
            var intent= Intent(this, myaccount::class.java)
            startActivity(intent)*/
            finish()
        }

    }
}