package com.example.i230786

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class signup : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContentView(R.layout.activity_signup)

        var back = findViewById<ImageButton>(R.id.backbtn)


        back.setOnClickListener {
            finish()
        }

      var btntohome = findViewById<ImageButton>(R.id.signupbtn)
       btntohome.setOnClickListener {
            val intent = Intent(this, home::class.java)
            startActivity(intent)
        }


    }
}