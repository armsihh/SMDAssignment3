package com.example.i230786

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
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

        var signuptxt = findViewById<TextView>(R.id.signupcmt)
        var switchacct = findViewById<TextView>(R.id.switchaccttxt)
        var loginbtn = findViewById<ImageButton>(R.id.loginbtn)

        signuptxt.setOnClickListener {
            var intent1 = Intent(this, signup::class.java)
            startActivity(intent1)
        }


        switchacct.setOnClickListener {
            var intent2 = Intent(this, login::class.java)
            startActivity(intent2)
        }

        loginbtn.setOnClickListener {
            var intent3 = Intent(this, home::class.java)
            startActivity(intent3)
            finish()
        }


    }
}