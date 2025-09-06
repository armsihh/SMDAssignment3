package com.example.i230786

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import kotlin.jvm.java

class signinoptions : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContentView(R.layout.activity_signinoptions)

        val signuptxt = findViewById<TextView>(R.id.signupcmt)
        val switchacct = findViewById<TextView>(R.id.switchaccttxt)

        signuptxt.setOnClickListener {
            val intent1 = Intent(this, signup::class.java)
            startActivity(intent1)
        }


        switchacct.setOnClickListener {
            val intent2 = Intent(this, login::class.java)
            startActivity(intent2)
        }
    }
}